package com.example.alertavecinal.presentation.map

import com.example.alertavecinal.domain.model.IncidentReport

sealed class MapUiEvent {
    data class PermissionResult(val granted: Boolean) : MapUiEvent()
    data object Refresh : MapUiEvent()
    data class SelectReport(val report: IncidentReport?) : MapUiEvent()
    data object ClearError : MapUiEvent()
}
