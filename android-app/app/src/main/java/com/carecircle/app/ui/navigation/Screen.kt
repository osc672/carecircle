package com.carecircle.app.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object FamilyOnboarding : Screen("family_onboarding")
    object MainApp : Screen("main_app")
    object SeniorDashboard : Screen("senior_dashboard")
    object FamilyDashboard : Screen("family_dashboard")
    object Medicines : Screen("medicines")
    object EmergencySos : Screen("emergency_sos")
    object HealthVitals : Screen("health_vitals")
}
