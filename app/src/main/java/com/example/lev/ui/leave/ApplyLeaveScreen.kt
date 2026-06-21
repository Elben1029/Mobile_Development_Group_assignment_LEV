package com.example.lev.leave

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lev.data.SessionManager
import com.example.lev.ui.components.LeaveTypeDropdown
import com.example.lev.ui.theme.LevTheme
import com.example.lev.viewmodel.LeaveViewModel
import com.example.lev.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplyLeaveScreen(
    viewModel: LeaveViewModel,
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    
    val empId = SessionManager.currentUserId
    LaunchedEffect(empId) {
        viewModel.loadUser(empId)
    }

    LaunchedEffect(uiState) {
        when (uiState) {
            is UiState.Success -> {
                android.widget.Toast.makeText(
                    context,
                    (uiState as UiState.Success).message,
                    android.widget.Toast.LENGTH_SHORT
                ).show()
                viewModel.resetUiState()
                onBackClick()
            }

            is UiState.Error -> {
                android.widget.Toast.makeText(
                    context,
                    (uiState as UiState.Error).message,
                    android.widget.Toast.LENGTH_SHORT
                ).show()
                viewModel.resetUiState()
            }

            else -> Unit
        }
    }

    ApplyLeaveContent(
        uiState = uiState,
        viewModel = viewModel,
        onBackClick = onBackClick,
        onApplyClick = { reason, leaveType, startDate, endDate, attachmentUri ->
            viewModel.applyLeave(
                employeeId = SessionManager.currentUserId,
                startDate = startDate,
                endDate = endDate,
                reason = reason,
                leaveType = leaveType,
                attachmentUri = attachmentUri
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplyLeaveContent(
    uiState: UiState,
    viewModel: LeaveViewModel,
    onBackClick: () -> Unit = {},
    onApplyClick: (String, String, Long, Long, String?) -> Unit = { _, _, _, _, _ -> }
) {
    var reason by remember { mutableStateOf("") }
    var selectedLeaveType by remember { mutableStateOf("Annual Leave") }
    
    val empId = SessionManager.currentUserId
    val balance by viewModel.getLeaveBalance(empId, selectedLeaveType).collectAsState(initial = 0)
    val user by viewModel.currentUser.collectAsState()
    
    val totalQuota = when (selectedLeaveType) {
        "Annual Leave" -> user?.annualQuota ?: 14
        "Medical Leave" -> user?.medicalQuota ?: 14
        "Emergency Leave" -> user?.emergencyQuota ?: 3
        else -> 0
    }

    var startDateMillis by remember { mutableStateOf<Long?>(null) }
    var endDateMillis by remember { mutableStateOf<Long?>(null) }
    
    var attachmentUri by remember { mutableStateOf<Uri?>(null) }
    
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }

    fun submitApplication() {
        if (startDateMillis != null && endDateMillis != null && endDateMillis!! >= startDateMillis!!) {
            onApplyClick(
                reason,
                selectedLeaveType,
                startDateMillis!!,
                endDateMillis!!,
                attachmentUri?.toString()
            )
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        attachmentUri = uri
    }

    val selectedDays = if (startDateMillis != null && endDateMillis != null) {
        ((endDateMillis!! - startDateMillis!!) / (1000 * 60 * 60 * 24)).toInt() + 1
    } else {
        0
    }

    if (showStartDatePicker) {
        val datePickerState = rememberDatePickerState()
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
        val datePickerState = rememberDatePickerState()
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
                title = { Text("Apply Leave", fontWeight = FontWeight.Bold) },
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
            // Balance Summary Card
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
                    if (selectedLeaveType == "Unpaid Leave") {
                        Text(
                            text = "Unlimited",
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "No quota limit",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    } else {
                        Text(
                            text = "$balance days",
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Out of $totalQuota days available",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }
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
                                disabledPlaceholderColor = Color.LightGray,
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
                                disabledPlaceholderColor = Color.LightGray,
                                disabledContainerColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { showEndDatePicker = true })
                    }
                }
            }

            // Duration Display
            if (startDateMillis != null && endDateMillis != null) {
                if (selectedDays > 0) {
                    Text(
                        text = "Total Duration: $selectedDays days",
                        color = Color(0xFF2C64C6),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    if (selectedLeaveType != "Unpaid Leave" && selectedDays > balance) {
                        Text(
                            text = "Insufficient leave balance. You only have $balance days left.",
                            color = Color.Red,
                            fontSize = 12.sp
                        )
                    }
                } else {
                    Text(
                        text = "End date must be after start date",
                        color = Color.Red,
                        fontSize = 12.sp
                    )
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
                    keyboardActions = KeyboardActions(onDone = { submitApplication() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color.White,
                        unfocusedBorderColor = Color(0xFFF1F1F1)
                    )
                )
            }

            Column {
                Text("Attachment (Optional)", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { launcher.launch("*/*") },
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF1F1F1))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (attachmentUri != null) {
                            Icon(Icons.Default.AttachFile, contentDescription = null, tint = Color(0xFF2C64C6))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = attachmentUri?.lastPathSegment ?: "File selected",
                                color = Color.Black,
                                fontSize = 14.sp,
                                maxLines = 1
                            )
                            IconButton(onClick = { attachmentUri = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Remove")
                            }
                        } else {
                            Text("Click to upload file (PDF, JPG, PNG)", color = Color.Gray, fontSize = 14.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { submitApplication() },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C64C6)),
                enabled = startDateMillis != null &&
                        endDateMillis != null &&
                        endDateMillis!! >= startDateMillis!! &&
                        uiState !is UiState.Loading
            ) {
                if (uiState is UiState.Loading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Submit Application", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (uiState is UiState.Success) {
                Text(uiState.message, color = Color(0xFF34A853), textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth())
            } else if (uiState is UiState.Error) {
                Text(uiState.message, color = Color(0xFFEA4335), textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ApplyLeavePreview() {
    LevTheme {
        // Mocking
    }
}
