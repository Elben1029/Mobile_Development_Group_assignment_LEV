package com.example.lev.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lev.ui.components.HRDropdownField
import com.example.lev.ui.components.HRFormField
import com.example.lev.ui.theme.LevTheme
import com.example.lev.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetLeaveQuotaScreen(
    authViewModel: AuthViewModel,
    onBackClick: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val allUsers by authViewModel.getAllUsers().collectAsState(initial = emptyList())
    var selectedUserId by remember { mutableStateOf<Int?>(null) }
    var employeeExpanded by remember { mutableStateOf(false) }

    val selectedUser = allUsers.find { it.userId == selectedUserId }

    var annualQuota by remember { mutableStateOf(14) }
    var medicalQuota by remember { mutableStateOf(14) }
    var emergencyQuota by remember { mutableStateOf(3) }

    LaunchedEffect(selectedUser) {
        selectedUser?.let {
            annualQuota = it.annualQuota
            medicalQuota = it.medicalQuota
            emergencyQuota = it.emergencyQuota
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Set Leave Quota", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color(0xFF2C64C6))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FA))
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Header Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF2C64C6),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Manage employee leave entitlement", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Configure annual, medical, and emergency leave quotas", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                }
            }

            // Employee Selector
            HRDropdownField(
                label = "Select Employee", 
                value = selectedUser?.name ?: "", 
                placeholder = "Search or select employee...", 
                icon = Icons.Default.Search,
                options = allUsers.map { it.name },
                onOptionSelected = { name ->
                    selectedUserId = allUsers.find { it.name == name }?.userId
                }
            )

            // Employee Summary Card
            if (selectedUser != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Employee Name", color = Color.Gray, fontSize = 14.sp)
                            Text(selectedUser.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Employee ID", color = Color.Gray, fontSize = 14.sp)
                            Text(selectedUser.employeeDisplayId, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Department", color = Color.Gray, fontSize = 14.sp)
                            Text(selectedUser.department, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                    }
                }
            }

            // Quota Settings
            Text("Leave Quota Settings", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                QuotaCounterItem(
                    label = "Annual Leave", 
                    value = annualQuota.toString(), 
                    icon = Icons.Default.CalendarToday, 
                    tint = Color(0xFF4285F4),
                    onIncrement = { annualQuota++ },
                    onDecrement = { if (annualQuota > 0) annualQuota-- }
                )
                QuotaCounterItem(
                    label = "Medical Leave", 
                    value = medicalQuota.toString(), 
                    icon = Icons.Default.AddCircleOutline, 
                    tint = Color(0xFF34A853),
                    onIncrement = { medicalQuota++ },
                    onDecrement = { if (medicalQuota > 0) medicalQuota-- }
                )
                QuotaCounterItem(
                    label = "Emergency Leave", 
                    value = emergencyQuota.toString(), 
                    icon = Icons.Default.FlashOn, 
                    tint = Color(0xFF9333EA),
                    onIncrement = { emergencyQuota++ },
                    onDecrement = { if (emergencyQuota > 0) emergencyQuota-- }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF2C64C6), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Quota will apply immediately after saving.", color = Color.Gray, fontSize = 12.sp)
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { 
                        if (selectedUser != null) {
                            val updatedUser = selectedUser.copy(
                                annualQuota = annualQuota,
                                medicalQuota = medicalQuota,
                                emergencyQuota = emergencyQuota
                            )
                            authViewModel.updateUser(updatedUser) { success ->
                                if (success) {
                                    android.widget.Toast.makeText(context, "Quota updated!", android.widget.Toast.LENGTH_SHORT).show()
                                    onBackClick()
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C64C6))
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Quota Settings", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { 
                        selectedUserId = null
                        annualQuota = 14
                        medicalQuota = 14
                        emergencyQuota = 3
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.Gray)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reset", color = Color.Gray, fontWeight = FontWeight.Bold)
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun QuotaCounterItem(
    label: String, 
    value: String, 
    icon: androidx.compose.ui.graphics.vector.ImageVector, 
    tint: Color,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF1F1F1))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(tint.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(text = "days", color = Color.Gray, fontSize = 10.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDecrement, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Remove, contentDescription = null, tint = Color.Gray)
                }
                Text(text = value, modifier = Modifier.padding(horizontal = 16.dp), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                IconButton(onClick = onIncrement, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.Gray)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SetLeaveQuotaPreview() {
    LevTheme {
        // Mock
    }
}
