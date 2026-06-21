package com.example.lev.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lev.data.LeaveApplication
import com.example.lev.ui.components.LeaveTypeDropdown
import com.example.lev.ui.theme.LevTheme
import com.example.lev.viewmodel.LeaveViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditLeaveRequestScreen(
    leaveId: Int,
    viewModel: LeaveViewModel,
    onBackClick: () -> Unit
) {
    var leave by remember { mutableStateOf<LeaveApplication?>(null) }
    
    LaunchedEffect(leaveId) {
        leave = viewModel.getLeaveById(leaveId)
    }

    if (leave != null) {
        EditLeaveRequestContent(
            leave = leave!!,
            onBackClick = onBackClick,
            onUpdateRequest = { updatedReason, updatedType, start, end ->
                viewModel.updateLeaveRequest(leave!!.copy(
                    reason = updatedReason, 
                    leaveType = updatedType,
                    startDate = start,
                    endDate = end,
                    totalDays = ((end - start) / (1000 * 60 * 60 * 24)).toInt() + 1
                ))
                onBackClick()
            },
            onCancelRequest = {
                viewModel.cancelLeaveRequest(leave!!)
                onBackClick()
            }
        )
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditLeaveRequestContent(
    leave: LeaveApplication,
    onBackClick: () -> Unit = {},
    onUpdateRequest: (String, String, Long, Long) -> Unit = { _, _, _, _ -> },
    onCancelRequest: () -> Unit = {}
) {
    var reason by remember { mutableStateOf(leave.reason) }
    var selectedLeaveType by remember { mutableStateOf(leave.leaveType) }
    var startDateMillis by remember { mutableStateOf<Long?>(leave.startDate) }
    var endDateMillis by remember { mutableStateOf<Long?>(leave.endDate) }

    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }

    fun submitUpdate() {
        if (startDateMillis != null && endDateMillis != null && endDateMillis!! >= startDateMillis!!) {
            onUpdateRequest(reason, selectedLeaveType, startDateMillis!!, endDateMillis!!)
        }
    }

    if (showStartDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = startDateMillis)
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    startDateMillis = datePickerState.selectedDateMillis
                    showStartDatePicker = false
                }) { Text("OK") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showEndDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = endDateMillis)
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    endDateMillis = datePickerState.selectedDateMillis
                    showEndDatePicker = false
                }) { Text("OK") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Leave Request", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color(0xFF2C64C6))
                    }
                },
                actions = {
                    Surface(
                        color = Color(0xFFFFEBD2),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(end = 16.dp)
                    ) {
                        Text(
                            text = leave.status,
                            color = Color(0xFFF19E38),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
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
            // Warning Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFE8F0FE)
            ) {
                Text(
                    text = "You can only edit leave requests that are in pending status.",
                    color = Color(0xFF2C64C6),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }

            // Balance Summary Card (Simplified)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2C64C6))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "$selectedLeaveType Balance",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )
                    Text(
                        text = "12 days",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Form Fields
            Column {
                Text("Leave Type", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                LeaveTypeDropdown(
                    selectedOption = selectedLeaveType,
                    onOptionSelected = { selectedLeaveType = it }
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Start Date", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Box {
                        OutlinedTextField(
                            value = startDateMillis?.let { sdf.format(Date(it)) } ?: "",
                            onValueChange = { },
                            readOnly = true,
                            placeholder = { Text("dd/mm/yyyy", color = Color.LightGray) },
                            trailingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color.Gray) },
                            shape = RoundedCornerShape(12.dp),
                            enabled = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = Color.Black,
                                disabledBorderColor = Color(0xFFF1F1F1),
                                disabledContainerColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { showStartDatePicker = true })
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("End Date", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Box {
                        OutlinedTextField(
                            value = endDateMillis?.let { sdf.format(Date(it)) } ?: "",
                            onValueChange = { },
                            readOnly = true,
                            placeholder = { Text("dd/mm/yyyy", color = Color.LightGray) },
                            trailingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color.Gray) },
                            shape = RoundedCornerShape(12.dp),
                            enabled = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = Color.Black,
                                disabledBorderColor = Color(0xFFF1F1F1),
                                disabledContainerColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { showEndDatePicker = true })
                    }
                }
            }

            Column {
                Text("Reason", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    placeholder = { Text("Please provide a reason for your leave...", color = Color.LightGray) },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submitUpdate() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color.White,
                        unfocusedBorderColor = Color(0xFFF1F1F1)
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { submitUpdate() },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C64C6)),
                enabled = startDateMillis != null && endDateMillis != null && endDateMillis!! >= startDateMillis!!
            ) {
                Text("Update Request", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onCancelRequest,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEA4335))
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = Color(0xFFEA4335))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cancel Request", color = Color(0xFFEA4335), fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EditLeaveRequestPreview() {
    LevTheme {
        EditLeaveRequestContent(
            leave = LeaveApplication(
                leaveId = 1,
                employeeId = 1,
                applicantRole = "Employee",
                approverId = 2,
                approverRole = "MANAGER",
                leaveType = "Annual Leave",
                startDate = 0,
                endDate = 0,
                totalDays = 3,
                reason = "Family vacation",
                status = "Pending"
            )
        )
    }
}
