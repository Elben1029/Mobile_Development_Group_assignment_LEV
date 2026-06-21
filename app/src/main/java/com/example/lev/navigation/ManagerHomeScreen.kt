package com.example.lev.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.lev.ui.components.ManagerBottomNavigationBar
import com.example.lev.ui.components.ManagerLeaveBalanceCard
import com.example.lev.data.LeaveWithEmployee
import com.example.lev.ui.theme.LevTheme
import com.example.lev.viewmodel.LeaveViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ManagerHomeScreen(
    viewModel: LeaveViewModel,
    onApprovalsClick: () -> Unit,
    onLeaveClick: () -> Unit,
    onProfileClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onApplyLeaveClick: () -> Unit,
    onTeamCalendarClick: () -> Unit
) {
    val userId = com.example.lev.data.SessionManager.currentUserId
    
    LaunchedEffect(userId) {
        viewModel.loadUser(userId)
    }

    val user by viewModel.currentUser.collectAsState()
    val unreadCount by viewModel.getUnreadNotificationCount(userId).collectAsState(initial = 0)
    val pendingList by viewModel.getPendingLeavesForManager(userId).collectAsState(initial = emptyList())
    
    val annualUsed by viewModel.getLeaveBalance(userId, "Annual Leave").collectAsState(initial = 0)
    val medicalUsed by viewModel.getLeaveBalance(userId, "Medical Leave").collectAsState(initial = 0)
    val emergencyUsed by viewModel.getLeaveBalance(userId, "Emergency Leave").collectAsState(initial = 0)

    val annualTotal = user?.annualQuota ?: 14
    val medicalTotal = user?.medicalQuota ?: 14
    val emergencyTotal = user?.emergencyQuota ?: 3
    
    val teamLeaves by viewModel.getApprovedLeavesWithEmployeeByDepartment(user?.department ?: "").collectAsState(initial = emptyList())

    ManagerHomeContent(
        userName = user?.name ?: "",
        department = user?.department ?: "",
        profilePictureUri = user?.profilePictureUri,
        unreadCount = unreadCount,
        pendingApprovalsCount = pendingList.size,
        annualUsed = annualUsed,
        annualTotal = annualTotal,
        medicalUsed = medicalUsed,
        medicalTotal = medicalTotal,
        emergencyUsed = emergencyUsed,
        emergencyTotal = emergencyTotal,
        teamLeaves = teamLeaves,
        onHomeClick = { /* Already here */ },
        onLeaveClick = onLeaveClick,
        onApprovalsClick = onApprovalsClick,
        onProfileClick = onProfileClick,
        onNotificationClick = onNotificationClick,
        onApplyLeaveClick = onApplyLeaveClick,
        onTeamCalendarClick = onTeamCalendarClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagerHomeContent(
    userName: String,
    department: String,
    profilePictureUri: String? = null,
    unreadCount: Int,
    pendingApprovalsCount: Int,
    annualUsed: Int,
    annualTotal: Int,
    medicalUsed: Int,
    medicalTotal: Int,
    emergencyUsed: Int,
    emergencyTotal: Int,
    teamLeaves: List<LeaveWithEmployee>,
    onHomeClick: () -> Unit,
    onLeaveClick: () -> Unit,
    onApprovalsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onApplyLeaveClick: () -> Unit,
    onTeamCalendarClick: () -> Unit
) {
    val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
    
    Scaffold(
        bottomBar = { 
            ManagerBottomNavigationBar(
                selected = "Home",
                unreadApprovalsCount = pendingApprovalsCount,
                onHomeClick = onHomeClick,
                onApprovalsClick = onApprovalsClick,
                onProfileClick = onProfileClick
            ) 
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
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (profilePictureUri != null) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(profilePictureUri)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "Profile Picture",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                val initials = if (userName.isNotBlank()) {
                                    userName.split(" ").filter { it.isNotBlank() }.map { it.take(1) }.joinToString("").uppercase()
                                } else {
                                    ""
                                }
                                Text(text = initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Manager View", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                            Text(text = userName, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text(text = department, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                        }
                        IconButton(onClick = onNotificationClick) {
                            BadgedBox(badge = { if (unreadCount > 0) Badge { Text(unreadCount.toString()) } }) {
                                Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.White)
                            }
                        }
                    }
                }
            }

            // My Balance
            item {
                Text(
                    text = "My Leave Balance",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 24.dp, top = 24.dp, bottom = 12.dp)
                )
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ManagerLeaveBalanceCard(title = "Annual Leave", used = annualUsed, total = annualTotal, color = Color(0xFF4285F4))
                    ManagerLeaveBalanceCard(title = "Medical Leave", used = medicalUsed, total = medicalTotal, color = Color(0xFF34A853))
                    ManagerLeaveBalanceCard(title = "Emergency Leave", used = emergencyUsed, total = emergencyTotal, color = Color(0xFFFBBC05))
                }
            }

            // Quick Actions Section
            item {
                Text(
                    text = "Quick Actions",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 24.dp, top = 24.dp, bottom = 12.dp)
                )
            }

            item {
                ManagerQuickActionsGrid(
                    onApplyLeaveClick = onApplyLeaveClick,
                    onLeaveHistoryClick = onLeaveClick,
                    onTeamCalendarClick = onTeamCalendarClick
                )
            }

            // Team Calendar Section
            item {
                Text(
                    text = "Upcoming Team Leaves",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 24.dp, top = 24.dp, bottom = 12.dp)
                )
            }

            if (teamLeaves.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        Text("No upcoming team leaves", color = Color.Gray)
                    }
                }
            } else {
                items(teamLeaves.take(5)) { leave ->
                    TeamLeaveMiniCard(leave, sdf)
                }
            }
            
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@Composable
fun ManagerQuickActionsGrid(
    onApplyLeaveClick: () -> Unit,
    onLeaveHistoryClick: () -> Unit,
    onTeamCalendarClick: () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ManagerQuickActionItem(
                icon = Icons.Default.CalendarToday,
                label = "Apply Leave",
                color = Color(0xFFE8F0FE),
                tint = Color(0xFF4285F4),
                onClick = onApplyLeaveClick,
                modifier = Modifier.weight(1f)
            )
            ManagerQuickActionItem(
                icon = Icons.AutoMirrored.Filled.Assignment,
                label = "Leave History",
                color = Color(0xFFE6F4EA),
                tint = Color(0xFF34A853),
                onClick = onLeaveHistoryClick,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ManagerQuickActionItem(
                icon = Icons.Default.People,
                label = "Team Calendar",
                color = Color(0xFFF3E5F5),
                tint = Color(0xFF9333EA),
                onClick = onTeamCalendarClick,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun ManagerQuickActionItem(
    icon: ImageVector,
    label: String,
    color: Color,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .aspectRatio(1f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = label, tint = tint)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ManagerHomePreview() {
    LevTheme {
        ManagerHomeContent(
            userName = "John Lim",
            department = "IT Department",
            unreadCount = 2,
            pendingApprovalsCount = 5,
            annualUsed = 5,
            annualTotal = 14,
            medicalUsed = 2,
            medicalTotal = 14,
            emergencyUsed = 0,
            emergencyTotal = 3,
            teamLeaves = emptyList(),
            onHomeClick = {},
            onLeaveClick = {},
            onApprovalsClick = {},
            onProfileClick = {},
            onNotificationClick = {},
            onApplyLeaveClick = {},
            onTeamCalendarClick = {}
        )
    }
}

@Composable
fun TeamLeaveMiniCard(leave: LeaveWithEmployee, sdf: SimpleDateFormat) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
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
                    Text(text = initials, color = Color(0xFF2C64C6), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = leave.employeeName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(text = "${leave.leaveType} • ${sdf.format(Date(leave.startDate))} - ${sdf.format(Date(leave.endDate))}", color = Color.Gray, fontSize = 12.sp)
            }
            Surface(
                color = Color(0xFFE6F4EA),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Approved",
                    color = Color(0xFF34A853),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
