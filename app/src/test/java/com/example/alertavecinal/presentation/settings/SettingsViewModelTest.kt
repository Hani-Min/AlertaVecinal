package com.example.alertavecinal.presentation.settings

import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.usecase.UpdatePreferencesUseCase
import com.example.alertavecinal.fakes.FakeAuthRepository
import com.example.alertavecinal.fakes.FakePreferencesRepository
import com.example.alertavecinal.util.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakePreferencesRepository: FakePreferencesRepository
    private lateinit var updatePreferencesUseCase: UpdatePreferencesUseCase
    private lateinit var fakeAuthRepository: FakeAuthRepository
    private lateinit var viewModel: SettingsViewModel

    @Before
    fun setUp() {
        fakePreferencesRepository = FakePreferencesRepository()
        updatePreferencesUseCase = UpdatePreferencesUseCase(fakePreferencesRepository)
        fakeAuthRepository = FakeAuthRepository()
        viewModel = SettingsViewModel(
            fakePreferencesRepository,
            updatePreferencesUseCase,
            fakeAuthRepository
        )
    }

    @Test
    fun radio_inicial_se_carga_desde_preferencias() {
        val state = viewModel.uiState.value
        assertEquals(5.0f, state.radiusKm)
    }

    @Test
    fun cambiar_radio_y_soltar_actualiza_preferencias() {
        viewModel.onEvent(SettingsUiEvent.RadiusChanged(15.0f))
        viewModel.onEvent(SettingsUiEvent.RadiusChangeFinished(15.0f))

        val state = viewModel.uiState.value
        assertEquals(15.0f, state.radiusKm)
    }

    @Test
    fun alternar_categoria_actualiza_categorias_visibles() {
        viewModel.onEvent(SettingsUiEvent.CategoryToggled(Category.BACHE, false))

        val state = viewModel.uiState.value
        assertFalse(state.visibleCategories.contains(Category.BACHE))
    }

    @Test
    fun alternar_modo_oscuro_actualiza_preferencias() {
        viewModel.onEvent(SettingsUiEvent.DarkThemeToggled(true))

        val state = viewModel.uiState.value
        assertTrue(state.darkTheme)
    }

    @Test
    fun confirmar_cierre_de_sesion_llama_a_signOut_y_actualiza_estado() {
        viewModel.onEvent(SettingsUiEvent.ConfirmSignOut)

        val state = viewModel.uiState.value
        assertTrue(state.isSignedOut)
        assertEquals(1, fakeAuthRepository.signOutCallsCount)
    }
}
