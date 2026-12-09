package com.example.alertavecinal.domain.repository

import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

// Paso 2) Contrato de ajustes locales
interface PreferencesRepository {
    val preferences: Flow<UserPreferences>
    suspend fun setRadius(radiusKm: Double)
    suspend fun setVisibleCategories(categories: Set<Category>)
    suspend fun setDarkTheme(enabled: Boolean)
}