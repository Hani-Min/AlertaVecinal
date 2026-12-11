package com.example.alertavecinal.fakes

import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.UserPreferences
import com.example.alertavecinal.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FakePreferencesRepository : PreferencesRepository {

    private val _preferences = MutableStateFlow(UserPreferences())
    override val preferences: Flow<UserPreferences> = _preferences.asStateFlow()

    override suspend fun setRadius(radiusKm: Double) {
        _preferences.update { it.copy(radiusKm = radiusKm) }
    }

    override suspend fun setVisibleCategories(categories: Set<Category>) {
        _preferences.update { it.copy(visibleCategories = categories) }
    }

    override suspend fun setDarkTheme(enabled: Boolean) {
        _preferences.update { it.copy(darkTheme = enabled) }
    }
}
