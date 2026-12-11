package com.example.alertavecinal.presentation.auth

import com.example.alertavecinal.fakes.FakeAuthRepository
import com.example.alertavecinal.util.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeAuthRepository: FakeAuthRepository
    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        fakeAuthRepository = FakeAuthRepository()
        viewModel = AuthViewModel(fakeAuthRepository)
    }

    @Test
    fun email_vacio_muestra_error_y_no_llama_al_repositorio() {
        viewModel.onEvent(AuthUiEvent.EmailChanged(""))
        viewModel.onEvent(AuthUiEvent.PasswordChanged("123456"))
        viewModel.onEvent(AuthUiEvent.Submit)

        val state = viewModel.uiState.value
        assertEquals("El correo electrónico no puede estar vacío.", state.error)
        assertEquals(0, fakeAuthRepository.signInCallsCount)
    }

    @Test
    fun email_formato_invalido_muestra_error() {
        viewModel.onEvent(AuthUiEvent.EmailChanged("correoInvalidoSinArroba"))
        viewModel.onEvent(AuthUiEvent.PasswordChanged("123456"))
        viewModel.onEvent(AuthUiEvent.Submit)

        val state = viewModel.uiState.value
        assertEquals("El correo electrónico no tiene un formato válido.", state.error)
        assertEquals(0, fakeAuthRepository.signInCallsCount)
    }

    @Test
    fun contrasena_corta_muestra_error() {
        viewModel.onEvent(AuthUiEvent.EmailChanged("usuario@ejemplo.com"))
        viewModel.onEvent(AuthUiEvent.PasswordChanged("12345"))
        viewModel.onEvent(AuthUiEvent.Submit)

        val state = viewModel.uiState.value
        assertEquals("La contraseña debe tener al menos 6 caracteres.", state.error)
        assertEquals(0, fakeAuthRepository.signInCallsCount)
    }

    @Test
    fun modo_registro_contrasenas_distintas_muestra_error() {
        viewModel.onEvent(AuthUiEvent.ToggleAuthMode) // Cambiar a registro
        viewModel.onEvent(AuthUiEvent.EmailChanged("nuevo@ejemplo.com"))
        viewModel.onEvent(AuthUiEvent.PasswordChanged("123456"))
        viewModel.onEvent(AuthUiEvent.ConfirmPasswordChanged("654321"))
        viewModel.onEvent(AuthUiEvent.Submit)

        val state = viewModel.uiState.value
        assertEquals("Las contraseñas no coinciden.", state.error)
        assertEquals(0, fakeAuthRepository.signUpCallsCount)
    }

    @Test
    fun login_exitoso_autentica_usuario() {
        viewModel.onEvent(AuthUiEvent.EmailChanged("usuario@ejemplo.com"))
        viewModel.onEvent(AuthUiEvent.PasswordChanged("123456"))
        viewModel.onEvent(AuthUiEvent.Submit)

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.isAuthenticated)
        assertNull(state.error)
        assertEquals(1, fakeAuthRepository.signInCallsCount)
    }

    @Test
    fun login_fallido_muestra_mensaje_en_espanol() {
        fakeAuthRepository.shouldFailSignIn = true
        fakeAuthRepository.signInException = Exception("Invalid login credentials")

        viewModel.onEvent(AuthUiEvent.EmailChanged("usuario@ejemplo.com"))
        viewModel.onEvent(AuthUiEvent.PasswordChanged("123456"))
        viewModel.onEvent(AuthUiEvent.Submit)

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.isAuthenticated)
        assertEquals("Credenciales inválidas. Verifica tu correo y contraseña.", state.error)
    }

    @Test
    fun toggle_auth_mode_cambia_modo_y_limpia_error() {
        // Generar un error intencional
        viewModel.onEvent(AuthUiEvent.EmailChanged(""))
        viewModel.onEvent(AuthUiEvent.Submit)
        assertEquals("El correo electrónico no puede estar vacío.", viewModel.uiState.value.error)

        // Cambiar de modo
        viewModel.onEvent(AuthUiEvent.ToggleAuthMode)

        val state = viewModel.uiState.value
        assertTrue(state.isRegisterMode)
        assertNull(state.error)
    }
}
