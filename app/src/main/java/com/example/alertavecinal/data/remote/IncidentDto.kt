package com.example.alertavecinal.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Paso 2) Forma en que viaja un reporte hacia/desde la tabla incidents
// @SerialName une el nombre de Kotlin con la columna de la base de datos
@Serializable
data class IncidentDto(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val status: String,
    val latitude: Double,
    val longitude: Double,
    @SerialName("photo_url") val photoUrl: String,
    @SerialName("author_id") val authorId: String,
    val confirmations: Int = 0,
    @SerialName("created_at") val createdAt: Long
)

// Fila de la tabla confirmations
@Serializable
data class ConfirmationDto(
    @SerialName("report_id") val reportId: String,
    @SerialName("user_id") val userId: String
)