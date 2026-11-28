package com.carecircle.app.ui.screens.admin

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carecircle.app.data.remote.dto.UserDto
import com.carecircle.app.ui.theme.*
import com.carecircle.app.viewmodel.CareCircleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: CareCircleViewModel,
    onNavigateToFamilyDashboard: () -> Unit = {},
    onNavigateToEmergency: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    var selectedRoleFilter by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var showAddUserDialog by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<UserDto?>(null) }
    var userToDelete by remember { mutableStateOf<UserDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.fetchAdminUsers()
    }

    val filteredUsers = uiState.adminUsers.filter { user ->
        val matchesRole = selectedRoleFilter.isBlank() || user.role.equals(selectedRoleFilter, ignoreCase = true)
        val matchesSearch = searchQuery.isBlank() ||
                user.fullName.contains(searchQuery, ignoreCase = true) ||
                (user.email?.contains(searchQuery, ignoreCase = true) == true) ||
                (user.phoneNumber?.contains(searchQuery) == true)
        matchesRole && matchesSearch
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E1B4B)) // Deep Midnight Indigo for Admin
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🛡️", fontSize = 22.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Admin Control Hub",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Platform Oversight & Member Directory",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF312E81)
                    ) {
                        Text(
                            text = "SYSTEM ADMIN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFA5B4FC),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddUserDialog = true },
                containerColor = RoyalPurple,
                contentColor = Color.White
            ) {
                Icon(imageVector = Icons.Filled.PersonAdd, contentDescription = "Add User")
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
            // 1. Platform Metrics Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricMiniCard(
                        title = "Total Users",
                        value = "${uiState.adminUsers.size}",
                        color = RoyalPurple,
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniCard(
                        title = "Circles",
                        value = "1 Active",
                        color = Color(0xFF2563EB),
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniCard(
                        title = "Active SOS",
                        value = if (uiState.activeSosAlert != null) "1 ACTIVE 🚨" else "0 Clear",
                        color = if (uiState.activeSosAlert != null) EmergencyRed else SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 2. Active Emergency Alert (if any)
            uiState.activeSosAlert?.let { alert ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = EmergencyRedContainer),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(2.dp, EmergencyRed)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "🚨 ACTIVE EMERGENCY: ${alert.elderlyName ?: "Lakshmi Sharma"}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = EmergencyRed
                                )
                                Text(
                                    text = "Location: ${alert.locationAddress ?: "Banjara Hills, Hyderabad"}",
                                    fontSize = 12.sp,
                                    color = SlateMuted
                                )
                            }
                            Button(
                                onClick = onNavigateToEmergency,
                                colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Respond", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 3. User Management Header & Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Platform Members Directory",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalText
                        )
                        Text(
                            text = "${filteredUsers.size} members found • Add, Edit, Delete",
                            fontSize = 12.sp,
                            color = SlateMuted
                        )
                    }

                    Button(
                        onClick = { showAddUserDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Member", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by name, phone or email...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = RoyalPurple) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Role Filter Chips
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedRoleFilter == "",
                        onClick = { selectedRoleFilter = "" },
                        label = { Text("All (${uiState.adminUsers.size})", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = selectedRoleFilter == "senior",
                        onClick = { selectedRoleFilter = "senior" },
                        label = { Text("👵 Seniors", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = selectedRoleFilter == "family_member",
                        onClick = { selectedRoleFilter = "family_member" },
                        label = { Text("👨‍👩‍👧 Family", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = selectedRoleFilter == "caregiver",
                        onClick = { selectedRoleFilter = "caregiver" },
                        label = { Text("🩺 Nurses", fontSize = 11.sp) }
                    )
                }
            }

            // Member Cards
            items(filteredUsers) { user ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val avatarEmoji = when (user.role) {
                                    "admin" -> "🛡️"
                                    "senior" -> "👵"
                                    "caregiver" -> "🩺"
                                    else -> "👨‍👩‍👦"
                                }
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(LavenderContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = avatarEmoji, fontSize = 18.sp)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = user.fullName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = CharcoalText
                                    )
                                    Text(
                                        text = "${user.phoneNumber ?: "No phone"} • ${user.email ?: "No email"}",
                                        fontSize = 12.sp,
                                        color = SlateMuted
                                    )
                                }
                            }

                            RoleBadgeSmall(role = user.role)
                        }

                        Divider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFF1F5F9))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (user.seniorModeEnabled) "Senior Mode Active" else "Standard UI",
                                    fontSize = 11.sp,
                                    color = SlateMuted
                                )
                                if (user.bloodGroup != null) {
                                    Text(
                                        text = " • Blood: ${user.bloodGroup}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = RoyalPurple
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { editingUser = user },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit", modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("Edit", fontSize = 11.sp)
                                }

                                if (user.id != "u-admin-001") {
                                    Button(
                                        onClick = { userToDelete = user },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmergencyRedContainer, contentColor = EmergencyRed),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete", modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("Delete", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- ADD MEMBER DIALOG ---
    if (showAddUserDialog) {
        var newName by remember { mutableStateOf("") }
        var newPhone by remember { mutableStateOf("") }
        var newEmail by remember { mutableStateOf("") }
        var newRole by remember { mutableStateOf("family_member") }
        var newPass by remember { mutableStateOf("Password@123") }

        AlertDialog(
            onDismissRequest = { showAddUserDialog = false },
            title = { Text("Add Platform Member", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPhone,
                        onValueChange = { newPhone = it },
                        label = { Text("Phone Number (e.g. 9800000010)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newEmail,
                        onValueChange = { newEmail = it },
                        label = { Text("Email Address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Select Role:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlateMuted)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = newRole == "senior",
                            onClick = { newRole = "senior" },
                            label = { Text("👵 Senior", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = newRole == "family_member",
                            onClick = { newRole = "family_member" },
                            label = { Text("👨‍👩‍👧 Family", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = newRole == "caregiver",
                            onClick = { newRole = "caregiver" },
                            label = { Text("🩺 Nurse", fontSize = 11.sp) }
                        )
                    }
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it },
                        label = { Text("Initial Password") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank() && (newPhone.isNotBlank() || newEmail.isNotBlank())) {
                            viewModel.adminCreateUser(newName, newPhone, newEmail, newRole, newPass)
                            showAddUserDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) {
                    Text("Create Member")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddUserDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // --- EDIT MEMBER DIALOG ---
    editingUser?.let { user ->
        var editName by remember { mutableStateOf(user.fullName) }
        var editPhone by remember { mutableStateOf(user.phoneNumber ?: "") }
        var editEmail by remember { mutableStateOf(user.email ?: "") }
        var editRole by remember { mutableStateOf(user.role) }

        AlertDialog(
            onDismissRequest = { editingUser = null },
            title = { Text("Edit Member Details", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editPhone,
                        onValueChange = { editPhone = it },
                        label = { Text("Phone Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editEmail,
                        onValueChange = { editEmail = it },
                        label = { Text("Email Address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Role:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlateMuted)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = editRole == "senior",
                            onClick = { editRole = "senior" },
                            label = { Text("👵 Senior", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = editRole == "family_member",
                            onClick = { editRole = "family_member" },
                            label = { Text("👨‍👩‍👧 Family", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = editRole == "caregiver",
                            onClick = { editRole = "caregiver" },
                            label = { Text("🩺 Nurse", fontSize = 11.sp) }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.adminUpdateUser(user.id, editName, editPhone, editEmail, editRole)
                        editingUser = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingUser = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // --- DELETE CONFIRMATION DIALOG ---
    userToDelete?.let { user ->
        AlertDialog(
            onDismissRequest = { userToDelete = null },
            title = { Text("Delete Member?", fontWeight = FontWeight.Bold, color = EmergencyRed) },
            text = {
                Text("Are you sure you want to permanently remove \"${user.fullName}\" (${user.role}) from CareCircle? This will remove all their session access and associated circle memberships.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.adminDeleteUser(user.id)
                        userToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed)
                ) {
                    Text("Delete Permanently", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { userToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun MetricMiniCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(text = title, fontSize = 11.sp, color = SlateMuted)
            Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun RoleBadgeSmall(role: String) {
    val (label, bg, fg) = when (role.lowercase()) {
        "admin" -> Triple("Admin", Color(0xFFEDE9FE), RoyalPurple)
        "senior" -> Triple("Senior", Color(0xFFFEF3C7), Color(0xFFD97706))
        "caregiver" -> Triple("Nurse", Color(0xFFCCFBF1), Color(0xFF0F766E))
        else -> Triple("Family", Color(0xFFEFF6FF), Color(0xFF2563EB))
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}
