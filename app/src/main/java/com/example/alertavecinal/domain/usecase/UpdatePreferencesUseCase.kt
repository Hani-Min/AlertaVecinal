package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.repository.PreferencesRepository

// Paso 4) Guarda los ajustes; el radio debe estar entre 1 y 50 km
class UpdatePreferencesUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    suspend fun setRadius(radiusKm: Double): Result<Unit> {
        if (radiusKm < 1.0 || radiusKm > 50.0) {
            return Result.failure(IllegalArgumentException("El radio debe estar entre 1 y 50 km"))
        }
        preferencesRepository.setRadius(radiusKm)
        return Result.success(Unit)
    }

    suspend fun setVisibleCategories(categories: Set<Category>) {
        preferencesRepository.setVisibleCategories(categories)
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        preferencesRepository.setDarkTheme(enabled)
    }
}