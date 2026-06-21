package com.example.lev.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.lev.data.SessionManager
import com.example.lev.ui.components.EmployeeBottomNavigationBar
import com.example.lev.viewmodel.LeaveViewModel

@Composable
fun EmployeeDashboardScreen(
    leaveViewModel: LeaveViewModel,
    onNavigateToApplyLeave: () -> Unit,
    onNavigateToLeaveHistory: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToTeamCalendar: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val empId = SessionManager.currentUserId
    LaunchedEffect(empId) {
        leaveViewModel.loadUser(empId)
    }

    val user by leaveViewModel.currentUser.collectAsState()
    val unreadCount by leaveViewModel.getUnreadNotificationCount(empId).collectAsState(initial = 0)

    val annualUsed by leaveViewModel.getLeaveBalance(empId, "Annual Leave").collectAsState(initial = 0)
    val medicalUsed by leaveViewModel.getLeaveBalance(empId, "Medical Leave").collectAsState(initial = 0)
    val emergencyUsed by leaveViewModel.getLeaveBalance(empId, "Emergency Leave").collectAsState(initial = 0)

    val annualTotal = user?.annualQuota ?: 14
    val medicalTotal = user?.medicalQuota ?: 14
    val emergencyTotal = user?.emergencyQuota ?: 3

    EmployeeDashboardContent(
        employeeName = user?.name ?: "",
        department = user?.department ?: "",
        profilePictureUri = user?.profilePictureUri,
        notificationCount = unreadCount,
        annualUsed = annualUsed,
        annualTotal = annualTotal,
        medicalUsed = medicalUsed,
        medicalTotal = medicalTotal,
        emergencyUsed = emergencyUsed,
        emergencyTotal = emergencyTotal,
        onNavigateToApplyLeave = onNavigateToApplyLeave,
        onNavigateToLeaveHistory = onNavigateToLeaveHistory,
        onNavigateToNotifications = onNavigateToNotifications,
        onNavigateToTeamCalendar = onNavigateToTeamCalendar,
        onNavigateToProfile = onNavigateToProfile
    )
}

@Composable
fun EmployeeDashboardContent(
    employeeName: String,
    department: String,
    profilePictureUri: String? = null,
    notificationCount: Int,
    annualUsed: Int,
    annualTotal: Int,
    medicalUsed: Int,
    medicalTotal: Int,
    emergencyUsed: Int,
    emergencyTotal: Int,
    onNavigateToApplyLeave: () -> Unit,
    onNavigateToLeaveHistory: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToTeamCalendar: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    Scaffold(
        bottomBar = { 
            EmployeeBottomNavigationBar(
                selected = "Home",
                onHomeClick = { /* Already here */ },
                onProfileClick = onNavigateToProfile
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF8F9FA))
        ) {
            item {
                EmployeeDashboardHeader(
                    employeeInitials = employeeName.split(" ").filter { it.isNotEmpty() }.map { it.take(1) }.joinToString(""),
                    employeeName = employeeName,
                    department = department,
                    profilePictureUri = profilePictureUri,
                    notificationCount = notificationCount,
                    onNavigateToNotifications = onNavigateToNotifications
                )
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }

            item {
                Text(
                    text = "Leave Balance",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LeaveBalanceProgressCard(title = "Annual Leave", used = annualUsed, total = annualTotal, color = Color(0xFF4285F4))
                    LeaveBalanceProgressCard(title = "Medical Leave", used = medicalUsed, total = medicalTotal, color = Color(0xFF34A853))
                    LeaveBalanceProgressCard(title = "Emergency Leave", used = emergencyUsed, total = emergencyTotal, color = Color(0xFFFBBC05))
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }

            item {
                Text(
                    text = "Quick Actions",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }

            item {
                EmployeeQuickActionsGrid(
                    onApplyLeaveClick = onNavigateToApplyLeave,
                    onLeaveHistoryClick = onNavigateToLeaveHistory,
                    onTeamCalendarClick = onNavigateToTeamCalendar
                )
            }
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeDashboardHeader(
    employeeInitials: String,
    employeeName: String,
    department: String,
    profilePictureUri: String? = null,
    notificationCount: Int,
    onNavigateToNotifications: () -> Unit
) {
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
                    Text(text = employeeInitials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Good Morning", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                Text(text = employeeName, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(text = department, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
            }
            IconButton(onClick = onNavigateToNotifications) {
                BadgedBox(badge = { if (notificationCount > 0) Badge { Text(notificationCount.toString()) } }) {
                    Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun LeaveBalanceProgressCard(
    title: String,
    used: Int,
    total: Int,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(text = title, fontWeight = FontWeight.SemiBold, color = Color.DarkGray)
                Text(
                    text = "$used/$total days",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2C64C6)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { if (total > 0) used.toFloat() / total.toFloat() else 0f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = color,
                trackColor = Color(0xFFF1F1F1)
            )
        }
    }
}

@Composable
fun EmployeeQuickActionsGrid(
    onApplyLeaveClick: () -> Unit,
    onLeaveHistoryClick: () -> Unit,
    onTeamCalendarClick: () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            EmployeeQuickActionItem(
                icon = Icons.Default.CalendarToday,
                label = "Apply Leave",
                color = Color(0xFFE8F0FE),
                tint = Color(0xFF4285F4),
                onClick = onApplyLeaveClick,
                modifier = Modifier.weight(1f)
            )
            EmployeeQuickActionItem(
                icon = Icons.AutoMirrored.Filled.Assignment,
                label = "Leave History",
                color = Color(0xFFE6F4EA),
                tint = Color(0xFF34A853),
                onClick = onLeaveHistoryClick,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            EmployeeQuickActionItem(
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
fun EmployeeQuickActionItem(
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

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun EmployeeDashboardPreview() {
    com.example.lev.ui.theme.LevTheme {
        EmployeeDashboardContent(
            employeeName = "John Doe",
            department = "Engineering",
            notificationCount = 3,
            annualUsed = 5,
            annualTotal = 14,
            medicalUsed = 2,
            medicalTotal = 14,
            emergencyUsed = 1,
            emergencyTotal = 3,
            onNavigateToApplyLeave = {},
            onNavigateToLeaveHistory = {},
            onNavigateToNotifications = {},
            onNavigateToTeamCalendar = {},
            onNavigateToProfile = {}
        )
    }
}
