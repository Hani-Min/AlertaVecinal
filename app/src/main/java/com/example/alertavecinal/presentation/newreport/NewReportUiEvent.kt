package com.example.alertavecinal.presentation.newreport

import com.example.alertavecinal.domain.model.Category

sealed class NewReportUiEvent {
    data class TitleChanged(val title: String) : NewReportUiEvent()
    data class DescriptionChanged(val description: String) : NewReportUiEvent()
    data class CategoryChanged(val category: Category) : NewReportUiEvent()
    data class PhotoSelected(val path: String?) : NewReportUiEvent()
    data class CameraPermissionResult(val granted: Boolean) : NewReportUiEvent()
    data object FetchLocation : NewReportUiEvent()
    data object Submit : NewReportUiEvent()
    data object ClearError : NewReportUiEvent()
}
