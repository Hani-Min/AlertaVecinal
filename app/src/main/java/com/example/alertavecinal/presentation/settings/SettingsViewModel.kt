package com.example.alertavecinal.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.repository.PreferencesRepository
import com.example.alertavecinal.domain.usecase.UpdatePreferencesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val updatePreferencesUseCase: UpdatePreferencesUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        observePreferences()
    }

    fun onEvent(event: SettingsUiEvent) {
        when (event) {
            is SettingsUiEvent.RadiusChanged -> {
                _uiState.update { it.copy(radiusKm = event.radiusKm) }
            }

            is SettingsUiEvent.RadiusChangeFinished -> {
                saveRadius(event.radiusKm)
            }

            is SettingsUiEvent.CategoryToggled -> {
                toggleCategory(event)
            }

            is SettingsUiEvent.DarkThemeToggled -> {
                toggleDarkTheme(event.enabled)
            }

            SettingsUiEvent.ShowSignOutDialog -> {
                _uiState.update { it.copy(showSignOutDialog = true) }
            }

            SettingsUiEvent.DismissSignOutDialog -> {
                _uiState.update { it.copy(showSignOutDialog = false) }
            }

            SettingsUiEvent.ConfirmSignOut -> {
                signOut()
            }

            SettingsUiEvent.ClearError -> {
                _uiState.update { it.copy(error = null) }
            }
        }
    }

    private fun observePreferences() {
        preferencesRepository.preferences
            .onEach { prefs ->
                _uiState.update { currentState ->
                    currentState.copy(
                        radiusKm = prefs.radiusKm.toFloat(),
                        visibleCategories = prefs.visibleCategories,
                        darkTheme = prefs.darkTheme
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun saveRadius(radiusKm: Float) {
        viewModelScope.launch {
            val result = updatePreferencesUseCase.setRadius(radiusKm.toDouble())
            result.onFailure { throwable ->
                _uiState.update {
                    it.copy(error = throwable.localizedMessage ?: "Error al actualizar el radio")
                }
            }
        }
    }

    private fun toggleCategory(event: SettingsUiEvent.CategoryToggled) {
        viewModelScope.launch {
            val currentCategories = _uiState.value.visibleCategories.toMutableSet()
            if (event.visible) {
                currentCategories.add(event.category)
            } else {
                currentCategories.remove(event.category)
            }
            updatePreferencesUseCase.setVisibleCategories(currentCategories)
        }
    }

    private fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            updatePreferencesUseCase.setDarkTheme(enabled)
        }
    }

    private fun signOut() {
        _uiState.update { it.copy(isLoading = true, showSignOutDialog = false) }
        viewModelScope.launch {
            try {
                authRepository.signOut()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isSignedOut = true
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.localizedMessage ?: "Error al cerrar sesión"
                    )
                }
            }
        }
    }
}
