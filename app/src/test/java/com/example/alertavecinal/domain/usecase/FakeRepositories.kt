package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.NewReport
import com.example.alertavecinal.domain.model.ReportStatus
import com.example.alertavecinal.domain.model.UserPreferences
import com.example.alertavecinal.domain.repository.IncidentRepository
import com.example.alertavecinal.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

// Paso 1) Repositorio falso de reportes: guarda la lista en memoria
class FakeIncidentRepository(reports: List<IncidentReport>) : IncidentRepository {
    private val data = MutableStateFlow(reports)
    override fun observeIncidents(): Flow<List<IncidentReport>> = data
    override fun observeIncident(id: String): Flow<IncidentReport?> = flowOf(null)
    override suspend fun createReport(report: NewReport, authorId: String) = Result.success(Unit)
    override suspend fun confirmReport(reportId: String, userId: String) = Result.success(Unit)
    override suspend fun updateStatus(reportId: String, status: ReportStatus) = Result.success(Unit)
    override suspend fun syncPendingReports() {}
}

// Paso 2) Repositorio falso de preferencias (en lugar de DataStore)
class FakePreferencesRepository : PreferencesRepository {
    val data = MutableStateFlow(UserPreferences())
    override val preferences: Flow<UserPreferences> = data
    override suspend fun setRadius(radiusKm: Double) {
        data.value = data.value.copy(radiusKm = radiusKm)
    }
    override suspend fun setVisibleCategories(categories: Set<Category>) {
        data.value = data.value.copy(visibleCategories = categories)
    }
    override suspend fun setDarkTheme(enabled: Boolean) {
        data.value = data.value.copy(darkTheme = enabled)
    }
}