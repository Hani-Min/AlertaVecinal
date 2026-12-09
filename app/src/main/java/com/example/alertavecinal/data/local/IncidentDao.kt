package com.example.alertavecinal.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

// Paso 2) Consultas a la tabla incidents
@Dao
interface IncidentDao {

    // Lista completa; se actualiza sola cuando cambia la tabla
    @Query("SELECT * FROM incidents ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<IncidentEntity>>

    @Query("SELECT * FROM incidents WHERE id = :id")
    fun observeById(id: String): Flow<IncidentEntity?>

    // Inserta o reemplaza (sirve para guardar lo que llega de la nube)
    @Upsert
    suspend fun upsert(incident: IncidentEntity)

    @Upsert
    suspend fun upsertAll(incidents: List<IncidentEntity>)

    // Cola offline: reportes creados sin internet
    @Query("SELECT * FROM incidents WHERE pendingSync = 1")
    suspend fun getPending(): List<IncidentEntity>

    @Query("UPDATE incidents SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("DELETE FROM incidents WHERE id = :id")
    suspend fun deleteById(id: String)
}