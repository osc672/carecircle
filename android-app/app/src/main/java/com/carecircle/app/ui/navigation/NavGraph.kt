package com.carecircle.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.carecircle.app.ui.screens.auth.LoginScreen
import com.carecircle.app.ui.screens.auth.RegisterScreen
import com.carecircle.app.ui.screens.dashboard.FamilyDashboardScreen
import com.carecircle.app.ui.screens.emergency.EmergencySosScreen
import com.carecircle.app.ui.screens.family.FamilyCircleOnboardingScreen
import com.carecircle.app.ui.screens.health.HealthVitalsScreen
import com.carecircle.app.ui.screens.main.MainAppScreen
import com.carecircle.app.ui.screens.medicines.MedicineScheduleScreen
import com.carecircle.app.ui.screens.senior.SeniorDashboardScreen
import com.carecircle.app.viewmodel.CareCircleViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: CareCircleViewModel,
    startDestination: String = if (viewModel.uiState.value.isLoggedIn) Screen.MainApp.route else Screen.Login.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // 1. Login Screen (Phone, Email, Google Sign-in, 1-tap quick demo login)
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    val role = viewModel.uiState.value.currentUser?.role
                    val hasFamily = viewModel.uiState.value.currentFamily != null || role == "admin" || role == "caregiver"
                    val destination = if (hasFamily) Screen.MainApp.route else Screen.FamilyOnboarding.route
                    navController.navigate(destination) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        // 2. Registration Screen (Senior, Family, Caregiver)
        composable(Screen.Register.route) {
            RegisterScreen(
                viewModel = viewModel,
                onRegisterSuccess = {
                    val role = viewModel.uiState.value.currentUser?.role
                    val destination = if (role == "admin" || role == "caregiver") Screen.MainApp.route else Screen.FamilyOnboarding.route
                    navController.navigate(destination) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // 3. Family Circle Onboarding (Create new or join with 6-digit code)
        composable(Screen.FamilyOnboarding.route) {
            FamilyCircleOnboardingScreen(
                viewModel = viewModel,
                onComplete = {
                    navController.navigate(Screen.MainApp.route) {
                        popUpTo(Screen.FamilyOnboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // 4. Main App Container (Top bar with family & logout, 5-tab Bottom Navigation)
        composable(Screen.MainApp.route) {
            MainAppScreen(
                viewModel = viewModel,
                onLogout = {
                    viewModel.logout {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        // Standalone routes for direct navigation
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
                onNavigateToHealth = { navController.navigate(Screen.HealthVitals.route) },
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

        composable(Screen.HealthVitals.route) {
            HealthVitalsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
