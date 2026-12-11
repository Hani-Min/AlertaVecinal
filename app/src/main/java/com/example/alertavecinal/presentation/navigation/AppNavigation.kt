package com.example.alertavecinal.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.alertavecinal.presentation.auth.AuthScreen
import com.example.alertavecinal.presentation.map.MapScreen

object Screen {
    const val AUTH = "auth"
    const val MAP = "map"
}

@Composable
fun AppNavigation(
    startDestination: String = Screen.AUTH,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.AUTH) {
            AuthScreen(
                onAuthSuccess = {
                    navController.navigate(Screen.MAP) {
                        popUpTo(Screen.AUTH) {
                            inclusive = true
                        }
                    }
                }
            )
        }
        composable(Screen.MAP) {
            MapScreen()
        }
    }
}
