package com.example.alertavecinal.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.alertavecinal.presentation.auth.AuthScreen
import com.example.alertavecinal.presentation.detail.DetailScreen
import com.example.alertavecinal.presentation.map.MapScreen
import com.example.alertavecinal.presentation.newreport.NewReportScreen
import com.example.alertavecinal.presentation.settings.SettingsScreen

object Screen {
    const val AUTH = "auth"
    const val MAP = "map"
    const val NEW_REPORT = "new_report"
    const val SETTINGS = "settings"
    const val DETAIL = "detail/{reportId}"

    fun detailRoute(reportId: String) = "detail/$reportId"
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
            MapScreen(
                onNavigateToNewReport = { navController.navigate(Screen.NEW_REPORT) },
                onNavigateToSettings = { navController.navigate(Screen.SETTINGS) },
                onNavigateToDetail = { reportId ->
                    navController.navigate(Screen.detailRoute(reportId))
                }
            )
        }
        composable(Screen.NEW_REPORT) {
            NewReportScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.DETAIL,
            arguments = listOf(
                navArgument("reportId") { type = NavType.StringType }
            )
        ) {
            DetailScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.SETTINGS) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onSignedOut = {
                    navController.navigate(Screen.AUTH) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
