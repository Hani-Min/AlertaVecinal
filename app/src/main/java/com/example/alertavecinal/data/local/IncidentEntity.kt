package com.example.alertavecinal.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Paso 1) Tabla de Room: copia local (caché) de cada reporte
// category y status se guardan como texto para no usar convertidores
@Entity(tableName = "incidents")
data class IncidentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val status: String,
    val latitude: Double,
    val longitude: Double,
    // Si pendingSync es true, aquí va la ruta local de la foto
    val photoUrl: String,
    val authorId: String,
    val confirmations: Int,
    val createdAt: Long,
    val pendingSync: Boolean
)