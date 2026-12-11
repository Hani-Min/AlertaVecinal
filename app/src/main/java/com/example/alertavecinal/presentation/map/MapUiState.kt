package com.example.alertavecinal.presentation.map

import com.example.alertavecinal.domain.model.GeoPoint
import com.example.alertavecinal.domain.model.IncidentReport

data class MapUiState(
    val currentLocation: GeoPoint? = null,
    val incidents: List<IncidentReport> = emptyList(),
    val selectedReport: IncidentReport? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val isOffline: Boolean = false,
    val locationPermissionGranted: Boolean = false
)
