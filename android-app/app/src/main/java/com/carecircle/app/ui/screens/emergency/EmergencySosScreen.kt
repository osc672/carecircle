package com.carecircle.app.ui.screens.emergency

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carecircle.app.ui.theme.*
import com.carecircle.app.viewmodel.CareCircleViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencySosScreen(
    viewModel: CareCircleViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val isTe = uiState.isTelugu
    val role = uiState.currentUser?.role ?: "family_member"
    val isSenior = role == "senior" || uiState.isSeniorMode

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isSenior) {
                            if (isTe) "అత్యవసర సహాయం (SOS)" else "Emergency SOS"
                        } else {
                            if (isTe) "అత్యవసర రెస్పాన్స్ సెంటర్" else "Emergency Response Center"
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = CharcoalText
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(LavenderBackground)
        ) {
            if (isSenior) {
                SeniorEmergencyView(viewModel = viewModel, isTe = isTe)
            } else {
                ResponderEmergencyView(viewModel = viewModel, isTe = isTe, userRole = role)
            }
        }
    }
}

/**
 * 1. Senior Citizen SOS Screen
 * Large, accessible 1-touch trigger with 5-second cancelable safety window.
 */
@Composable
fun SeniorEmergencyView(
    viewModel: CareCircleViewModel,
    isTe: Boolean
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var isCountdownActive by remember { mutableStateOf(false) }
    var countdownSeconds by remember { mutableStateOf(5) }

    LaunchedEffect(isCountdownActive) {
        if (isCountdownActive) {
            countdownSeconds = 5
            while (countdownSeconds > 0) {
                delay(1000)
                countdownSeconds--
            }
            if (isCountdownActive) {
                viewModel.triggerEmergencySos(
                    lat = 17.4156,
                    lng = 78.4357,
                    address = "Road No 12, Banjara Hills, Hyderabad"
                )
                isCountdownActive = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Guidance Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = RoyalPurple,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (isTe) {
                        "ఈ బటన్ నొక్కితే తక్షణమే మీ కుటుంబ సభ్యులు, నర్సుకు సైరన్ మరియు మీ లొకేషన్ పంపబడుతుంది."
                    } else {
                        "Pressing SOS immediately alerts your family members and caregiver with your live GPS location."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted
                )
            }
        }

        // Center SOS Trigger or Countdown or Active State
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(vertical = 16.dp)
        ) {
            if (isCountdownActive) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .size(240.dp)
                        .clip(CircleShape)
                        .background(EmergencyRed)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (isTe) "సందేశం పంపుతోంది..." else "Sending in",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "$countdownSeconds",
                        color = Color.White,
                        fontSize = 64.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Button(
                        onClick = { isCountdownActive = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (isTe) "రద్దు చేయి (CANCEL)" else "CANCEL",
                            color = EmergencyRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else if (uiState.activeSosAlert != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = EmergencyRedContainer),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = EmergencyRed,
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isTe) "అత్యవసర అలర్ట్ యాక్టివ్‌గా ఉంది!" else "Emergency Alert Active!",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = EmergencyRed
                        )
                        Text(
                            text = if (isTe) {
                                "కుటుంబ సభ్యులకు మీ లొకేషన్ చేరుకుంది. సహాయం త్వరలోనే వస్తుంది."
                            } else {
                                "Family members and caregivers have received your alert and GPS coordinates."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = CharcoalText,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = {
                                uiState.activeSosAlert?.let { viewModel.resolveEmergencySos(it.id) }
                                    ?: viewModel.clearAlert()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isTe) "నేను క్షేమంగా ఉన్నాను (I AM SAFE)" else "I am Safe Now",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                Button(
                    onClick = { isCountdownActive = true },
                    modifier = Modifier
                        .size(220.dp)
                        .clip(CircleShape),
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = "SOS",
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isTe) "నొక్కి పట్టుకోండి" else "HOLD FOR",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "SOS",
                            color = Color.White,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }

        // Direct Fallback Call Cards for Senior
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isTe) "ప్రత్యక్ష అత్యవసర కాల్స్" else "Direct Emergency Contacts",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = CharcoalText
            )

            EmergencyCallCard(
                name = if (isTe) "రాహుల్ శర్మ (మనవడు)" else "Rahul Sharma (Grandson)",
                phone = "+919800000003",
                icon = Icons.Filled.Phone
            ) {
                val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919800000003"))
                context.startActivity(callIntent)
            }

            EmergencyCallCard(
                name = if (isTe) "అనిత రెడ్డి (నర్సు)" else "Anitha Reddy (Duty Nurse)",
                phone = "+919800000004",
                icon = Icons.Filled.LocalHospital
            ) {
                val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919800000004"))
                context.startActivity(callIntent)
            }

            EmergencyCallCard(
                name = if (isTe) "అంబులెన్స్ సర్వీస్ (108)" else "Ambulance / Emergency Services (108)",
                phone = "108",
                icon = Icons.Filled.LocalHospital,
                isEmergency = true
            ) {
                val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:108"))
                context.startActivity(callIntent)
            }
        }
    }
}

/**
 * 2. Responder Emergency Command Center
 * For Grandson, Family, Caregiver Nurse, Primary Doctor, and Administrator.
 */
