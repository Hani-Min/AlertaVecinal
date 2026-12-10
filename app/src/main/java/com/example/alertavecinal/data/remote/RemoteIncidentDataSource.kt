package com.example.alertavecinal.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// Paso 3) Todas las operaciones con la nube (tablas y fotos)
class RemoteIncidentDataSource(private val client: SupabaseClient) {

    // Descarga todos los reportes
    suspend fun fetchAll(): List<IncidentDto> {
        return client.from("incidents").select().decodeList<IncidentDto>()
    }

    // Inserta o actualiza: si un reintento repite el envío, no se duplica
    suspend fun insert(incident: IncidentDto) {
        client.from("incidents").upsert(incident)
    }

    // Registra la confirmación; el trigger de Supabase suma 1 al contador
    suspend fun confirm(reportId: String, userId: String) {
        client.from("confirmations").insert(ConfirmationDto(reportId, userId))
    }

    suspend fun updateStatus(reportId: String, status: String) {
        client.from("incidents").update(mapOf("status" to status)) {
            filter { eq("id", reportId) }
        }
    }

    // Sube la foto al bucket y regresa su URL pública
    suspend fun uploadPhoto(localPath: String, reportId: String): String {
        val bytes = withContext(Dispatchers.IO) { File(localPath).readBytes() }
        val bucket = client.storage.from("incident-photos")
        val fileName = "$reportId.jpg"
        bucket.upload(fileName, bytes) { upsert = true }
        return bucket.publicUrl(fileName)
    }
}