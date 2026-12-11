package com.example.alertavecinal.presentation.auth

sealed class AuthUiEvent {
    data class EmailChanged(val email: String) : AuthUiEvent()
    data class PasswordChanged(val password: String) : AuthUiEvent()
    data class ConfirmPasswordChanged(val confirmPassword: String) : AuthUiEvent()
    data object ToggleAuthMode : AuthUiEvent()
    data object Submit : AuthUiEvent()
    data object ClearError : AuthUiEvent()
    data object TogglePasswordVisibility : AuthUiEvent()
    data object ToggleConfirmPasswordVisibility : AuthUiEvent()
}
