package com.carecircle.app.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carecircle.app.ui.screens.dashboard.FamilyDashboardScreen
import com.carecircle.app.ui.screens.emergency.EmergencySosScreen
import com.carecircle.app.ui.screens.health.HealthVitalsScreen
import com.carecircle.app.ui.screens.medicines.MedicineScheduleScreen
import com.carecircle.app.ui.screens.senior.SeniorDashboardScreen
import com.carecircle.app.ui.theme.*
import com.carecircle.app.viewmodel.CareCircleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    viewModel: CareCircleViewModel,
    onLogout: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val isTe = uiState.isTelugu

    var selectedTab by remember { mutableStateOf(if (uiState.isSeniorMode) 1 else 0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = uiState.currentFamily?.name ?: "CareCircle Family",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalText
                        )
                        Text(
                            text = "${uiState.currentUser?.fullName ?: "User"} (${uiState.currentUser?.role ?: "family"})",
                            fontSize = 12.sp,
                            color = SlateMuted
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                ),
                actions = {
                    // Language Toggle Pill
                    TextButton(onClick = { viewModel.toggleLanguage(!isTe) }) {
                        Text(
                            text = if (isTe) "తెలుగు" else "English",
                            fontWeight = FontWeight.Bold,
                            color = RoyalPurple,
                            fontSize = 13.sp
                        )
                    }

                    // Logout Button
                    IconButton(onClick = { viewModel.logout(onLogout) }) {
                        Icon(
                            imageVector = Icons.Filled.ExitToApp,
                            contentDescription = "Log Out",
                            tint = SlateMuted
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                // 1. Family Home Dashboard
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
                    label = { Text(if (isTe) "హోమ్" else "Home", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoyalPurple,
                        selectedTextColor = RoyalPurple,
                        indicatorColor = LavenderContainer
                    )
                )

                // 2. Senior Mode (Accessible View)
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Filled.Person, contentDescription = "Senior") },
                    label = { Text(if (isTe) "సీనియర్" else "Senior", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoyalPurple,
                        selectedTextColor = RoyalPurple,
                        indicatorColor = LavenderContainer
                    )
                )

                // 3. Medicines
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Filled.Medication, contentDescription = "Medicines") },
                    label = { Text(if (isTe) "మందులు" else "Meds", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoyalPurple,
                        selectedTextColor = RoyalPurple,
                        indicatorColor = LavenderContainer
                    )
                )

                // 4. Health Vitals
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Filled.Favorite, contentDescription = "Vitals") },
                    label = { Text(if (isTe) "ఆరోగ్యం" else "Vitals", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoyalPurple,
                        selectedTextColor = RoyalPurple,
                        indicatorColor = LavenderContainer
                    )
                )

                // 5. Emergency SOS
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Filled.Warning, contentDescription = "SOS", tint = EmergencyRed) },
                    label = { Text("SOS", fontSize = 11.sp, color = EmergencyRed, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = EmergencyRed,
                        selectedTextColor = EmergencyRed,
                        indicatorColor = EmergencyRedContainer
                    )
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedTab) {
                0 -> FamilyDashboardScreen(
                    viewModel = viewModel,
                    onNavigateToMedicines = { selectedTab = 2 },
                    onNavigateToEmergency = { selectedTab = 4 },
                    onNavigateToHealth = { selectedTab = 3 },
                    onNavigateToSeniorMode = { selectedTab = 1 }
                )
                1 -> SeniorDashboardScreen(
                    viewModel = viewModel,
                    onNavigateToEmergency = { selectedTab = 4 },
                    onNavigateToFamilyDashboard = { selectedTab = 0 }
                )
                2 -> MedicineScheduleScreen(
                    viewModel = viewModel,
                    onNavigateBack = { selectedTab = 0 }
                )
                3 -> HealthVitalsScreen(
                    viewModel = viewModel
                )
                4 -> EmergencySosScreen(
                    viewModel = viewModel,
                    onNavigateBack = { selectedTab = 0 }
                )
            }
        }
    }
}
