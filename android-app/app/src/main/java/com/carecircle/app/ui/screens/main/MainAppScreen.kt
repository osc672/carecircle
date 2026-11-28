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
    val role = uiState.currentUser?.role ?: "family_member"

    var selectedTab by remember { mutableStateOf(if (role == "senior") 1 else 0) }

    LaunchedEffect(uiState.currentUser?.id, uiState.currentUser?.role) {
        if (uiState.currentUser?.role == "senior") {
            selectedTab = 1
        } else {
            selectedTab = 0
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        val headerTitle = when (role) {
                            "senior" -> if (isTe) "లక్ష్మి శర్మ (సీనియర్)" else "Senior Citizen View"
                            "caregiver" -> if (isTe) "నర్సింగ్ డ్యూటీ స్టేషన్" else "Caregiver Station"
                            else -> uiState.currentFamily?.name ?: "CareCircle Family"
                        }
                        val roleSubtitle = when (role) {
                            "senior" -> if (isTe) "సీనియర్ మోడ్ యాక్టివ్ • పెద్ద అక్షరాలు" else "Senior Mode Active • Large Text"
                            "caregiver" -> "Anitha Reddy • Staff Nurse (Shift Active)"
                            else -> "${uiState.currentUser?.fullName ?: "Rahul"} • Family Member"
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
                // 1. Home / Care Station
                val homeLabel = when (role) {
                    "caregiver" -> if (isTe) "డ్యూటీ" else "Station"
                    "senior" -> if (isTe) "కుటుంబం" else "Family"
                    else -> if (isTe) "హోమ్" else "Home"
                }
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = {
                        Icon(
                            imageVector = if (role == "caregiver") Icons.Filled.LocalHospital else Icons.Filled.Home,
                            contentDescription = "Home"
                        )
                    },
                    label = { Text(homeLabel, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoyalPurple,
                        selectedTextColor = RoyalPurple,
                        indicatorColor = LavenderContainer
                    )
                )

                // 2. Senior Mode (Accessible View)
                val seniorLabel = if (role == "senior") (if (isTe) "నా స్క్రీన్" else "My View") else (if (isTe) "సీనియర్" else "Senior")
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Filled.Person, contentDescription = "Senior") },
                    label = { Text(seniorLabel, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoyalPurple,
                        selectedTextColor = RoyalPurple,
                        indicatorColor = LavenderContainer
                    )
                )

                // 3. Medicines
                val medsLabel = if (role == "caregiver") (if (isTe) "ఇవ్వాల్సిన మందులు" else "Administer") else (if (isTe) "మందులు" else "Meds")
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Filled.Medication, contentDescription = "Medicines") },
                    label = { Text(medsLabel, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoyalPurple,
                        selectedTextColor = RoyalPurple,
                        indicatorColor = LavenderContainer
                    )
                )

                // 4. Health Vitals
                val vitalsLabel = if (role == "caregiver") (if (isTe) "వైటల్స్ చెక్" else "Vitals Log") else (if (isTe) "ఆరోగ్యం" else "Vitals")
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Filled.Favorite, contentDescription = "Vitals") },
                    label = { Text(vitalsLabel, fontSize = 11.sp) },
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
