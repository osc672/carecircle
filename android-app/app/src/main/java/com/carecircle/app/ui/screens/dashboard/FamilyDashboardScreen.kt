package com.carecircle.app.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carecircle.app.ui.theme.*
import com.carecircle.app.viewmodel.CareCircleViewModel

@Composable
fun FamilyDashboardScreen(
    viewModel: CareCircleViewModel,
    onNavigateToMedicines: () -> Unit,
    onNavigateToEmergency: () -> Unit,
    onNavigateToHealth: () -> Unit,
    onNavigateToSeniorMode: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAddTaskDialog by remember { mutableStateOf(false) }
    var showAddAppointmentDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalPurple)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val user = uiState.currentUser
                        val role = user?.role ?: "family_member"
                        val avatarEmoji = when (role) {
                            "senior" -> "👵"
                            "caregiver" -> "🩺"
                            else -> "👨‍👩‍👦"
                        }
                        val titleText = when (role) {
                            "senior" -> "లక్ష్మి శర్మ కుటుంబం"
                            "caregiver" -> "Caregiver Duty Station"
                            else -> uiState.currentFamily?.name ?: "Sharma Parivar"
                        }
                        val userSubtitle = when (role) {
                            "senior" -> "Lakshmi Devi Sharma (Senior Citizen)"
                            "caregiver" -> "Anitha Reddy (Staff Nurse - Shift Active)"
                            else -> "${user?.fullName ?: "Rahul Sharma"} (Family Member)"
                        }
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(LavenderContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = avatarEmoji,
                                fontSize = 20.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = titleText,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = userSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = LavenderContainer
                            )
                        }
                    }

                    // Switch to Senior Mode
                    IconButton(onClick = onNavigateToSeniorMode) {
                        Icon(
                            imageVector = Icons.Filled.AccessibilityNew,
                            contentDescription = "Senior Mode",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(LavenderBackground)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 🚨 ACTIVE EMERGENCY SOS BANNER (High Visibility)
            uiState.activeSosAlert?.let { alert ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = EmergencyRedContainer),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(2.dp, EmergencyRed),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Warning,
                                        contentDescription = "Alert",
                                        tint = EmergencyRed,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "🚨 EMERGENCY SOS ACTIVE!",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp,
                                        color = EmergencyRed
                                    )
                                }
                                Surface(
                                    color = EmergencyRed,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "URGENT",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${alert.elderlyName ?: "Grandmother"} triggered an Emergency SOS alert!",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = CharcoalText
                            )
                            Text(
                                text = "Location: ${alert.locationAddress ?: "Road No 12, Banjara Hills, Hyderabad"}",
                                fontSize = 12.sp,
                                color = SlateMuted
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onNavigateToEmergency,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Open SOS Details", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.resolveEmergencySos(alert.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF16A34A)),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF16A34A)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Mark as Safe ✅", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // 🚨 ACTIVE EMERGENCY SOS BANNER (High Visibility)
            uiState.activeSosAlert?.let { alert ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = EmergencyRedContainer),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(2.dp, EmergencyRed),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Warning,
                                        contentDescription = "Alert",
                                        tint = EmergencyRed,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "🚨 EMERGENCY SOS ACTIVE!",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp,
                                        color = EmergencyRed
                                    )
                                }
                                Surface(
                                    color = EmergencyRed,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "URGENT",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${alert.elderlyName ?: "Grandmother"} triggered an Emergency SOS alert!",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = CharcoalText
                            )
                            Text(
                                text = "Location: ${alert.locationAddress ?: "Road No 12, Banjara Hills, Hyderabad"}",
                                fontSize = 12.sp,
                                color = SlateMuted
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onNavigateToEmergency,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Open SOS Details", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.resolveEmergencySos(alert.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF16A34A)),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF16A34A)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Mark as Safe ✅", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Elderly Profile Selector Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val currentRole = uiState.currentUser?.role ?: "family_member"
                        val cardTitle = when (currentRole) {
                            "caregiver" -> "Assigned Patient: Lakshmi Sharma"
                            "senior" -> if (uiState.isTelugu) "లక్ష్మి దేవి శర్మ (నా ప్రొఫైల్)" else "Lakshmi Devi Sharma (My Profile)"
                            else -> "Lakshmi Devi Sharma"
                        }
                        val cardSubtitle = when (currentRole) {
                            "caregiver" -> "Primary Care • Bed 1 • Blood Group B+"
                            "senior" -> if (uiState.isTelugu) "రక్తపోటు స్థిరంగా ఉంది • రక్త గ్రూప్ B+" else "Vitals Stable • Blood Group B+"
                            else -> "Grandmother • Blood Group B+"
                        }
                        val badgeText = when (currentRole) {
                            "caregiver" -> "Active Patient 🩺"
                            "senior" -> if (uiState.isTelugu) "సురక్షితం 😊" else "Safe & Well 😊"
                            else -> "Checked-in 😊"
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(LavenderContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "👵",
                                    fontSize = 24.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = cardTitle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = CharcoalText
                                )
                                Text(
                                    text = cardSubtitle,
                                    fontSize = 12.sp,
                                    color = SlateMuted
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SuccessGreenContainer
                        ) {
                            Text(
                                text = badgeText,
                                color = SuccessGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Quick Action Grid (Medicines, Emergency, Health, Marketplace)
            item {
                Text(
                    text = "Care Modules",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CharcoalText
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickModuleCard(
                        title = "Medicines",
                        subtitle = "3 Doses Today",
                        icon = Icons.Filled.Medication,
                        color = RoyalPurple,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToMedicines
                    )
                    QuickModuleCard(
                        title = "Health Vitals",
                        subtitle = "BP: 128/82",
                        icon = Icons.Filled.Favorite,
                        color = Color(0xFF2563EB),
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToHealth
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickModuleCard(
                        title = "Emergency SOS",
                        subtitle = "1-Tap Help",
                        icon = Icons.Filled.Warning,
                        color = EmergencyRed,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToEmergency
                    )
                    QuickModuleCard(
                        title = "Marketplace",
                        subtitle = "Nurses & Labs",
                        icon = Icons.Filled.LocalHospital,
                        color = Color(0xFF059669),
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToMedicines
                    )
                }
            }

            // Today's Scheduled Medicines List
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Today's Medicine Schedule",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = CharcoalText
                    )
                    Text(
                        text = "View All",
                        color = RoyalPurple,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onNavigateToMedicines() }
                    )
                }
            }

            items(uiState.todayMedicines) { med ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = med.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = CharcoalText
                            )
                            Text(
                                text = "${med.dosage} • ${med.scheduledFor ?: "Scheduled"}",
                                fontSize = 13.sp,
                                color = SlateMuted
                            )
                        }

                        if (med.status == "taken") {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SuccessGreenContainer
                            ) {
                                Text(
                                    text = "Taken ✅",
                                    color = SuccessGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        } else {
                            Button(
                                onClick = { viewModel.confirmMedicineTaken(med.logId ?: med.medicineId) },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text("Mark Taken", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }

            // 📋 DAILY CARE ROUTINE & TASKS
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Daily Care Routines & Tasks",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalText
                        )
                        Text(
                            text = "Visible to Senior, Grandson & Caregiver",
                            fontSize = 12.sp,
                            color = SlateMuted
                        )
                    }
                    Button(
                        onClick = { showAddTaskDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("+ Add Task", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (uiState.todayTasks.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "No care tasks added yet. Tap '+ Add Task' to set a walk, hydration goal, or blood pressure check.",
                            fontSize = 13.sp,
                            color = SlateMuted,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(uiState.todayTasks) { task ->
                    val isCompleted = task.completionStatus == "completed"
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCompleted) Color(0xFFF0FDF4) else Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Checkbox(
                                    checked = isCompleted,
                                    onCheckedChange = { viewModel.toggleCareTask(task) },
                                    colors = CheckboxDefaults.colors(checkedColor = SuccessGreen)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = task.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = if (isCompleted) SlateMuted else CharcoalText,
                                        style = if (isCompleted) androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough) else androidx.compose.ui.text.TextStyle()
                                    )
                                    val desc = if (!task.description.isNullOrBlank()) "${task.description} • " else ""
                                    Text(
                                        text = "$desc${task.scheduledTime}",
                                        fontSize = 12.sp,
                                        color = SlateMuted
                                    )
                                }
                            }

                            if (task.isCritical) {
                                Surface(
                                    color = EmergencyRedContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "Priority",
                                        color = EmergencyRed,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 📅 UPCOMING DOCTOR APPOINTMENTS
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Doctor Appointments",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalText
                        )
                        Text(
                            text = "Consultations & Clinical Follow-ups",
                            fontSize = 12.sp,
                            color = SlateMuted
                        )
                    }
                    Button(
                        onClick = { showAddAppointmentDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("+ Schedule", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (uiState.upcomingAppointments.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "No upcoming appointments scheduled. Tap '+ Schedule' to add a clinic or specialist visit.",
                            fontSize = 13.sp,
                            color = SlateMuted,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(uiState.upcomingAppointments) { apt ->
                    val isDone = apt.status == "completed"
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDone) Color(0xFFF8FAFC) else Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        border = if (!isDone) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBFDBFE)) else null,
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFEFF6FF)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LocalHospital,
                                            contentDescription = null,
                                            tint = Color(0xFF2563EB),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = apt.doctorName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = CharcoalText
                                        )
                                        Text(
                                            text = "${apt.specialization ?: "Doctor"} • ${apt.clinicHospital ?: "Hospital"}",
                                            fontSize = 12.sp,
                                            color = SlateMuted
                                        )
                                    }
                                }

                                if (isDone) {
                                    Surface(
                                        color = SuccessGreenContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "Completed ✅",
                                            color = SuccessGreen,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                } else {
                                    Surface(
                                        color = Color(0xFFEFF6FF),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "Scheduled 📅",
                                            color = Color(0xFF2563EB),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "🕒 ${apt.appointmentDate}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CharcoalText
                                    )
                                    if (!apt.reason.isNullOrBlank()) {
                                        Text(
                                            text = "Reason: ${apt.reason}",
                                            fontSize = 12.sp,
                                            color = SlateMuted
                                        )
                                    }
                                }

                                if (!isDone) {
                                    Button(
                                        onClick = { viewModel.completeAppointment(apt.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("Mark Done ✅", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddTaskDialog) {
        var taskTitle by remember { mutableStateOf("") }
        var taskTime by remember { mutableStateOf("09:00 AM") }
        var taskDesc by remember { mutableStateOf("") }
        var isCritical by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            title = { Text("Add Daily Care Task", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = taskTitle,
                        onValueChange = { taskTitle = it },
                        label = { Text("Task (e.g. Morning Walk, BP Check)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = taskTime,
                        onValueChange = { taskTime = it },
                        label = { Text("Scheduled Time (e.g. 08:30 AM)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = taskDesc,
                        onValueChange = { taskDesc = it },
                        label = { Text("Notes / Instructions (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isCritical, onCheckedChange = { isCritical = it })
                        Text("High Priority / Critical Routine", fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (taskTitle.isNotBlank()) {
                            viewModel.createCareTask(taskTitle, taskTime, taskDesc, isCritical)
                            showAddTaskDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) {
                    Text("Add Task")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTaskDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showAddAppointmentDialog) {
        var docName by remember { mutableStateOf("") }
        var spec by remember { mutableStateOf("General Physician") }
        var clinic by remember { mutableStateOf("Apollo Hospitals") }
        var aptDate by remember { mutableStateOf("Tomorrow, 11:00 AM") }
        var reason by remember { mutableStateOf("Routine Health Check-up") }

        AlertDialog(
            onDismissRequest = { showAddAppointmentDialog = false },
            title = { Text("Schedule Doctor Appointment", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = docName,
                        onValueChange = { docName = it },
                        label = { Text("Doctor Name (e.g. Dr. Ramesh Naidu)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = spec,
                        onValueChange = { spec = it },
                        label = { Text("Specialization (e.g. Cardiologist)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = clinic,
                        onValueChange = { clinic = it },
                        label = { Text("Hospital / Clinic") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = aptDate,
                        onValueChange = { aptDate = it },
                        label = { Text("Date & Time (e.g. Tomorrow 10:30 AM)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Reason for visit") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (docName.isNotBlank()) {
                            viewModel.scheduleAppointment(docName, spec, clinic, aptDate, reason)
                            showAddAppointmentDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                ) {
                    Text("Schedule")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddAppointmentDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun QuickModuleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = CharcoalText
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = SlateMuted
            )
        }
    }
}
