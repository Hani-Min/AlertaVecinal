package com.example.alertavecinal.domain.model

// Paso 1) Ajustes del usuario guardados con DataStore
data class UserPreferences(
    val radiusKm: Double = 5.0,
    val visibleCategories: Set<Category> = Category.entries.toSet(),
    val darkTheme: Boolean = false
)