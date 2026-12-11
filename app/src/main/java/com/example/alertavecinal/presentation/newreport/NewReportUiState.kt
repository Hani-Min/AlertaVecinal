package com.example.alertavecinal.presentation.newreport

import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.GeoPoint

data class NewReportUiState(
    val title: String = "",
    val description: String = "",
    val category: Category = Category.BACHE,
    val location: GeoPoint? = null,
    val photoPath: String? = null,
    val isLoading: Boolean = false,
    val isFetchingLocation: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
    val cameraPermissionGranted: Boolean = false
)
