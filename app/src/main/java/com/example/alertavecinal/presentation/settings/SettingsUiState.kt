package com.example.alertavecinal.presentation.settings

import com.example.alertavecinal.domain.model.Category

data class SettingsUiState(
    val radiusKm: Float = 5.0f,
    val visibleCategories: Set<Category> = Category.entries.toSet(),
    val darkTheme: Boolean = false,
    val isLoading: Boolean = false,
    val showSignOutDialog: Boolean = false,
    val isSignedOut: Boolean = false,
    val error: String? = null
)
