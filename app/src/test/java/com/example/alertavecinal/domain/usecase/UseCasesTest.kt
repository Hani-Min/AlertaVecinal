package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.GeoPoint
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.ReportStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UseCasesTest {

    // Paso 3) Centro de prueba: Oaxaca
    private val oaxaca = GeoPoint(17.0732, -96.7266)
    private val cdmx = GeoPoint(19.4326, -99.1332) // a unos 360 km

    private fun report(id: String, category: Category, location: GeoPoint): IncidentReport {
        return IncidentReport(
            id = id, title = "Reporte $id", description = "Prueba",
            category = category, status = ReportStatus.PENDIENTE,
            location = location, photoUrl = "", authorId = "user1",
            confirmations = 0, createdAt = 0L
        )
    }

    // Paso 4) Solo regresa los reportes dentro del radio (5 km por defecto)
    @Test
    fun nearbyIncidents_filtraPorDistancia() = runTest {
        val incidents = FakeIncidentRepository(
            listOf(
                report("1", Category.BACHE, oaxaca),
                report("2", Category.BACHE, cdmx)
            )
        )
        val useCase = GetNearbyIncidentsUseCase(
            incidentRepository = incidents,
            preferencesRepository = FakePreferencesRepository()
        )

        val result = useCase(oaxaca).first()

        assertEquals(1, result.size)
        assertEquals("1", result[0].id)
    }

    // Paso 5) Solo regresa las categorías visibles
    @Test
    fun nearbyIncidents_filtraPorCategoria() = runTest {
        val incidents = FakeIncidentRepository(
            listOf(
                report("1", Category.BACHE, oaxaca),
                report("2", Category.BASURA, oaxaca)
            )
        )
        val prefs = FakePreferencesRepository()
        prefs.setVisibleCategories(setOf(Category.BASURA))
        val useCase = GetNearbyIncidentsUseCase(
            incidentRepository = incidents,
            preferencesRepository = prefs
        )

        val result = useCase(oaxaca).first()

        assertEquals(1, result.size)
        assertEquals(Category.BASURA, result[0].category)
    }

    // Paso 6) Rechaza un radio fuera de 1 a 50 km y no lo guarda
    @Test
    fun updatePreferences_rechazaRadioInvalido() = runTest {
        val prefs = FakePreferencesRepository()
        val useCase = UpdatePreferencesUseCase(prefs)

        val result = useCase.setRadius(0.5)

        assertTrue(result.isFailure)
        assertEquals(5.0, prefs.data.value.radiusKm, 0.0)
    }

    // Paso 7) Acepta un radio válido y lo guarda
    @Test
    fun updatePreferences_aceptaRadioValido() = runTest {
        val prefs = FakePreferencesRepository()
        val useCase = UpdatePreferencesUseCase(prefs)

        val result = useCase.setRadius(10.0)

        assertTrue(result.isSuccess)
        assertEquals(10.0, prefs.data.value.radiusKm, 0.0)
    }
}