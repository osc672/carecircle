package com.carecircle.app.ui.screens.emergency

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
    val context = LocalContext.current

    var isCountdownActive by remember { mutableStateOf(false) }
    var countdownSeconds by remember { mutableStateOf(5) }

    // 5-second countdown timer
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Emergency SOS", fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(LavenderBackground)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Explanation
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
                        text = "Pressing SOS immediately notifies all authorized family members and shares your current location.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted
                    )
                }
            }

            // Big Central SOS Button or Countdown Active
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(vertical = 24.dp)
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
                            text = "Sending in",
                            color = Color.White,
                            fontSize = 18.sp,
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
                            Text("CANCEL", color = EmergencyRed, fontWeight = FontWeight.Bold)
                        }
                    }
                } else if (uiState.activeSosAlert != null) {
                    // Alert Live Status
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = EmergencyRedContainer),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = EmergencyRed,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Emergency Alert Active!",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = EmergencyRed
                            )
                            Text(
                                text = "Family members have received notifications with your location.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CharcoalText,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { uiState.activeSosAlert?.let { viewModel.resolveEmergencySos(it.id) } ?: viewModel.clearAlert() },
                                colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed)
                            ) {
                                Text("Mark as Safe", color = Color.White, fontWeight = FontWeight.Bold)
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
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "HOLD FOR",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "SOS",
                                color = Color.White,
                                fontSize = 42.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }

            // Direct Call Fallback
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Direct Emergency Call",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CharcoalText
                )

                // Call Grandson (Rahul Sharma)
                EmergencyCallCard(
                    name = "Rahul Sharma (Grandson)",
                    phone = "+919800000003",
                    icon = Icons.Filled.Phone
                ) {
                    val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919800000003"))
                    context.startActivity(callIntent)
                }

                // Call 108 Ambulance
                EmergencyCallCard(
                    name = "Ambulance / Emergency Services (108)",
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isEmergency) EmergencyRed else RoyalPurple
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = CharcoalText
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
                Text("Call", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
