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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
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
fun AssignManagerScreen(
    authViewModel: AuthViewModel,
    onBackClick: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val allUsers by authViewModel.getAllUsers().collectAsState(initial = emptyList())
    
    var selectedEmployeeId by remember { mutableStateOf<Int?>(null) }
    var selectedManagerId by remember { mutableStateOf<Int?>(null) }
    
    val selectedEmployee = allUsers.find { it.userId == selectedEmployeeId }
    val selectedManager = allUsers.find { it.userId == selectedManagerId }

    var note by remember { mutableStateOf("") }
    
    var employeeExpanded by remember { mutableStateOf(false) }
    var managerExpanded by remember { mutableStateOf(false) }

    fun submitAssignManager() {
        if (selectedEmployeeId != null && selectedManagerId != null) {
            val updatedUser = selectedEmployee!!.copy(managerId = selectedManagerId)
            authViewModel.updateUser(updatedUser) { success ->
                if (success) {
                    android.widget.Toast.makeText(context, "Manager assigned!", android.widget.Toast.LENGTH_SHORT).show()
                    onBackClick()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Assign Manager", fontWeight = FontWeight.Bold) },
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
                    Icon(Icons.Default.GroupAdd, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Assign employees to reporting managers", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Link an employee with the appropriate manager for leave approval workflow.", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                }
            }

            // Employee Selector
            HRDropdownField(
                label = "Select Employee", 
                value = selectedEmployee?.let { "${it.name} (${it.employeeDisplayId})" } ?: "", 
                placeholder = "Search or select employee...", 
                icon = Icons.Default.Search,
                options = allUsers.filter { it.role == "Employee" }.map { "${it.name} (${it.employeeDisplayId})" },
                onOptionSelected = { displayText ->
                    selectedEmployeeId = allUsers.find { "${it.name} (${it.employeeDisplayId})" == displayText }?.userId
                }
            )

            // Employee Info Summary
            if (selectedEmployee != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Employee Name", color = Color.Gray, fontSize = 14.sp)
                            Text(selectedEmployee.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Employee ID", color = Color.Gray, fontSize = 14.sp)
                            Text(selectedEmployee.employeeDisplayId, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Department", color = Color.Gray, fontSize = 14.sp)
                            Text(selectedEmployee.department, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Role", color = Color.Gray, fontSize = 14.sp)
                            Text(selectedEmployee.role, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0xFFF1F1F1))
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Current Assignment", color = Color.Gray, fontSize = 14.sp)
                            val currentManager = allUsers.find { it.userId == selectedEmployee.managerId }
                            Surface(color = if (currentManager != null) Color(0xFFE8F0FE) else Color(0xFFF1F1F1), shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = currentManager?.name ?: "Not assigned", 
                                    color = if (currentManager != null) Color(0xFF2C64C6) else Color.Gray, 
                                    fontSize = 12.sp, 
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Manager Assignment Section
            Text("Manager Assignment", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            HRDropdownField(
                label = "Select Manager", 
                value = selectedManager?.let { "${it.name} (${it.employeeDisplayId})" } ?: "", 
                placeholder = "Select manager", 
                icon = Icons.Default.Person,
                options = allUsers.filter { it.role == "Manager" }.map { "${it.name} (${it.employeeDisplayId})" },
                onOptionSelected = { displayText ->
                    selectedManagerId = allUsers.find { "${it.name} (${it.employeeDisplayId})" == displayText }?.userId
                }
            )

            // Selected Manager Card
            if (selectedManager != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF2C64C6)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = selectedManager.name.take(2).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(text = "Manager Name", color = Color.Gray, fontSize = 12.sp)
                                    Text(text = selectedManager.name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(text = "Employee ID", color = Color.Gray, fontSize = 12.sp)
                                    Text(text = selectedManager.employeeDisplayId, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(text = "Department", color = Color.Gray, fontSize = 12.sp)
                                    Text(text = selectedManager.department, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(text = "Role", color = Color.Gray, fontSize = 12.sp)
                                    Text(text = selectedManager.role, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Note field
            HRFormField(
                label = "Add Note (Optional)",
                value = note,
                onValueChange = { note = it },
                placeholder = "Add note (optional)...",
                icon = Icons.Default.Description,
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submitAssignManager() })
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF2C64C6), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Changes will apply immediately after saving.", color = Color.Gray, fontSize = 12.sp)
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { submitAssignManager() },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C64C6))
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Assign Manager", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { 
                        selectedEmployeeId = null
                        selectedManagerId = null
                        note = ""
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

@Preview(showBackground = true)
@Composable
fun AssignManagerPreview() {
    LevTheme {
        // Mocking
    }
}
