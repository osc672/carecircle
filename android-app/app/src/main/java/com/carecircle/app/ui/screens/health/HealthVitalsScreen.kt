package com.carecircle.app.ui.screens.health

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
fun HealthVitalsScreen(
    viewModel: CareCircleViewModel,
    onNavigateBack: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    val isTe = uiState.isTelugu

    var showLogDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isTe) "ఆరోగ్య పారామితులు" else "Health Vitals", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (onNavigateBack != null) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = CharcoalText
                ),
                actions = {
                    IconButton(onClick = { showLogDialog = true }) {
                        Icon(imageVector = Icons.Filled.Add, contentDescription = "Log Vitals", tint = RoyalPurple)
                    }
                }
            )
        },
        containerColor = LavenderBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Patient Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalPurple)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = if (isTe) "లక్ష్మి దేవి శర్మ గారి వివరాలు" else "Lakshmi Devi Sharma",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isTe) "రక్త గ్రూపు: B+ | వయస్సు: 72" else "Blood Group: B+ | Age: 72 yrs",
                        color = LavenderContainer,
                        fontSize = 13.sp
                    )
                }
            }

            // Metric Cards Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VitalMetricCard(
                    title = "Blood Pressure",
                    value = "128/82",
                    unit = "mmHg",
                    status = "Normal",
                    statusColor = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
                VitalMetricCard(
                    title = "Blood Sugar",
                    value = "110",
                    unit = "mg/dL",
                    status = "Fasting OK",
                    statusColor = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VitalMetricCard(
                    title = "Heart Rate",
                    value = "74",
                    unit = "bpm",
                    status = "Steady",
                    statusColor = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
                VitalMetricCard(
                    title = "Oxygen (SpO2)",
                    value = "98%",
                    unit = "",
                    status = "Optimal",
                    statusColor = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
            }

            // Health Connect Sync Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Health Connect & Smartwatch",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = CharcoalText
                        )
                        Text(
                            text = "Automatic step & pulse sync enabled",
                            fontSize = 12.sp,
                            color = SlateMuted
                        )
                    }
                    Button(
                        onClick = { viewModel.refreshDashboard() },
                        colors = ButtonDefaults.buttonColors(containerColor = LavenderContainer, contentColor = RoyalPurple),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Sync", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }

    if (showLogDialog) {
        AlertDialog(
            onDismissRequest = { showLogDialog = false },
            title = { Text("Log Health Reading") },
            text = { Text("Enter new reading for Grandma Lakshmi. It will update the family dashboard in real-time.") },
            confirmButton = {
                TextButton(onClick = { showLogDialog = false }) {
                    Text("Save Reading", color = RoyalPurple, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun VitalMetricCard(
    title: String,
    value: String,
    unit: String,
    status: String,
    statusColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, fontSize = 13.sp, color = SlateMuted, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(text = value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = CharcoalText)
                if (unit.isNotBlank()) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = unit, fontSize = 12.sp, color = SlateMuted, modifier = Modifier.padding(bottom = 2.dp))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                color = statusColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = status,
                    color = statusColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}
