package com.example.alertavecinal.presentation.settings

import com.example.alertavecinal.domain.model.Category

sealed class SettingsUiEvent {
    data class RadiusChanged(val radiusKm: Float) : SettingsUiEvent()
    data class RadiusChangeFinished(val radiusKm: Float) : SettingsUiEvent()
    data class CategoryToggled(val category: Category, val visible: Boolean) : SettingsUiEvent()
    data class DarkThemeToggled(val enabled: Boolean) : SettingsUiEvent()
    data object ShowSignOutDialog : SettingsUiEvent()
    data object DismissSignOutDialog : SettingsUiEvent()
    data object ConfirmSignOut : SettingsUiEvent()
    data object ClearError : SettingsUiEvent()
}
