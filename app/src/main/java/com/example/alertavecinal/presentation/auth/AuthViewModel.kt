package com.example.alertavecinal.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun onEvent(event: AuthUiEvent) {
        when (event) {
            is AuthUiEvent.EmailChanged -> {
                _uiState.update { it.copy(email = event.email, error = null) }
            }

            is AuthUiEvent.PasswordChanged -> {
                _uiState.update { it.copy(password = event.password, error = null) }
            }

            is AuthUiEvent.ConfirmPasswordChanged -> {
                _uiState.update { it.copy(confirmPassword = event.confirmPassword, error = null) }
            }

            AuthUiEvent.ToggleAuthMode -> {
                _uiState.update {
                    it.copy(
                        isRegisterMode = !it.isRegisterMode,
                        error = null,
                        confirmPassword = ""
                    )
                }
            }

            AuthUiEvent.TogglePasswordVisibility -> {
                _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            }

            AuthUiEvent.ToggleConfirmPasswordVisibility -> {
                _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
            }

            AuthUiEvent.ClearError -> {
                _uiState.update { it.copy(error = null) }
            }

            AuthUiEvent.Submit -> {
                submitAuth()
            }
        }
    }

    private fun submitAuth() {
        val currentState = _uiState.value
        val email = currentState.email.trim()
        val password = currentState.password
        val confirmPassword = currentState.confirmPassword
        val isRegister = currentState.isRegisterMode

        val validationError = validateInputs(email, password, confirmPassword, isRegister)
        if (validationError != null) {
            _uiState.update { it.copy(error = validationError) }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            val result = if (isRegister) {
                authRepository.signUp(email, password)
            } else {
                authRepository.signIn(email, password)
            }

            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            error = null
                        )
                    }
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = mapThrowableToMessage(throwable, isRegister)
                        )
                    }
                }
            )
        }
    }

    private fun validateInputs(
        email: String,
        password: String,
        confirmPassword: String,
        isRegister: Boolean
    ): String? {
        if (email.isBlank()) {
            return "El correo electrónico no puede estar vacío."
        }
        if (!emailRegex.matches(email)) {
            return "El correo electrónico no tiene un formato válido."
        }
        if (password.isBlank()) {
            return "La contraseña no puede estar vacía."
        }
        if (password.length < 6) {
            return "La contraseña debe tener al menos 6 caracteres."
        }
        if (isRegister) {
            if (confirmPassword.isBlank()) {
                return "Debes confirmar tu contraseña."
            }
            if (password != confirmPassword) {
                return "Las contraseñas no coinciden."
            }
        }
        return null
    }

    private fun mapThrowableToMessage(throwable: Throwable, isRegister: Boolean): String {
        val rawMessage = throwable.message.orEmpty()
        return when {
            rawMessage.contains("Invalid login credentials", ignoreCase = true) ->
                "Credenciales inválidas. Verifica tu correo y contraseña."

            rawMessage.contains("User already registered", ignoreCase = true) ->
                "Ya existe una cuenta registrada con este correo electrónico."

            rawMessage.contains("Password should be at least", ignoreCase = true) ->
                "La contraseña debe tener al menos 6 caracteres."

            rawMessage.contains("Unable to resolve host", ignoreCase = true) ||
                    rawMessage.contains("Failed to connect", ignoreCase = true) ->
                "Error de conexión. Verifica tu conexión a internet."

            else -> throwable.localizedMessage ?: if (isRegister) {
                "Ocurrió un error al crear la cuenta."
            } else {
                "Ocurrió un error al iniciar sesión."
            }
        }
    }
}
