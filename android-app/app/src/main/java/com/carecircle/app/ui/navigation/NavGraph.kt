package com.carecircle.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.carecircle.app.ui.screens.dashboard.FamilyDashboardScreen
import com.carecircle.app.ui.screens.emergency.EmergencySosScreen
import com.carecircle.app.ui.screens.medicines.MedicineScheduleScreen
import com.carecircle.app.ui.screens.senior.SeniorDashboardScreen
import com.carecircle.app.viewmodel.CareCircleViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: CareCircleViewModel,
    startDestination: String = Screen.SeniorDashboard.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.SeniorDashboard.route) {
            SeniorDashboardScreen(
                viewModel = viewModel,
                onNavigateToEmergency = { navController.navigate(Screen.EmergencySos.route) },
                onNavigateToFamilyDashboard = { navController.navigate(Screen.FamilyDashboard.route) }
            )
        }

        composable(Screen.FamilyDashboard.route) {
            FamilyDashboardScreen(
                viewModel = viewModel,
                onNavigateToMedicines = { navController.navigate(Screen.Medicines.route) },
                onNavigateToEmergency = { navController.navigate(Screen.EmergencySos.route) },
                onNavigateToHealth = { navController.navigate(Screen.Medicines.route) },
                onNavigateToSeniorMode = { navController.navigate(Screen.SeniorDashboard.route) }
            )
        }

        composable(Screen.EmergencySos.route) {
            EmergencySosScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Medicines.route) {
            MedicineScheduleScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
