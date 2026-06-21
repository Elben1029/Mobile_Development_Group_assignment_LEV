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
fun EditEmployeeScreen(
    employeeId: Int,
    authViewModel: AuthViewModel,
    onBackClick: () -> Unit
) {
    val allUsers by authViewModel.getAllUsers().collectAsState(initial = emptyList())
    
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var selectedManagerId by remember { mutableStateOf<Int?>(null) }
    var managerName by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Active") }

    val employee = allUsers.find { it.userId == employeeId }

    LaunchedEffect(employee, allUsers) {
        employee?.let {
            name = it.name
            email = it.email
            phone = it.phoneNumber
            department = it.department
            role = it.role
            selectedManagerId = it.managerId
            managerName = allUsers.find { m -> m.userId == it.managerId }?.name ?: ""
            status = "Active" 
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Employee", fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header Profile Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF2C64C6)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = name.split(" ").filter { it.isNotEmpty() }.map { it.take(1) }.joinToString("").ifBlank { "--" }, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(text = department, color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    }
                    Surface(color = Color(0xFFE6F4EA), shape = CircleShape) {
                        Text(text = role.ifBlank { "Employee" }, color = Color(0xFF34A853), fontSize = 10.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                    }
                }
            }

            Text(text = "Employee Information", fontWeight = FontWeight.Bold, fontSize = 16.sp)

            HRFormField(label = "Full Name", value = name, onValueChange = { name = it }, placeholder = "", icon = Icons.Default.Person)
            HRFormField(label = "Employee ID", value = employee?.employeeDisplayId ?: "", onValueChange = {}, placeholder = "", enabled = false)
            HRFormField(label = "Email Address", value = email, onValueChange = { email = it }, placeholder = "", icon = Icons.Default.Email)
            HRFormField(label = "Phone Number", value = phone, onValueChange = { phone = it }, placeholder = "", icon = Icons.Default.Phone)
            
            HRFormField(label = "Department", value = department, onValueChange = { department = it }, placeholder = "Enter department name", icon = Icons.Default.Business)
            HRDropdownField(
                label = "Role", 
                value = role, 
                placeholder = "", 
                icon = Icons.Default.Security,
                options = listOf("Employee", "Manager", "HR"),
                onOptionSelected = { role = it }
            )
            HRDropdownField(
                label = "Assigned Manager", 
                value = managerName, 
                placeholder = "", 
                icon = Icons.Default.Person,
                options = allUsers.filter { it.role == "Manager" }.map { it.name },
                onOptionSelected = { name ->
                    managerName = name
                    selectedManagerId = allUsers.find { it.name == name }?.userId
                }
            )
            HRDropdownField(
                label = "Account Status", 
                value = status, 
                placeholder = "", 
                icon = Icons.Default.CheckCircleOutline,
                options = listOf("Active", "Inactive"),
                onOptionSelected = { status = it }
            )

            // Profile Photo section
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Profile Photo", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFE8F0FE)), contentAlignment = Alignment.Center) {
                    Text(name.split(" ").filter { it.isNotEmpty() }.map { it.take(1) }.joinToString("").ifBlank { "--" }, color = Color(0xFF2C64C6), fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                OutlinedButton(onClick = { }, shape = RoundedCornerShape(8.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2C64C6))) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Change Photo", fontSize = 12.sp)
                }
            }

            Surface(modifier = Modifier.fillMaxWidth(), color = Color(0xFFE8F0FE), shape = RoundedCornerShape(12.dp)) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF2C64C6), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Update employee details and assigned role information.", color = Color(0xFF2C64C6), fontSize = 12.sp)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { 
                        employee?.let {
                            val updated = it.copy(
                                name = name,
                                email = email,
                                phoneNumber = phone,
                                department = department,
                                role = role,
                                managerId = selectedManagerId
                            )
                            authViewModel.updateUser(updated) { success ->
                                if (success) {
                                    onBackClick()
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C64C6))
                ) {
                    Text("Update Employee", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onBackClick,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2C64C6))
                ) {
                    Text("Cancel", color = Color(0xFF2C64C6), fontWeight = FontWeight.Bold)
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EditEmployeePreview() {
    LevTheme {
        // Mock
    }
}
