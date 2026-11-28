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
import com.carecircle.app.ui.screens.admin.AdminDashboardScreen
import com.carecircle.app.ui.screens.caregiver.CaregiverDashboardScreen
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
    val role = uiState.currentUser?.role ?: "family_member"

    var selectedTab by remember { mutableStateOf(0) }

    LaunchedEffect(uiState.currentUser?.id, uiState.currentUser?.role) {
        selectedTab = 0
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        val headerTitle = when (role) {
                            "senior" -> if (isTe) "${uiState.currentUser?.fullName ?: "లక్ష్మి శర్మ"} (సీనియర్)" else "${uiState.currentUser?.fullName ?: "Senior Citizen"} View"
                            "caregiver" -> if (isTe) "నర్సింగ్ డ్యూటీ స్టేషన్" else "Caregiver Station"
                            "admin" -> "CareCircle Admin Center"
                            else -> uiState.currentFamily?.name ?: "CareCircle Family Hub"
                        }
                        val roleSubtitle = when (role) {
                            "senior" -> if (isTe) "సీనియర్ మోడ్ యాక్టివ్ • పెద్ద అక్షరాలు" else "Senior Mode Active • Large Text"
                            "caregiver" -> "${uiState.currentUser?.fullName ?: "Staff Nurse"} • Duty Active"
                            "admin" -> "${uiState.currentUser?.fullName ?: "Administrator"} • System Control & Users"
                            else -> "${uiState.currentUser?.fullName ?: "Family Member"} • Family Circle"
                        }
                        Text(
                            text = headerTitle,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalText
                        )
                        Text(
                            text = roleSubtitle,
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
                    IconButton(onClick = onLogout) {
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
                // Tab 0
                val tab0Label = when (role) {
                    "admin" -> "Admin Console"
                    "caregiver" -> if (isTe) "డ్యూటీ స్టేషన్" else "Duty Station"
                    "senior" -> if (isTe) "నా స్క్రీన్" else "My View"
                    else -> if (isTe) "హోమ్" else "Home"
                }
                val tab0Icon = when (role) {
                    "admin" -> Icons.Filled.AdminPanelSettings
                    "caregiver" -> Icons.Filled.LocalHospital
                    "senior" -> Icons.Filled.Person
                    else -> Icons.Filled.Home
                }
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(imageVector = tab0Icon, contentDescription = tab0Label) },
                    label = { Text(tab0Label, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoyalPurple,
                        selectedTextColor = RoyalPurple,
                        indicatorColor = LavenderContainer
                    )
                )

                // Tab 1
                val tab1Label = when (role) {
                    "admin" -> "Family Hub"
                    "caregiver" -> if (isTe) "మందులు" else "Med Admin"
                    "senior" -> if (isTe) "కుటుంబం" else "Family"
                    else -> if (isTe) "సీనియర్" else "Senior"
                }
                val tab1Icon = when (role) {
                    "admin" -> Icons.Filled.Group
                    "caregiver" -> Icons.Filled.Medication
                    "senior" -> Icons.Filled.Group
                    else -> Icons.Filled.Person
                }
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(imageVector = tab1Icon, contentDescription = tab1Label) },
                    label = { Text(tab1Label, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoyalPurple,
                        selectedTextColor = RoyalPurple,
                        indicatorColor = LavenderContainer
                    )
                )

                // Tab 2
                val tab2Label = when (role) {
                    "caregiver" -> if (isTe) "వైటల్స్ లాగ్" else "Vitals Log"
                    else -> if (isTe) "మందులు" else "Meds"
                }
                val tab2Icon = when (role) {
                    "caregiver" -> Icons.Filled.Favorite
                    else -> Icons.Filled.Medication
                }
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(imageVector = tab2Icon, contentDescription = tab2Label) },
                    label = { Text(tab2Label, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoyalPurple,
                        selectedTextColor = RoyalPurple,
                        indicatorColor = LavenderContainer
                    )
                )

                // Tab 3
                val tab3Label = when (role) {
                    "caregiver" -> if (isTe) "కుటుంబం" else "Family Hub"
                    else -> if (isTe) "ఆరోగ్యం" else "Vitals"
                }
                val tab3Icon = when (role) {
                    "caregiver" -> Icons.Filled.Group
                    else -> Icons.Filled.Favorite
                }
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(imageVector = tab3Icon, contentDescription = tab3Label) },
                    label = { Text(tab3Label, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoyalPurple,
                        selectedTextColor = RoyalPurple,
                        indicatorColor = LavenderContainer
                    )
                )

                // Tab 4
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
            when (role) {
                "admin" -> {
                    when (selectedTab) {
                        0 -> AdminDashboardScreen(
                            viewModel = viewModel,
                            onNavigateToFamilyDashboard = { selectedTab = 1 },
                            onNavigateToEmergency = { selectedTab = 4 }
                        )
                        1 -> FamilyDashboardScreen(
                            viewModel = viewModel,
                            onNavigateToMedicines = { selectedTab = 2 },
                            onNavigateToEmergency = { selectedTab = 4 },
                            onNavigateToHealth = { selectedTab = 3 },
                            onNavigateToSeniorMode = { selectedTab = 1 }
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
                "caregiver" -> {
                    when (selectedTab) {
                        0 -> CaregiverDashboardScreen(
                            viewModel = viewModel,
                            onNavigateToMedicines = { selectedTab = 1 },
                            onNavigateToVitals = { selectedTab = 2 },
                            onNavigateToEmergency = { selectedTab = 4 }
                        )
                        1 -> MedicineScheduleScreen(
                            viewModel = viewModel,
                            onNavigateBack = { selectedTab = 0 }
                        )
                        2 -> HealthVitalsScreen(
                            viewModel = viewModel
                        )
                        3 -> FamilyDashboardScreen(
                            viewModel = viewModel,
                            onNavigateToMedicines = { selectedTab = 1 },
                            onNavigateToEmergency = { selectedTab = 4 },
                            onNavigateToHealth = { selectedTab = 2 },
                            onNavigateToSeniorMode = { selectedTab = 0 }
                        )
                        4 -> EmergencySosScreen(
                            viewModel = viewModel,
                            onNavigateBack = { selectedTab = 0 }
                        )
                    }
                }
                "senior" -> {
                    when (selectedTab) {
                        0 -> SeniorDashboardScreen(
                            viewModel = viewModel,
                            onNavigateToEmergency = { selectedTab = 4 },
                            onNavigateToFamilyDashboard = { selectedTab = 1 }
                        )
                        1 -> FamilyDashboardScreen(
                            viewModel = viewModel,
                            onNavigateToMedicines = { selectedTab = 2 },
                            onNavigateToEmergency = { selectedTab = 4 },
                            onNavigateToHealth = { selectedTab = 3 },
                            onNavigateToSeniorMode = { selectedTab = 0 }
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
                else -> {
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
    }
}
