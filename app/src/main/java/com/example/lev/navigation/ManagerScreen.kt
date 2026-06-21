package com.example.lev.navigation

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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.lev.ui.components.HRBottomNavigationBar
import com.example.lev.ui.components.ManagerBottomNavigationBar
import com.example.lev.data.LeaveApplication
import com.example.lev.data.LeaveWithEmployee
import com.example.lev.ui.theme.LevTheme
import com.example.lev.viewmodel.LeaveViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ManagerScreen(
    viewModel: LeaveViewModel,
    navController: androidx.navigation.NavHostController
) {
    val role = com.example.lev.data.SessionManager.currentRole
    val userId = com.example.lev.data.SessionManager.currentUserId
    
    val pendingList by (if (role == "HR") {
        viewModel.getPendingLeavesForHR()
    } else {
        viewModel.getPendingLeavesForManager(userId)
    }).collectAsState(initial = emptyList())
    
    val unreadCount by viewModel.getUnreadNotificationCount(userId).collectAsState(initial = 0)

    ManagerScreenContent(
        pendingList = pendingList,
        unreadCount = unreadCount,
        onApprove = { item -> 
            viewModel.approveLeave(LeaveApplication(
                leaveId = item.leaveId,
                employeeId = item.employeeId,
                applicantRole = item.applicantRole,
                approverId = item.approverId,
                approverRole = item.approverRole,
                leaveType = item.leaveType,
                startDate = item.startDate,
                endDate = item.endDate,
                totalDays = item.totalDays,
                reason = item.reason,
                attachmentUri = item.attachmentUri,
                status = item.status,
                managerComment = item.managerComment
            )) 
        },
        onReject = { item -> 
            viewModel.rejectLeave(LeaveApplication(
                leaveId = item.leaveId,
                employeeId = item.employeeId,
                applicantRole = item.applicantRole,
                approverId = item.approverId,
                approverRole = item.approverRole,
                leaveType = item.leaveType,
                startDate = item.startDate,
                endDate = item.endDate,
                totalDays = item.totalDays,
                reason = item.reason,
                attachmentUri = item.attachmentUri,
                status = item.status,
                managerComment = item.managerComment
            )) 
        },
        onViewDetails = { navController.navigate(Screen.ApprovalDetails.createRoute(it.leaveId)) },
        onNotificationClick = { navController.navigate(Screen.Notification.route) },
        onHomeClick = { 
            if (role == "HR") navController.navigate(Screen.HRDashboard.route)
            else navController.navigate(Screen.ManagerHome.route)
        },
        onLeaveClick = { navController.navigate(Screen.LeaveHistory.route) },
        onApprovalsClick = { /* Already here */ },
        onProfileClick = { navController.navigate(Screen.Profile.route) },
        onApplyLeaveClick = { navController.navigate(Screen.ApplyLeave.route) },
        onReportsClick = { navController.navigate(Screen.HRReports.route) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagerScreenContent(
    pendingList: List<LeaveWithEmployee>,
    unreadCount: Int = 0,
    onApprove: (LeaveWithEmployee) -> Unit = {},
    onReject: (LeaveWithEmployee) -> Unit = {},
    onViewDetails: (LeaveWithEmployee) -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onLeaveClick: () -> Unit = {},
    onApprovalsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onApplyLeaveClick: () -> Unit = {},
    onReportsClick: () -> Unit = {}
) {
    val role = com.example.lev.data.SessionManager.currentRole
    Scaffold(
        bottomBar = { 
            if (role == "HR") {
                HRBottomNavigationBar(
                    selected = "Employees",
                    unreadApprovalsCount = pendingList.size,
                    onDashboardClick = onHomeClick,
                    onEmployeesClick = { /* already here */ },
                    onReportsClick = onReportsClick,
                    onProfileClick = onProfileClick
                )
            } else {
                ManagerBottomNavigationBar(
                    selected = "Approvals",
                    unreadApprovalsCount = pendingList.size,
                    onHomeClick = onHomeClick,
                    onApprovalsClick = { /* Already here */ },
                    onProfileClick = onProfileClick
                ) 
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FA))
        ) {
            // Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                        .background(Color(0xFF2C64C6))
                        .padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (role == "HR") "HR Approvals" else "Pending Approvals",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${pendingList.size} requests waiting for review",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 14.sp
                            )
                        }
                        IconButton(onClick = onNotificationClick) {
                            BadgedBox(badge = { 
                                if (unreadCount > 0) {
                                    Badge { Text(unreadCount.toString()) }
                                }
                            }) {
                                Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.White)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }

            if (pendingList.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.CheckCircleOutline, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(64.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("All caught up!", fontWeight = FontWeight.Bold, color = Color.Gray)
                            Text("No pending leave requests at the moment.", color = Color.LightGray, fontSize = 14.sp)
                        }
                    }
                }
            } else {
                items(pendingList) { leave ->
                    PendingApprovalCard(
                        leave = leave,
                        onApprove = { onApprove(leave) },
                        onReject = { onReject(leave) },
                        onViewDetails = { onViewDetails(leave) }
                    )
                }
            }
            
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@Composable
fun PendingApprovalCard(
    leave: LeaveWithEmployee,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onViewDetails: () -> Unit
) {
    val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE8F0FE)),
                    contentAlignment = Alignment.Center
                ) {
                    if (leave.employeeProfilePictureUri != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(leave.employeeProfilePictureUri)
                                .crossfade(true)
                                .build(),
                            contentDescription = "Profile Picture",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        val initials = leave.employeeName.split(" ").filter { it.isNotBlank() }.map { it.take(1) }.joinToString("").take(2).uppercase()
                        Text(text = initials, color = Color(0xFF2C64C6), fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = leave.employeeName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(text = leave.employeeDepartment, color = Color.Gray, fontSize = 12.sp)
                }
                Surface(
                    color = Color(0xFFFFEBD2),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Pending",
                        color = Color(0xFFF19E38),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            InfoRow(label = "Leave Type:", value = leave.leaveType)
            InfoRow(label = "Date:", value = "${sdf.format(Date(leave.startDate))} - ${sdf.format(Date(leave.endDate))}")
            InfoRow(label = "Duration:", value = "${leave.totalDays} days")

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Reason: ${leave.reason}",
                color = Color.Gray,
                fontSize = 12.sp,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onViewDetails,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2C64C6))
                ) {
                    Text("View Details", color = Color(0xFF2C64C6), fontSize = 12.sp)
                }
                Button(
                    onClick = onApprove,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34A853))
                ) {
                    Text("Approve", fontSize = 12.sp)
                }
                Button(
                    onClick = onReject,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA4335))
                ) {
                    Text("Reject", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color.Gray, fontSize = 14.sp)
        Text(text = value, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Preview(showBackground = true)
@Composable
fun ManagerScreenPreview() {
    LevTheme {
        ManagerScreenContent(
            pendingList = listOf(
                LeaveWithEmployee(
                    leaveId = 1,
                    employeeId = 101,
                    applicantRole = "Employee",
                    approverId = 55,
                    approverRole = "MANAGER",
                    leaveType = "Annual Leave",
                    startDate = 0,
                    endDate = 0,
                    totalDays = 3,
                    reason = "Family vacation to Langkawi",
                    status = "Pending",
                    employeeName = "Sarah Ahmad",
                    employeeDepartment = "IT Department",
                    managerComment = null
                )
            )
        )
    }
}
