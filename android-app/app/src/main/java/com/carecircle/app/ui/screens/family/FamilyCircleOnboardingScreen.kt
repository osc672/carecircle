package com.carecircle.app.ui.screens.family

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.carecircle.app.ui.theme.*
import com.carecircle.app.viewmodel.CareCircleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilyCircleOnboardingScreen(
    viewModel: CareCircleViewModel,
    onComplete: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val isTe = uiState.isTelugu

    var selectedTab by remember { mutableStateOf(0) } // 0 = Create, 1 = Join
    var familyName by remember { mutableStateOf("") }
    var inviteCode by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isTe) "కుటుంబ సర్కిల్" else "Family Circle Setup", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = CharcoalText
                )
            )
        },
        containerColor = LavenderBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isTe) "మీ కుటుంబాన్ని కలపండి" else "Connect with Your Loved Ones",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = RoyalPurple
            )
            Text(
                text = if (isTe) "కొత్త సర్కిల్ సృష్టించండి లేదా ఉన్నదానిలో చేరండి" else "Create a family circle or join an existing one using an invite code",
                fontSize = 13.sp,
                color = SlateMuted
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Tabs: Create vs Join
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = RoyalPurple,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(if (isTe) "కొత్త సర్కిల్" else "Create Circle", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(if (isTe) "చేరండి (Invite Code)" else "Join Circle", fontWeight = FontWeight.Bold) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (selectedTab == 0) {
                // Create Circle Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = if (isTe) "సర్కిల్ పేరు" else "Family Circle Name",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = familyName,
                            onValueChange = { familyName = it },
                            placeholder = { Text("e.g. The Sharma Family") },
                            leadingIcon = { Icon(Icons.Filled.Group, contentDescription = null, tint = RoyalPurple) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                val name = if (familyName.isNotBlank()) familyName else "My Family Circle"
                                viewModel.createFamilyCircle(name, onComplete)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                        ) {
                            Text(
                                text = if (isTe) "సర్కిల్ సృష్టించండి" else "Create Family Circle",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            } else {
                // Join Circle Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = if (isTe) "ఆహ్వాన కోడ్ (6 అక్షరాలు)" else "Enter 6-Digit Invite Code",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = inviteCode,
                            onValueChange = { inviteCode = it.uppercase() },
                            placeholder = { Text("e.g. SHARMA") },
                            leadingIcon = { Icon(Icons.Filled.Key, contentDescription = null, tint = RoyalPurple) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                val code = if (inviteCode.isNotBlank()) inviteCode else "SHARMA"
                                viewModel.joinFamilyCircle(code, onComplete)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                        ) {
                            Text(
                                text = if (isTe) "కుటుంబంలో చేరండి" else "Join Family Circle",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            TextButton(onClick = onComplete) {
                Text(
                    text = if (isTe) "ప్రస్తుతానికి దాటవేయి (Skip)" else "Skip for now & explore demo circle",
                    color = SlateMuted,
                    fontSize = 14.sp
                )
            }
        }
    }
}
