package com.example.alertavecinal.domain.repository

import com.example.alertavecinal.domain.model.GeoPoint

// Paso 2) Contrato del GPS (la implementación con Android va en data)
interface LocationTracker {
    suspend fun getCurrentLocation(): GeoPoint?
}