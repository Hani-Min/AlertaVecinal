package com.example.alertavecinal.data.repository

import com.example.alertavecinal.data.local.IncidentDao
import com.example.alertavecinal.data.local.IncidentEntity
import com.example.alertavecinal.data.mapper.toDomain
import com.example.alertavecinal.data.mapper.toDomainList
import com.example.alertavecinal.data.mapper.toDto
import com.example.alertavecinal.data.mapper.toEntity
import com.example.alertavecinal.data.remote.RemoteIncidentDataSource
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.NewReport
import com.example.alertavecinal.domain.model.ReportStatus
import com.example.alertavecinal.domain.repository.IncidentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

// Paso 5) Repositorio híbrido: Room es la fuente que lee la app (offline-first)
// y Supabase es la copia en la nube
class IncidentRepositoryImpl(
    private val dao: IncidentDao,
    private val remote: RemoteIncidentDataSource
) : IncidentRepository {

    // La lista sale siempre de Room; se actualiza sola al cambiar la tabla
    override fun observeIncidents(): Flow<List<IncidentReport>> {
        return dao.observeAll().map { entities -> toDomainList(entities) }
    }

    override fun observeIncident(id: String): Flow<IncidentReport?> {
        return dao.observeById(id).map { entity -> entity?.toDomain() }
    }

    // Paso 6) Crear: primero se guarda local como pendiente, luego se intenta subir
    override suspend fun createReport(report: NewReport, authorId: String): Result<Unit> {
        val location = report.location
            ?: return Result.failure(IllegalArgumentException("Falta la ubicación"))
        val photoPath = report.photoPath
            ?: return Result.failure(IllegalArgumentException("Falta la foto"))

        val entity = IncidentEntity(
            id = UUID.randomUUID().toString(),
            title = report.title,
            description = report.description,
            category = report.category.name,
            status = ReportStatus.PENDIENTE.name,
            latitude = location.latitude,
            longitude = location.longitude,
            photoUrl = photoPath,
            authorId = authorId,
            confirmations = 0,
            createdAt = System.currentTimeMillis(),
            pendingSync = true
        )
        dao.upsert(entity)

        try {
            uploadPending(entity)
        } catch (e: Exception) {
            // Sin internet: se queda en la cola y se sube en la próxima sincronización
        }
        return Result.success(Unit)
    }

    // Paso 7) Confirmar y cambiar estado necesitan internet
    override suspend fun confirmReport(reportId: String, userId: String): Result<Unit> {
        return try {
            remote.confirm(reportId, userId)
            refreshFromRemote()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateStatus(reportId: String, status: ReportStatus): Result<Unit> {
        return try {
            remote.updateStatus(reportId, status.name)
            dao.updateStatus(reportId, status.name)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Paso 8) Sincronización: sube la cola pendiente y descarga lo nuevo
    override suspend fun syncPendingReports() {
        val pending = dao.getPending()
        for (entity in pending) {
            try {
                uploadPending(entity)
            } catch (e: Exception) {
                // Si uno falla, se sigue con los demás
            }
        }
        try {
            refreshFromRemote()
        } catch (e: Exception) {
            // Sin internet: la app sigue mostrando la caché de Room
        }
    }

    // Sube la foto, guarda el reporte en la nube y lo marca como sincronizado
    private suspend fun uploadPending(entity: IncidentEntity) {
        val photoUrl = remote.uploadPhoto(entity.photoUrl, entity.id)
        remote.insert(entity.toDto(photoUrl))
        dao.upsert(entity.copy(photoUrl = photoUrl, pendingSync = false))
    }

    // Descarga todos los reportes de Supabase y actualiza la caché
    private suspend fun refreshFromRemote() {
        val remoteList = remote.fetchAll()
        val entities = mutableListOf<IncidentEntity>()
        for (dto in remoteList) {
            entities.add(dto.toEntity())
        }
        dao.upsertAll(entities)
    }
}