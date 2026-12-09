package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.repository.IncidentRepository

// Paso 4) Voto de confirmación (el voto único se garantiza en data/nube)
class ConfirmReportUseCase(
    private val incidentRepository: IncidentRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(reportId: String): Result<Unit> {
        val userId = authRepository.currentUserId()
            ?: return Result.failure(IllegalStateException("Debes iniciar sesión"))
        return incidentRepository.confirmReport(reportId, userId)
    }
}