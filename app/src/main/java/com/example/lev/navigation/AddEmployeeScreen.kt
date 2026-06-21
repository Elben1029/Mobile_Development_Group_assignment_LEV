package com.example.lev.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
fun AddEmployeeScreen(
    authViewModel: AuthViewModel,
    onBackClick: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val allUsers by authViewModel.getAllUsers().collectAsState(initial = emptyList())
    
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("123") }
    var department by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var selectedManagerId by remember { mutableStateOf<Int?>(null) }
    var managerName by remember { mutableStateOf("") }

    val roles = listOf("Employee", "Manager", "HR")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add New Employee", fontWeight = FontWeight.Bold) },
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
            Text(text = "Basic Information", fontWeight = FontWeight.Bold, fontSize = 16.sp)

            HRFormField(label = "Full Name", value = name, onValueChange = { name = it }, placeholder = "Enter full name", icon = Icons.Default.Person)
            HRFormField(label = "Email Address", value = email, onValueChange = { email = it }, placeholder = "employee@company.com", icon = Icons.Default.Email)
            HRFormField(label = "Password", value = password, onValueChange = { password = it }, placeholder = "Create password", icon = Icons.Default.Lock)
            
            HRFormField(label = "Department", value = department, onValueChange = { department = it }, placeholder = "Enter department name", icon = Icons.Default.Business)
            HRDropdownField(
                label = "Role", 
                value = role, 
                placeholder = "Select role", 
                icon = Icons.Default.Security,
                options = roles,
                onOptionSelected = { role = it }
            )
            HRDropdownField(
                label = "Assigned Manager", 
                value = managerName, 
                placeholder = "Select manager", 
                icon = Icons.Default.Person,
                options = allUsers.filter { it.role == "Manager" }.map { it.name },
                onOptionSelected = { name ->
                    managerName = name
                    selectedManagerId = allUsers.find { it.name == name }?.userId
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { 
                    if (name.isNotBlank() && email.isNotBlank() && password.isNotBlank()) {
                        authViewModel.register(
                            name = name,
                            email = email,
                            password = password,
                            role = role.ifBlank { "Employee" },
                            department = department.ifBlank { "IT Department" },
                            managerId = selectedManagerId
                        ) { success ->
                            if (success) {
                                android.widget.Toast.makeText(context, "Employee added!", android.widget.Toast.LENGTH_SHORT).show()
                                onBackClick()
                            } else {
                                android.widget.Toast.makeText(context, "Failed to add employee", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C64C6))
            ) {
                Text("Create Employee Account", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddEmployeePreview() {
    LevTheme {
        // Mock
    }
}
