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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lev.ui.components.HRDropdownField
import com.example.lev.ui.theme.LevTheme
import com.example.lev.viewmodel.LeaveViewModel
import com.example.lev.viewmodel.AuthViewModel
import com.example.lev.utils.LeaveReportPdfGenerator
import android.widget.Toast
import androidx.compose.foundation.clickable
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportFilterScreen(
    leaveViewModel: LeaveViewModel,
    authViewModel: AuthViewModel,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val allUsers by authViewModel.getAllUsers().collectAsState(initial = emptyList())
    val allLeaves by leaveViewModel.getAllProcessedLeaves().collectAsState(initial = emptyList())

    val departments = remember(allUsers) {
        listOf("All") + allUsers.map { it.department }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val employeeNames = remember(allUsers) {
        listOf("All") + allUsers.map { it.name }.distinct().sorted()
    }

    var dateFromMillis by remember { mutableStateOf<Long?>(null) }
    var dateToMillis by remember { mutableStateOf<Long?>(null) }
    var department by remember { mutableStateOf("All") }
    var employeeName by remember { mutableStateOf("All") }
    var leaveType by remember { mutableStateOf("All") }
    var status by remember { mutableStateOf("All") }
    
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    var showFromDatePicker by remember { mutableStateOf(false) }
    var showToDatePicker by remember { mutableStateOf(false) }

    if (showFromDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showFromDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateFromMillis = datePickerState.selectedDateMillis
                    showFromDatePicker = false
                }) { Text("OK") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showToDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showToDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateToMillis = datePickerState.selectedDateMillis
                    showToDatePicker = false
                }) { Text("OK") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Generate Report", fontWeight = FontWeight.Bold) },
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
            // Header Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF2C64C6),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.FilterList, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Report Generation Criteria", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Select the criteria to include in your generated report.", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                }
            }

            // Date Range
            Text("Date Range (Optional)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("From", color = Color.Gray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box {
                        OutlinedTextField(
                            value = dateFromMillis?.let { sdf.format(Date(it)) } ?: "",
                            onValueChange = {},
                            readOnly = true,
                            placeholder = { Text("Select Date") },
                            trailingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = false,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = Color.Black,
                                disabledBorderColor = Color(0xFFF1F1F1),
                                disabledContainerColor = Color.White,
                                disabledPlaceholderColor = Color.LightGray
                            )
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { showFromDatePicker = true })
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("To", color = Color.Gray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box {
                        OutlinedTextField(
                            value = dateToMillis?.let { sdf.format(Date(it)) } ?: "",
                            onValueChange = {},
                            readOnly = true,
                            placeholder = { Text("Select Date") },
                            trailingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = false,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = Color.Black,
                                disabledBorderColor = Color(0xFFF1F1F1),
                                disabledContainerColor = Color.White,
                                disabledPlaceholderColor = Color.LightGray
                            )
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { showToDatePicker = true })
                    }
                }
            }

            HRDropdownField(
                label = "Department", 
                value = department, 
                placeholder = "Select department", 
                icon = Icons.Default.Business,
                options = departments,
                onOptionSelected = { department = it }
            )
            HRDropdownField(
                label = "Employee", 
                value = employeeName, 
                placeholder = "Select employee", 
                icon = Icons.Default.Person,
                options = employeeNames,
                onOptionSelected = { employeeName = it }
            )
            HRDropdownField(
                label = "Leave Type", 
                value = leaveType, 
                placeholder = "Select leave type", 
                icon = Icons.Default.BeachAccess,
                options = listOf("All", "Annual Leave", "Medical Leave", "Emergency Leave", "Unpaid Leave"),
                onOptionSelected = { leaveType = it }
            )
            HRDropdownField(
                label = "Status", 
                value = status, 
                placeholder = "Select status", 
                icon = Icons.Default.Schedule,
                options = listOf("All", "Approved", "Rejected"),
                onOptionSelected = { status = it }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        val filteredLeaves = allLeaves.filter { leave ->
                            val matchDept = department == "All" || leave.employeeDepartment == department
                            val matchEmp = employeeName == "All" || leave.employeeName == employeeName
                            val matchType = leaveType == "All" || leave.leaveType == leaveType
                            val matchStatus = status == "All" || leave.status == status
                            val matchDateFrom = dateFromMillis == null || leave.startDate >= dateFromMillis!!
                            val matchDateTo = dateToMillis == null || leave.startDate <= dateToMillis!!
                            
                            matchDept && matchEmp && matchType && matchStatus && matchDateFrom && matchDateTo
                        }

                        if (filteredLeaves.isEmpty()) {
                            Toast.makeText(context, "No records match your criteria", Toast.LENGTH_SHORT).show()
                        } else {
                            try {
                                val approvedCount = filteredLeaves.count { it.status == "Approved" }
                                val rejectedCount = filteredLeaves.count { it.status == "Rejected" }
                                
                                val file = LeaveReportPdfGenerator.generatePdf(
                                    context = context,
                                    leaves = filteredLeaves,
                                    approved = approvedCount,
                                    rejected = rejectedCount
                                )
                                
                                Toast.makeText(context, "Report generated successfully!", Toast.LENGTH_SHORT).show()
                                
                                // Open PDF
                                val uri = androidx.core.content.FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    file
                                )
                                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                                    setDataAndType(uri, "application/pdf")
                                    addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(android.content.Intent.createChooser(intent, "Open Report"))
                                
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C64C6))
                ) {
                    Icon(Icons.Default.Assessment, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate & Open PDF", fontWeight = FontWeight.Bold)
                }
                
                OutlinedButton(
                    onClick = { 
                        dateFromMillis = null
                        dateToMillis = null
                        department = "All"
                        employeeName = "All"
                        leaveType = "All"
                        status = "All"
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2C64C6))
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = Color(0xFF2C64C6))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reset Filters", color = Color(0xFF2C64C6), fontWeight = FontWeight.Bold)
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
