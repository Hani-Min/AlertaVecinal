package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.NewReport
import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.repository.IncidentRepository

// Paso 4) Valida el formulario antes de crear el reporte
class CreateReportUseCase(
    private val incidentRepository: IncidentRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(report: NewReport): Result<Unit> {
        val userId = authRepository.currentUserId()
            ?: return Result.failure(IllegalStateException("Debes iniciar sesión"))
        if (report.title.isBlank()) {
            return Result.failure(IllegalArgumentException("El título es obligatorio"))
        }
        if (report.description.isBlank()) {
            return Result.failure(IllegalArgumentException("La descripción es obligatoria"))
        }
        if (report.location == null) {
            return Result.failure(IllegalArgumentException("No se obtuvo la ubicación"))
        }
        if (report.photoPath == null) {
            return Result.failure(IllegalArgumentException("Agrega una fotografía"))
        }
        return incidentRepository.createReport(report, userId)
    }
}