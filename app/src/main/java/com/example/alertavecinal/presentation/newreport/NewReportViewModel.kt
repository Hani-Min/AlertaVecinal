package com.example.alertavecinal.presentation.newreport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.model.NewReport
import com.example.alertavecinal.domain.repository.LocationTracker
import com.example.alertavecinal.domain.usecase.CreateReportUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NewReportViewModel(
    private val createReportUseCase: CreateReportUseCase,
    private val locationTracker: LocationTracker
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewReportUiState())
    val uiState: StateFlow<NewReportUiState> = _uiState.asStateFlow()

    init {
        fetchLocation()
    }

    fun onEvent(event: NewReportUiEvent) {
        when (event) {
            is NewReportUiEvent.TitleChanged -> {
                _uiState.update { it.copy(title = event.title, error = null) }
            }

            is NewReportUiEvent.DescriptionChanged -> {
                _uiState.update { it.copy(description = event.description, error = null) }
            }

            is NewReportUiEvent.CategoryChanged -> {
                _uiState.update { it.copy(category = event.category, error = null) }
            }

            is NewReportUiEvent.PhotoSelected -> {
                _uiState.update { it.copy(photoPath = event.path, error = null) }
            }

            is NewReportUiEvent.CameraPermissionResult -> {
                _uiState.update { it.copy(cameraPermissionGranted = event.granted) }
            }

            NewReportUiEvent.FetchLocation -> {
                fetchLocation()
            }

            NewReportUiEvent.ClearError -> {
                _uiState.update { it.copy(error = null) }
            }

            NewReportUiEvent.Submit -> {
                submitReport()
            }
        }
    }

    private fun fetchLocation() {
        _uiState.update { it.copy(isFetchingLocation = true, error = null) }
        viewModelScope.launch {
            val location = locationTracker.getCurrentLocation()
            _uiState.update {
                it.copy(
                    location = location,
                    isFetchingLocation = false,
                    error = if (location == null) "No se pudo obtener la ubicación GPS. Toca reintentar." else it.error
                )
            }
        }
    }

    private fun submitReport() {
        val currentState = _uiState.value
        val title = currentState.title.trim()
        val description = currentState.description.trim()
        val category = currentState.category
        val location = currentState.location
        val photoPath = currentState.photoPath

        if (title.isBlank()) {
            _uiState.update { it.copy(error = "El título es obligatorio.") }
            return
        }

        if (description.isBlank()) {
            _uiState.update { it.copy(error = "La descripción es obligatoria.") }
            return
        }

        if (location == null) {
            _uiState.update { it.copy(error = "Se requiere obtener la ubicación antes de enviar el reporte.") }
            return
        }

        if (photoPath == null) {
            _uiState.update { it.copy(error = "Es obligatorio agregar una fotografía del incidente.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            val report = NewReport(
                title = title,
                description = description,
                category = category,
                location = location,
                photoPath = photoPath
            )

            val result = createReportUseCase(report)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSuccess = true,
                            error = null
                        )
                    }
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = throwable.localizedMessage ?: "Ocurrió un error al crear el reporte."
                        )
                    }
                }
            )
        }
    }
}
