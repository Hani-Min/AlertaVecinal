package com.example.alertavecinal.presentation.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.model.GeoPoint
import com.example.alertavecinal.domain.repository.IncidentRepository
import com.example.alertavecinal.domain.repository.LocationTracker
import com.example.alertavecinal.domain.usecase.GetNearbyIncidentsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MapViewModel(
    private val locationTracker: LocationTracker,
    private val getNearbyIncidentsUseCase: GetNearbyIncidentsUseCase,
    private val incidentRepository: IncidentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private var incidentsJob: Job? = null

    // Ubicación por defecto si falla el GPS (Centro de CDMX)
    private val defaultCenter = GeoPoint(19.432608, -99.133209)

    fun onEvent(event: MapUiEvent) {
        when (event) {
            is MapUiEvent.PermissionResult -> {
                _uiState.update { it.copy(locationPermissionGranted = event.granted) }
                if (event.granted) {
                    loadData(isRefresh = false)
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "Se requiere permiso de ubicación para mostrar tu posición y calcular los reportes cercanos."
                        )
                    }
                }
            }

            MapUiEvent.Refresh -> {
                loadData(isRefresh = true)
            }

            is MapUiEvent.SelectReport -> {
                _uiState.update { it.copy(selectedReport = event.report) }
            }

            MapUiEvent.ClearError -> {
                _uiState.update { it.copy(error = null) }
            }
        }
    }

    private fun loadData(isRefresh: Boolean) {
        if (isRefresh) {
            _uiState.update { it.copy(isRefreshing = true, error = null) }
        } else {
            _uiState.update { it.copy(isLoading = true, error = null) }
        }

        viewModelScope.launch {
            // Sincronizar reportes pendientes si hay conexión
            try {
                incidentRepository.syncPendingReports()
                _uiState.update { it.copy(isOffline = false) }
            } catch (_: Exception) {
                _uiState.update { it.copy(isOffline = true) }
            }

            // Obtener ubicación GPS
            val location = locationTracker.getCurrentLocation()
            val centerToUse = location ?: defaultCenter

            _uiState.update {
                it.copy(
                    currentLocation = location,
                    error = if (location == null && it.locationPermissionGranted) {
                        "No se pudo obtener tu ubicación actual. Mostrando reportes cerca de la zona predeterminada."
                    } else it.error
                )
            }

            observeIncidents(centerToUse)
        }
    }

    private fun observeIncidents(center: GeoPoint) {
        incidentsJob?.cancel()
        incidentsJob = getNearbyIncidentsUseCase(center)
            .onEach { incidentsList ->
                _uiState.update {
                    it.copy(
                        incidents = incidentsList,
                        isLoading = false,
                        isRefreshing = false
                    )
                }
            }
            .launchIn(viewModelScope)
    }
}
