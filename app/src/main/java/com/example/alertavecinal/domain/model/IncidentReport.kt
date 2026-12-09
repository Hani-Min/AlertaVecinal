package com.example.alertavecinal.domain.model

// Paso 1) Entidad central: un reporte ciudadano (Kotlin puro, sin Android)
data class IncidentReport(
    val id: String,
    val title: String,
    val description: String,
    val category: Category,
    val status: ReportStatus,
    val location: GeoPoint,
    val photoUrl: String,
    val authorId: String,
    val confirmations: Int,
    val createdAt: Long,
    // true si el reporte se guardó sin internet y falta subirlo
    val pendingSync: Boolean = false
)

data class GeoPoint(
    val latitude: Double,
    val longitude: Double
)

enum class Category { BACHE, ALUMBRADO, BASURA, SEGURIDAD, OTRO }

// Ciclo de vida de la incidencia
enum class ReportStatus { PENDIENTE, EN_REVISION, RESUELTO }