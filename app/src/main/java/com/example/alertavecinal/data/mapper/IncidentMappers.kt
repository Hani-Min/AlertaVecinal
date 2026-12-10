package com.example.alertavecinal.data.mapper

import com.example.alertavecinal.data.local.IncidentEntity
import com.example.alertavecinal.data.remote.IncidentDto
import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.GeoPoint
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.ReportStatus

// Paso 1) Room -> dominio (lo que usan las pantallas)
fun IncidentEntity.toDomain(): IncidentReport {
    return IncidentReport(
        id = id,
        title = title,
        description = description,
        category = Category.valueOf(category),
        status = ReportStatus.valueOf(status),
        location = GeoPoint(latitude, longitude),
        photoUrl = photoUrl,
        authorId = authorId,
        confirmations = confirmations,
        createdAt = createdAt,
        pendingSync = pendingSync
    )
}

// Paso 2) Nube -> Room (lo que llega de Supabase ya está sincronizado)
fun IncidentDto.toEntity(): IncidentEntity {
    return IncidentEntity(
        id = id,
        title = title,
        description = description,
        category = category,
        status = status,
        latitude = latitude,
        longitude = longitude,
        photoUrl = photoUrl,
        authorId = authorId,
        confirmations = confirmations,
        createdAt = createdAt,
        pendingSync = false
    )
}

// Paso 3) Room -> nube, con la URL pública de la foto ya subida
fun IncidentEntity.toDto(uploadedPhotoUrl: String): IncidentDto {
    return IncidentDto(
        id = id,
        title = title,
        description = description,
        category = category,
        status = status,
        latitude = latitude,
        longitude = longitude,
        photoUrl = uploadedPhotoUrl,
        authorId = authorId,
        confirmations = confirmations,
        createdAt = createdAt
    )
}

// Paso 4) Convierte una lista completa (sin lambdas, con for)
fun toDomainList(entities: List<IncidentEntity>): List<IncidentReport> {
    val result = mutableListOf<IncidentReport>()
    for (entity in entities) {
        result.add(entity.toDomain())
    }
    return result
}