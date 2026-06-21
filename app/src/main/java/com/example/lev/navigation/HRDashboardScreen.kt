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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.lev.ui.components.HRBottomNavigationBar
import com.example.lev.ui.theme.LevTheme

@Composable
fun HRDashboardScreen(
    leaveViewModel: com.example.lev.viewmodel.LeaveViewModel,
    authViewModel: com.example.lev.viewmodel.AuthViewModel,
    onNavigateToAddEmployee: () -> Unit,
    onNavigateToAssignManager: () -> Unit,
    onNavigateToSetLeaveQuota: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNotificationClick: () -> Unit,
    onEmployeesClick: () -> Unit,
    onProfileClick: () -> Unit,
    onPendingClick: () -> Unit
) {
    val empId = com.example.lev.data.SessionManager.currentUserId
    val currentUser by authViewModel.getUserByIdFlow(empId).collectAsState(initial = null)
    
    val pendingList by leaveViewModel.getPendingLeavesForHR().collectAsState(initial = emptyList())
    val allUsers by authViewModel.getAllUsers().collectAsState(initial = emptyList())
    val unreadCount by leaveViewModel.getUnreadNotificationCount(empId).collectAsState(initial = 0)
    
    val totalEmployees = allUsers.size
    val pendingApprovals = pendingList.size
    val onLeaveToday = 0 // Future logic: check current date in leave table
    val departments = allUsers.map { it.department }.distinct().size

    Scaffold(
        bottomBar = { 
            HRBottomNavigationBar(
                selected = "Dashboard",
                onDashboardClick = { /* Already here */ },
                onEmployeesClick = onEmployeesClick,
                onReportsClick = onNavigateToReports,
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
            // System Overview Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                        .background(Color(0xFF2C64C6))
                        .padding(24.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "HR Admin Dashboard",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = currentUser?.name ?: "System Overview",
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (currentUser?.profilePictureUri != null) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(LocalContext.current)
                                                .data(currentUser?.profilePictureUri)
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = "Profile Picture",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        val initials = currentUser?.name?.split(" ")?.filter { it.isNotEmpty() }?.map { it.take(1) }?.joinToString("") ?: "HR"
                                        Text(text = initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(onClick = onNotificationClick) {
                                    BadgedBox(badge = { if (unreadCount > 0) Badge { Text(unreadCount.toString()) } }) {
                                        Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.White)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HRStatCard(label = "Total Employees", value = totalEmployees.toString(), modifier = Modifier.weight(1f))
                            HRStatCard(label = "Pending Approvals", value = pendingApprovals.toString(), modifier = Modifier.weight(1f).clickable { onPendingClick() })
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HRStatCard(label = "On Leave Today", value = onLeaveToday.toString(), modifier = Modifier.weight(1f))
                            HRStatCard(label = "Departments", value = departments.toString(), modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Quick Actions
            item {
                Text(
                    text = "Quick Actions",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(24.dp)
                )
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        HRQuickActionItem(
                            icon = Icons.Default.PersonAdd,
                            label = "Add Employee",
                            color = Color(0xFF2C64C6),
                            onClick = onNavigateToAddEmployee,
                            modifier = Modifier.weight(1f)
                        )
                        HRQuickActionItem(
                            icon = Icons.Default.Security,
                            label = "Assign Manager",
                            color = Color(0xFF34A853),
                            onClick = onNavigateToAssignManager,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        HRQuickActionItem(
                            icon = Icons.Default.Settings,
                            label = "Set Leave Quota",
                            color = Color(0xFF9333EA),
                            onClick = onNavigateToSetLeaveQuota,
                            modifier = Modifier.weight(1f)
                        )
                        HRQuickActionItem(
                            icon = Icons.Default.BarChart,
                            label = "Generate Reports",
                            color = Color(0xFFFF9800),
                            onClick = onNavigateToReports,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Department Overview
            item {
                Text(
                    text = "Department Overview",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(24.dp)
                )
            }

            val deptStats = allUsers.groupBy { it.department }.mapValues { it.value.size }
            items(deptStats.keys.toList()) { deptName ->
                DepartmentCard(deptName, "${deptStats[deptName]} employees", "0")
            }
            
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun HRStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = Color.White.copy(alpha = 0.2f),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(text = value, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(text = label, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
        }
    }
}

@Composable
fun HRQuickActionItem(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(100.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = color
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
fun DepartmentCard(name: String, employeeCount: String, onLeave: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE8F0FE)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Business, contentDescription = null, tint = Color(0xFF2C64C6))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = employeeCount, color = Color.Gray, fontSize = 12.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = onLeave, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = "On Leave", color = Color.Gray, fontSize = 10.sp)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HRDashboardPreview() {
    LevTheme {
        // Mocking
    }
}