@Composable
fun ResponderEmergencyView(
    viewModel: CareCircleViewModel,
    isTe: Boolean,
    userRole: String
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val alert = uiState.activeSosAlert

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // A. Primary Emergency Status Banner
        if (alert != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = EmergencyRedContainer),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(EmergencyRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = "Active Alert",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (isTe) "🚨 అత్యవసర అలర్ట్ యాక్టివ్‌గా ఉంది!" else "🚨 ACTIVE SOS EMERGENCY ALERT",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = EmergencyRed
                            )
                            Text(
                                text = "${alert.elderlyName ?: "Lakshmi Devi"} • ${alert.triggerTime ?: "Just now"}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CharcoalText
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = EmergencyRed,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (isTe) "రోగి తాజా లొకేషన్" else "Live Patient GPS Location",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SlateMuted
                                )
                                Text(
                                    text = alert.locationAddress ?: "Road No 12, Banjara Hills, Hyderabad",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = CharcoalText
                                )
                            }
                        }
                    }

                    // Emergency Response Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val lat = alert.latitude ?: 17.4156
                                val lng = alert.longitude ?: 78.4357
                                val mapUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(Patient+Location)")
                                val mapIntent = Intent(Intent.ACTION_VIEW, mapUri)
                                context.startActivity(mapIntent)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.Map, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open Map", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919800000002"))
                                context.startActivity(callIntent)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.Phone, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Call Senior", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Mark as Safe / Acknowledge Button
                    OutlinedButton(
                        onClick = {
                            viewModel.resolveEmergencySos(alert.id)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SuccessGreen),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isTe) "సహాయం పూర్తయింది • సేఫ్‌గా గుర్తించు" else "Acknowledge & Mark Safe",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            // Green Safe Status Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(SuccessGreen.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Safe",
                            tint = SuccessGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isTe) "అంతా క్షేమంగా ఉంది (All Clear)" else "All Clear — No Active SOS",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = CharcoalText
                        )
                        Text(
                            text = if (isTe) "లక్ష్మి శర్మ గారి అత్యవసర వ్యవస్థ సాధారణంగా పనిచేస్తోంది." else "Lakshmi Devi Sharma's health monitoring circle is peaceful and active.",
                            fontSize = 12.sp,
                            color = SlateMuted
                        )
                    }
                }
            }

            // Drill / Test SOS option
            OutlinedButton(
                onClick = {
                    viewModel.triggerEmergencySos(
                        lat = 17.4156,
                        lng = 78.4357,
                        address = "Road No 12, Banjara Hills, Hyderabad"
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = RoyalPurple)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isTe) "అత్యవసర మోక్ డ్రిల్ పరీక్షించండి" else "Trigger Test Emergency Drill",
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }

        // B. Monitored Senior Profile & Medical Snapshot
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isTe) "రోగి వైద్య వివరాలు" else "Monitored Senior Medical Snapshot",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = CharcoalText
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Patient Name", fontSize = 11.sp, color = SlateMuted)
                        Text("Lakshmi Devi Sharma", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CharcoalText)
                    }
                    Column {
                        Text("Age / Bed", fontSize = 11.sp, color = SlateMuted)
                        Text("76 yrs • Home Care", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CharcoalText)
                    }
                    Column {
                        Text("Blood Group", fontSize = 11.sp, color = SlateMuted)
                        Text("B+ Positive", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EmergencyRed)
                    }
                }

                Divider(color = LavenderContainer, thickness = 1.dp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Conditions", fontSize = 11.sp, color = SlateMuted)
                        Text("Diabetes, Hypertension", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = CharcoalText)
                    }
                    Column {
                        Text("Known Allergies", fontSize = 11.sp, color = SlateMuted)
                        Text("Penicillin (Severe)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmergencyRed)
                    }
                }
            }
        }

        // C. Emergency Speed Dial Grid
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isTe) "రెస్పాన్స్ స్పీడ్ డయల్" else "Emergency Response Speed Dial",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = CharcoalText
            )

            // 1. Call Senior Directly
            EmergencyCallCard(
                name = "Lakshmi Devi Sharma (Senior Citizen)",
                phone = "+919800000002",
                icon = Icons.Filled.Person
            ) {
                val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919800000002"))
                context.startActivity(callIntent)
            }

            // 2. Call Duty Nurse
            EmergencyCallCard(
                name = "Anitha Reddy (Duty Caregiver / Nurse)",
                phone = "+919800000004",
                icon = Icons.Filled.LocalHospital
            ) {
                val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919800000004"))
                context.startActivity(callIntent)
            }

            // 3. Call Primary Doctor
            EmergencyCallCard(
                name = "Dr. Arvind Rao (Cardiologist)",
                phone = "+919800000005",
                icon = Icons.Filled.MedicalServices
            ) {
                val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919800000005"))
                context.startActivity(callIntent)
            }

            // 4. Ambulance 108
            EmergencyCallCard(
                name = "Ambulance / Emergency Services (108)",
                phone = "108",
                icon = Icons.Filled.LocalHospital,
                isEmergency = true
            ) {
                val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:108"))
                context.startActivity(callIntent)
            }

            // 5. Police Emergency 112
            EmergencyCallCard(
                name = "National Emergency Support (112)",
                phone = "112",
                icon = Icons.Filled.Shield,
                isEmergency = true
            ) {
                val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"))
                context.startActivity(callIntent)
            }
        }
    }
}

@Composable
fun EmergencyCallCard(
    name: String,
    phone: String,
    icon: ImageVector,
    isEmergency: Boolean = false,
    onCall: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isEmergency) EmergencyRedContainer else Color.White
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isEmergency) EmergencyRed else RoyalPurple,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = CharcoalText,
                        maxLines = 1
                    )
                    Text(
                        text = phone,
                        fontSize = 12.sp,
                        color = SlateMuted
                    )
                }
            }

            Button(
                onClick = onCall,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isEmergency) EmergencyRed else RoyalPurple
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text("Call", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}
