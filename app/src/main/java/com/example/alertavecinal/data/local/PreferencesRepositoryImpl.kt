package com.example.alertavecinal.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.UserPreferences
import com.example.alertavecinal.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// Paso 4) Archivo de DataStore donde se guardan los ajustes
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

// Paso 5) Implementa el contrato del dominio usando DataStore
class PreferencesRepositoryImpl(private val context: Context) : PreferencesRepository {

    // Claves (nombres) de cada ajuste
    private val radiusKey = doublePreferencesKey("radius_km")
    private val categoriesKey = stringSetPreferencesKey("visible_categories")
    private val darkThemeKey = booleanPreferencesKey("dark_theme")

    override val preferences: Flow<UserPreferences> = context.dataStore.data
        // Si falla la lectura del archivo, usa valores por defecto
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs -> toUserPreferences(prefs) }

    override suspend fun setRadius(radiusKm: Double) {
        context.dataStore.edit { prefs -> prefs[radiusKey] = radiusKm }
    }

    override suspend fun setVisibleCategories(categories: Set<Category>) {
        // Se guardan los nombres de las categorías como texto
        val names = mutableSetOf<String>()
        for (category in categories) {
            names.add(category.name)
        }
        context.dataStore.edit { prefs -> prefs[categoriesKey] = names }
    }

    override suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[darkThemeKey] = enabled }
    }

    // Paso 6) Convierte lo guardado en DataStore al modelo del dominio
    private fun toUserPreferences(prefs: Preferences): UserPreferences {
        val defaults = UserPreferences()
        val savedNames = prefs[categoriesKey]
        val categories = mutableSetOf<Category>()
        if (savedNames == null) {
            categories.addAll(defaults.visibleCategories)
        } else {
            for (name in savedNames) {
                categories.add(Category.valueOf(name))
            }
        }
        return UserPreferences(
            radiusKm = prefs[radiusKey] ?: defaults.radiusKm,
            visibleCategories = categories,
            darkTheme = prefs[darkThemeKey] ?: defaults.darkTheme
        )
    }
}