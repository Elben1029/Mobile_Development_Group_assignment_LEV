package com.example.lev.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.lev.data.LeaveApplication
import com.example.lev.data.UserAccount
import com.example.lev.ui.theme.LevTheme
import com.example.lev.utils.DateFormatter
import com.example.lev.viewmodel.AuthViewModel
import com.example.lev.viewmodel.LeaveViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApprovalDetailsScreen(
    leaveId: Int,
    leaveViewModel: LeaveViewModel,
    authViewModel: AuthViewModel,
    onBackClick: () -> Unit
) {
    var leave by remember { mutableStateOf<LeaveApplication?>(null) }
    var employee by remember { mutableStateOf<UserAccount?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(leaveId) {
        leave = leaveViewModel.getLeaveById(leaveId)
        leave?.let {
            employee = authViewModel.getUserById(it.employeeId)
        }
        isLoading = false
    }

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else if (leave != null && employee != null) {
        val currentEmployee = employee!!
        val annualUsed by leaveViewModel
            .getUsedLeave(currentEmployee.userId, "Annual Leave")
            .collectAsState(initial = 0)
        val medicalUsed by leaveViewModel
            .getUsedLeave(currentEmployee.userId, "Medical Leave")
            .collectAsState(initial = 0)
        val emergencyUsed by leaveViewModel
            .getUsedLeave(currentEmployee.userId, "Emergency Leave")
            .collectAsState(initial = 0)

        ApprovalDetailsContent(
            leave = leave!!,
            employee = currentEmployee,
            annualBalance = (currentEmployee.annualQuota - annualUsed).coerceAtLeast(0),
            medicalBalance = (currentEmployee.medicalQuota - medicalUsed).coerceAtLeast(0),
            emergencyBalance = (currentEmployee.emergencyQuota - emergencyUsed).coerceAtLeast(0),
            onBackClick = onBackClick,
            onApprove = { comment ->
                leaveViewModel.approveLeave(leave!!, comment)
                onBackClick()
            },
            onReject = { comment ->
                leaveViewModel.rejectLeave(leave!!, comment)
                onBackClick()
            }
        )
    } else {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Leave request not found")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApprovalDetailsContent(
    leave: LeaveApplication,
    employee: UserAccount,
    annualBalance: Int = 0,
    medicalBalance: Int = 0,
    emergencyBalance: Int = 0,
    onBackClick: () -> Unit = {},
    onApprove: (String) -> Unit = {},
    onReject: (String) -> Unit = {}
) {
    var comment by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Approval Details",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = Color(0xFF2C64C6)
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 8.dp,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { onReject(comment) },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFEA4335)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Cancel,
                            contentDescription = null
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "Reject",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = { onApprove(comment) },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF34A853)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "Approve",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FA))
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color.White
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2C64C6)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (employee.profilePictureUri != null) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(employee.profilePictureUri)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Profile Picture",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                text = employee.name
                                    .split(" ")
                                    .filter { it.isNotEmpty() }
                                    .map { it.take(1) }
                                    .joinToString(""),
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = employee.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )

                        Text(
                            text = employee.department,
                            color = Color.Gray,
                            fontSize = 14.sp
                        )

                        Text(
                            text = employee.employeeDisplayId,
                            color = Color.LightGray,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            SectionCard(title = "Leave Information") {
                DetailItem(
                    icon = Icons.Default.CalendarToday,
                    label = "Leave Type",
                    value = leave.leaveType,
                    iconTint = Color(0xFF4285F4)
                )

                DetailItem(
                    icon = Icons.Default.DateRange,
                    label = "Date Range",
                    value = DateFormatter.formatRange(leave.startDate, leave.endDate),
                    iconTint = Color(0xFF34A853)
                )

                DetailItem(
                    icon = Icons.Default.Timer,
                    label = "Duration",
                    value = "${leave.totalDays} days",
                    iconTint = Color(0xFF9333EA)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            SectionCard(title = "Current Leave Balance") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BalanceMiniCard(
                        label = "Annual",
                        value = annualBalance.toString(),
                        color = Color(0xFFE8F0FE),
                        textColor = Color(0xFF2C64C6),
                        modifier = Modifier.weight(1f)
                    )

                    BalanceMiniCard(
                        label = "Medical",
                        value = medicalBalance.toString(),
                        color = Color(0xFFE6F4EA),
                        textColor = Color(0xFF34A853),
                        modifier = Modifier.weight(1f)
                    )

                    BalanceMiniCard(
                        label = "Emergency",
                        value = emergencyBalance.toString(),
                        color = Color(0xFFFEF7E0),
                        textColor = Color(0xFFFBBC05),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            SectionCard(title = "Reason") {
                Text(
                    text = leave.reason,
                    color = Color.DarkGray,
                    lineHeight = 20.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (leave.attachmentUri != null) {
                SectionCard(title = "Attachment") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AttachFile,
                            contentDescription = null,
                            tint = Color(0xFF2C64C6)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = "View Attached File",
                            color = Color(0xFF2C64C6),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                // In a real app, open URI with Intent
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            SectionCard(title = "Add Comment (Optional)") {
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    placeholder = {
                        Text("Add a comment for this approval...")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color(0xFFF8F9FA),
                        unfocusedBorderColor = Color(0xFFF1F1F1)
                    )
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun SectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                content()
            }
        }
    }
}

@Composable
fun DetailItem(
    icon: ImageVector,
    label: String,
    value: String,
    iconTint: Color
) {
    Row(
        modifier = Modifier.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(iconTint.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = label,
                color = Color.Gray,
                fontSize = 12.sp
            )

            Text(
                text = value,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun BalanceMiniCard(
    label: String,
    value: String,
    color: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = color,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = textColor
            )

            Text(
                text = label,
                fontSize = 10.sp,
                color = textColor
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ApprovalDetailsPreview() {
    LevTheme {
        ApprovalDetailsContent(
            leave = LeaveApplication(
                leaveId = 1,
                employeeId = 101,
                leaveType = "Annual Leave",
                startDate = System.currentTimeMillis(),
                endDate = System.currentTimeMillis() + (2 * 24 * 60 * 60 * 1000L),
                totalDays = 3,
                reason = "Family vacation to Langkawi. Will be traveling with family for a short break during the school holidays.",
                status = "Pending"
            ),
            employee = UserAccount(
                userId = 101,
                name = "Sarah Ahmad",
                email = "sarah@company.com",
                password = "123",
                role = "Employee",
                department = "IT Department",
                employeeDisplayId = "EMP-2026-0142"
            ),
            annualBalance = 11,
            medicalBalance = 14,
            emergencyBalance = 3
        )
    }
}
