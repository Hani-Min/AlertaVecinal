package com.example.alertavecinal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.alertavecinal.domain.model.UserPreferences
import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.repository.PreferencesRepository
import com.example.alertavecinal.presentation.navigation.AppNavigation
import com.example.alertavecinal.presentation.navigation.Screen
import com.example.alertavecinal.ui.theme.AlertaVecinalTheme
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val authRepository: AuthRepository by inject()
    private val preferencesRepository: PreferencesRepository by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val startDestination = if (authRepository.currentUserId() != null) {
            Screen.MAP
        } else {
            Screen.AUTH
        }

        setContent {
            val userPrefs by preferencesRepository.preferences.collectAsStateWithLifecycle(
                initialValue = UserPreferences()
            )

            AlertaVecinalTheme(darkTheme = userPrefs.darkTheme) {
                AppNavigation(startDestination = startDestination)
            }
        }
    }
}
