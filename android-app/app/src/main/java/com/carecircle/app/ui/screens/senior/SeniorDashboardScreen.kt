package com.carecircle.app.ui.screens.senior

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.carecircle.app.data.remote.dto.MedicineTodayItemDto
import com.carecircle.app.ui.theme.*
import com.carecircle.app.viewmodel.CareCircleViewModel

@Composable
fun SeniorDashboardScreen(
    viewModel: CareCircleViewModel,
    onNavigateToEmergency: () -> Unit,
    onNavigateToFamilyDashboard: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val isTe = uiState.isTelugu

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
                    Column {
                        val displayName = uiState.currentUser?.fullName ?: if (isTe) "లక్ష్మి గారు" else "Lakshmi Devi"
                        Text(
                            text = if (isTe) "నమస్కారం, $displayName" else "Hello, $displayName",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isTe) "కేర్ సర్కిల్ సీనియర్" else "CareCircle Senior Mode",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LavenderContainer
                        )
                    }

                    // Language Switcher & Mode Toggle
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = { viewModel.toggleLanguage(!isTe) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (isTe) "English" else "తెలుగు",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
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
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. EMERGENCY SOS BUTTON (Or Active SOS with Cancel/Safe)
            item {
                if (uiState.activeSosAlert != null) {
                    val alert = uiState.activeSosAlert!!
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = EmergencyRedContainer),
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(2.dp, EmergencyRed),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = "Active Alert",
                                    tint = EmergencyRed,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (isTe) "అత్యవసర హెచ్చరిక సక్రియంగా ఉంది!" else "EMERGENCY SOS IS ACTIVE!",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    color = EmergencyRed
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isTe) "మీ కుటుంబ సభ్యులు మరియు నర్సుకు సమాచారం అందించబడింది." else "Your family members and nurse have been notified.",
                                fontSize = 13.sp,
                                color = CharcoalText
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { viewModel.resolveEmergencySos(alert.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text(
                                    text = if (isTe) "నేను సురక్షితంగా ఉన్నాను (ముగించు) ✅" else "I Am Safe Now (Cancel SOS) ✅",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = EmergencyRed),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Button(
                            onClick = onNavigateToEmergency,
                            colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = "SOS",
                                    tint = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = if (isTe) "అత్యవసర సహాయం (SOS)" else "EMERGENCY SOS",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // 2. DAILY SAFETY CHECK-IN
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = if (isTe) "ఈరోజు మీ ఆరోగ్యం ఎలా ఉంది?" else "How are you feeling today?",
                            style = MaterialTheme.typography.titleLarge,
                            color = CharcoalText,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CheckinButton(
                                text = if (isTe) "బాగున్నాను 😊" else "Good 😊",
                                color = SuccessGreen,
                                isSelected = uiState.checkinStatus == "good",
                                modifier = Modifier.weight(1f)
                            ) {
                                viewModel.submitDailyCheckin("good")
                            }

                            CheckinButton(
                                text = if (isTe) "బాగాలేదు 🤒" else "Unwell 🤒",
                                color = WarningOrange,
                                isSelected = uiState.checkinStatus == "unwell",
                                modifier = Modifier.weight(1f)
                            ) {
                                viewModel.submitDailyCheckin("unwell")
                            }

                            CheckinButton(
                                text = if (isTe) "సహాయం 🚨" else "Need Help 🚨",
                                color = EmergencyRed,
                                isSelected = uiState.checkinStatus == "need_help",
                                modifier = Modifier.weight(1f)
                            ) {
                                viewModel.submitDailyCheckin("need_help")
                            }
                        }
                    }
                }
            }

            // 3. TODAY'S MEDICINES
            item {
                Text(
                    text = if (isTe) "ఈరోజు మందులు" else "Today's Medicines",
                    style = MaterialTheme.typography.titleLarge,
                    color = CharcoalText,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(uiState.todayMedicines) { med ->
                SeniorMedicineCard(
                    medicine = med,
                    isTe = isTe,
                    onTaken = { (med.logId ?: med.medicineId).let { viewModel.confirmMedicineTaken(it) } }
                )
            }

            // 3b. TODAY'S CARE TASKS & ROUTINES (Senior accessible large touch targets)
            item {
                Text(
                    text = if (isTe) "ఈరోజు పనులు & దినచర్య" else "Daily Routine Tasks",
                    style = MaterialTheme.typography.titleLarge,
                    color = CharcoalText,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (uiState.todayTasks.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = if (isTe) "ఈ రోజుకు పనులు ఏవీ లేవు." else "No daily tasks scheduled for today.",
                            fontSize = 15.sp,
                            color = SlateMuted,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(uiState.todayTasks) { task ->
                    val isDone = task.completionStatus == "completed"
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDone) Color(0xFFF0FDF4) else Color.White
                        ),
                        shape = RoundedCornerShape(18.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDone) SlateMuted else CharcoalText
                                )
                                Text(
                                    text = "🕒 ${task.scheduledTime}${if (!task.description.isNullOrBlank()) " • ${task.description}" else ""}",
                                    fontSize = 14.sp,
                                    color = SlateMuted
                                )
                            }

                            if (isDone) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .background(SuccessGreenContainer, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Done",
                                        tint = SuccessGreen
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isTe) "పూర్తయింది ✅" else "Done ✅",
                                        color = SuccessGreen,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            } else {
                                Button(
                                    onClick = { viewModel.toggleCareTask(task) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = if (isTe) "చేసాను ✅" else "Done ✅",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3c. DOCTOR VISITS (Senior View)
            if (uiState.upcomingAppointments.isNotEmpty()) {
                item {
                    Text(
                        text = if (isTe) "వైద్యుల సందర్శనలు" else "Upcoming Doctor Visits",
                        style = MaterialTheme.typography.titleLarge,
                        color = CharcoalText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                items(uiState.upcomingAppointments) { apt ->
                    val isDone = apt.status == "completed"
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDone) Color(0xFFF8FAFC) else Color.White
                        ),
                        shape = RoundedCornerShape(18.dp),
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
                                Column {
                                    Text(
                                        text = apt.doctorName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = CharcoalText
                                    )
                                    Text(
                                        text = "${apt.specialization ?: "డాక్టర్"} • ${apt.clinicHospital ?: "హాస్పిటల్"}",
                                        fontSize = 13.sp,
                                        color = SlateMuted
                                    )
                                }

                                if (isDone) {
                                    Surface(
                                        color = SuccessGreenContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = if (isTe) "ముగిసింది ✅" else "Completed ✅",
                                            color = SuccessGreen,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                } else {
                                    Button(
                                        onClick = { viewModel.completeAppointment(apt.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = if (isTe) "హాజరయ్యాను ✅" else "Attended ✅",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "🕒 ${apt.appointmentDate}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = RoyalPurple
                            )
                        }
                    }
                }
            }

            // 4. CALL FAMILY / SWITCH TO FULL DASHBOARD
            item {
                OutlinedButton(
                    onClick = onNavigateToFamilyDashboard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalPurple)
                ) {
                    Icon(imageVector = Icons.Filled.FamilyRestroom, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isTe) "కుటుంబ డాష్‌బోర్డ్ చూడండి" else "View Full Family Dashboard",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun CheckinButton(
    text: String,
    color: Color,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(60.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) color else color.copy(alpha = 0.15f)
        ),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(4.dp)
    ) {
        Text(
            text = text,
            color = if (isSelected) Color.White else color,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

@Composable
fun SeniorMedicineCard(
    medicine: MedicineTodayItemDto,
    isTe: Boolean,
    onTaken: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = medicine.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = CharcoalText
                )
                Text(
                    text = "${medicine.dosage} • ${medicine.scheduledFor ?: "Scheduled"}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = SlateMuted
                )
            }

            if (medicine.status == "taken") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(SuccessGreenContainer, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Taken",
                        tint = SuccessGreen
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isTe) "తీసుకున్నారు" else "Taken",
                        color = SuccessGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            } else {
                Button(
                    onClick = onTaken,
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = if (isTe) "వేసుకున్నాను" else "Taken",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
