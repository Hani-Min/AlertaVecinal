package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.GeoPoint
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.repository.IncidentRepository
import com.example.alertavecinal.domain.repository.PreferencesRepository
import com.example.alertavecinal.domain.util.DistanceCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

// Paso 4) Reportes dentro del radio y de las categorías elegidas en Ajustes
class GetNearbyIncidentsUseCase(
    private val incidentRepository: IncidentRepository,
    private val preferencesRepository: PreferencesRepository
) {
    operator fun invoke(center: GeoPoint): Flow<List<IncidentReport>> {
        return combine(
            incidentRepository.observeIncidents(),
            preferencesRepository.preferences
        ) { reports, prefs ->
            val cercanos = mutableListOf<IncidentReport>()
            for (report in reports) {
                val distancia = DistanceCalculator.distanceKm(center, report.location)
                if (distancia <= prefs.radiusKm && report.category in prefs.visibleCategories) {
                    cercanos.add(report)
                }
            }
            cercanos
        }
    }
}