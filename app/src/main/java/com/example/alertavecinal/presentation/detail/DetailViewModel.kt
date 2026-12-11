package com.example.alertavecinal.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.repository.IncidentRepository
import com.example.alertavecinal.domain.usecase.ConfirmReportUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val incidentRepository: IncidentRepository,
    private val confirmReportUseCase: ConfirmReportUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val reportId: String = savedStateHandle.get<String>("reportId").orEmpty()

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        val currentUserId = authRepository.currentUserId()
        _uiState.update { it.copy(currentUserId = currentUserId) }
        observeReport()
    }

    fun onEvent(event: DetailUiEvent) {
        when (event) {
            DetailUiEvent.ConfirmReport -> {
                confirmReport()
            }

            DetailUiEvent.ClearError -> {
                _uiState.update { it.copy(error = null) }
            }
        }
    }

    private fun observeReport() {
        if (reportId.isBlank()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    error = "El identificador de la incidencia no es válido."
                )
            }
            return
        }

        incidentRepository.observeIncident(reportId)
            .onEach { report ->
                _uiState.update { currentState ->
                    val isAuthor = report != null && report.authorId == currentState.currentUserId
                    currentState.copy(
                        report = report,
                        isAuthor = isAuthor,
                        isLoading = false,
                        error = if (report == null) "No se encontró el reporte solicitado." else null
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun confirmReport() {
        if (reportId.isBlank()) return

        val currentState = _uiState.value
        if (currentState.isConfirming || currentState.hasConfirmed) return

        if (currentState.isAuthor) {
            _uiState.update { it.copy(error = "No puedes confirmar un reporte creado por ti mismo.") }
            return
        }

        _uiState.update { it.copy(isConfirming = true, error = null) }

        viewModelScope.launch {
            val result = confirmReportUseCase(reportId)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isConfirming = false,
                            hasConfirmed = true,
                            error = null
                        )
                    }
                },
                onFailure = { throwable ->
                    val errorMessage = mapThrowableToMessage(throwable)
                    val alreadyConfirmed = errorMessage.contains("ya confirmaste", ignoreCase = true) ||
                            errorMessage.contains("duplicad", ignoreCase = true)

                    _uiState.update {
                        it.copy(
                            isConfirming = false,
                            hasConfirmed = alreadyConfirmed || it.hasConfirmed,
                            error = errorMessage
                        )
                    }
                }
            )
        }
    }

    private fun mapThrowableToMessage(throwable: Throwable): String {
        val message = throwable.message.orEmpty()
        return when {
            message.contains("duplicate key", ignoreCase = true) ||
                    message.contains("unique constraint", ignoreCase = true) ||
                    message.contains("23505", ignoreCase = true) ->
                "Ya confirmaste este reporte anteriormente."

            message.contains("Debes iniciar sesión", ignoreCase = true) ->
                "Debes iniciar sesión para confirmar reportes."

            message.contains("Unable to resolve host", ignoreCase = true) ||
                    message.contains("Failed to connect", ignoreCase = true) ->
                "Error de conexión. Se requiere internet para confirmar reportes."

            else -> throwable.localizedMessage ?: "No se pudo confirmar el reporte."
        }
    }
}
