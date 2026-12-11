package com.example.alertavecinal.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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
            ProvisionalScreen(title = "Pantalla de Ajustes (Provisional)")
        }
    }
}

@Composable
private fun ProvisionalScreen(title: String) {
    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
