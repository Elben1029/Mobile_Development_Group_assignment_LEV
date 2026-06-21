package com.example.lev.ui.notifications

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lev.data.Notification
import com.example.lev.ui.components.EmployeeBottomNavigationBar
import com.example.lev.ui.components.HRBottomNavigationBar
import com.example.lev.ui.components.ManagerBottomNavigationBar
import com.example.lev.ui.theme.LevTheme
import com.example.lev.viewmodel.LeaveViewModel

@Composable
fun NotificationScreen(
    viewModel: LeaveViewModel,
    userId: Int,
    role: String = "Employee",
    onHomeClick: () -> Unit = {},
    onLeaveClick: () -> Unit = {},
    onApprovalsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onDashboardClick: () -> Unit = {},
    onEmployeesClick: () -> Unit = {},
    onReportsClick: () -> Unit = {}
) {
    val notifications by viewModel.getNotifications(userId).collectAsState(initial = emptyList())
    NotificationScreenContent(
        notifications = notifications, 
        role = role,
        onMarkAllAsRead = { viewModel.markAllNotificationsAsRead(userId) },
        onNotificationClick = { viewModel.markNotificationAsRead(it) },
        onHomeClick = onHomeClick,
        onLeaveClick = onLeaveClick,
        onApprovalsClick = onApprovalsClick,
        onProfileClick = onProfileClick,
        onDashboardClick = onDashboardClick,
        onEmployeesClick = onEmployeesClick,
        onReportsClick = onReportsClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreenContent(
    notifications: List<Notification>,
    role: String = "Employee",
    onMarkAllAsRead: () -> Unit = {},
    onNotificationClick: (Int) -> Unit = {},
    onHomeClick: () -> Unit = {},
    onLeaveClick: () -> Unit = {},
    onApprovalsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onDashboardClick: () -> Unit = {},
    onEmployeesClick: () -> Unit = {},
    onReportsClick: () -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf("All") }

    Scaffold(
        bottomBar = {
            when (role) {
                "Manager" -> {
                    ManagerBottomNavigationBar(
                        selected = "Approvals",
                        onHomeClick = onHomeClick,
                        onApprovalsClick = onApprovalsClick,
                        onProfileClick = onProfileClick
                    )
                }
                "HR" -> {
                    HRBottomNavigationBar(
                        selected = "Dashboard",
                        onDashboardClick = onDashboardClick,
                        onEmployeesClick = onEmployeesClick,
                        onReportsClick = onReportsClick,
                        onProfileClick = onProfileClick
                    )
                }
                else -> {
                    EmployeeBottomNavigationBar(
                        selected = "Home",
                        onHomeClick = onHomeClick,
                        onProfileClick = onProfileClick
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FA))
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Notifications", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onMarkAllAsRead) {
                    BadgedBox(badge = { 
                        val unreadCount = notifications.count { !it.isRead }
                        if (unreadCount > 0) Badge { Text(unreadCount.toString()) } 
                    }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Mark all as read")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Tabs
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TabChip(label = "All", isSelected = selectedTab == "All") { selectedTab = "All" }
                TabChip(label = "Unread", isSelected = selectedTab == "Unread") { selectedTab = "Unread" }
            }

            Spacer(modifier = Modifier.height(24.dp))

            val displayList = if (selectedTab == "Unread") notifications.filter { !it.isRead } else notifications

            if (displayList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(if (selectedTab == "Unread") "No unread notifications" else "No notifications yet", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(displayList) { notif ->
                        NotificationItem(
                            notif = notif,
                            onClick = { onNotificationClick(notif.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TabChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = if (isSelected) Color(0xFF2C64C6) else Color.White,
        shape = RoundedCornerShape(20.dp),
        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF1F1F1))
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.White else Color.Gray,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun NotificationItem(
    notif: Notification,
    onClick: () -> Unit = {}
) {
    val (icon, tint, label) = when (notif.type) {
        "SUBMITTED", "ALERT" -> Triple(Icons.Default.NotificationsNone, Color(0xFFFF9800), "Alert")
        "SUCCESS" -> Triple(Icons.Default.CheckCircle, Color(0xFF34A853), "Success")
        "INFO" -> Triple(Icons.Default.Info, Color(0xFF4285F4), "Info")
        "REPORT" -> Triple(Icons.Default.BarChart, Color(0xFF9333EA), "Report")
        "APPROVED" -> Triple(Icons.Default.CheckCircle, Color(0xFF34A853), "Approved")
        "REJECTED" -> Triple(Icons.Default.Cancel, Color(0xFFEA4335), "Rejected")
        else -> Triple(Icons.Default.Info, Color(0xFF2196F3), "Info")
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = Color.White
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Unread dot
            if (!notif.isRead) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2C64C6))
                        .offset(y = 20.dp) // Align with text start
                )
                Spacer(modifier = Modifier.width(8.dp))
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(tint.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = notif.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Surface(
                        color = tint.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = label,
                            color = tint,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = notif.message, color = Color.Gray, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Just now", color = Color.LightGray, fontSize = 12.sp) // Mocking time
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NotificationScreenPreview() {
    LevTheme {
        NotificationScreenContent(
            notifications = listOf(
                Notification(1, 1, "New Leave Request", "Sarah Ahmad submitted annual leave for 15 May - 17 May 2026.", "SUBMITTED", System.currentTimeMillis())
            )
        )
    }
}
