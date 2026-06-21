package com.example.lev.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import com.example.lev.data.SessionManager
import com.example.lev.viewmodel.AuthViewModel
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
import com.example.lev.ui.components.EmployeeBottomNavigationBar
import com.example.lev.ui.components.HRBottomNavigationBar
import com.example.lev.ui.components.ManagerBottomNavigationBar
import com.example.lev.ui.theme.LevTheme

@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel,
    leaveViewModel: com.example.lev.viewmodel.LeaveViewModel,
    onLogout: () -> Unit,
    onHomeClick: () -> Unit,
    onLeaveClick: () -> Unit,
    onApprovalsClick: () -> Unit,
    onDashboardClick: () -> Unit,
    onEmployeesClick: () -> Unit,
    onReportsClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onChangePasswordClick: () -> Unit,
    onNotificationPreferencesClick: () -> Unit
) {
    val currentUserId = SessionManager.currentUserId
    val user by authViewModel.getUserByIdFlow(currentUserId).collectAsState(initial = null)
    val unreadCount by leaveViewModel.getUnreadNotificationCount(currentUserId).collectAsState(initial = 0)

    user?.let {
        ProfileScreenContent(
            userName = it.name,
            department = it.department,
            role = it.role,
            employeeId = it.employeeDisplayId,
            email = it.email,
            phone = it.phoneNumber,
            profilePictureUri = it.profilePictureUri,
            unreadCount = unreadCount,
            onLogout = onLogout,
            onHomeClick = onHomeClick,
            onLeaveClick = onLeaveClick,
            onApprovalsClick = onApprovalsClick,
            onDashboardClick = onDashboardClick,
            onEmployeesClick = onEmployeesClick,
            onReportsClick = onReportsClick,
            onNotificationClick = onNotificationClick,
            onEditProfileClick = onEditProfileClick,
            onChangePasswordClick = onChangePasswordClick,
            onNotificationPreferencesClick = onNotificationPreferencesClick
        )
    } ?: run {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreenContent(
    userName: String,
    department: String,
    role: String,
    employeeId: String,
    email: String,
    phone: String,
    profilePictureUri: String? = null,
    unreadCount: Int = 0,
    onLogout: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onLeaveClick: () -> Unit = {},
    onApprovalsClick: () -> Unit = {},
    onDashboardClick: () -> Unit = {},
    onEmployeesClick: () -> Unit = {},
    onReportsClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onEditProfileClick: () -> Unit = {},
    onChangePasswordClick: () -> Unit = {},
    onNotificationPreferencesClick: () -> Unit = {}
) {
    Scaffold(
        bottomBar = {
            when (role) {
                "Manager" -> {
                    ManagerBottomNavigationBar(
                        selected = "Profile",
                        onHomeClick = onHomeClick,
                        onApprovalsClick = onApprovalsClick,
                        onProfileClick = { /* Already here */ }
                    )
                }
                "HR" -> {
                    HRBottomNavigationBar(
                        selected = "Profile",
                        onDashboardClick = onDashboardClick,
                        onEmployeesClick = onEmployeesClick,
                        onReportsClick = onReportsClick,
                        onProfileClick = { /* Already here */ }
                    )
                }
                else -> {
                    EmployeeBottomNavigationBar(
                        selected = "Profile",
                        onHomeClick = onHomeClick,
                        onProfileClick = { /* Already here */ }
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
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Profile", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onNotificationClick) {
                    BadgedBox(badge = { 
                        if (unreadCount > 0) {
                            Badge { Text(unreadCount.toString()) } 
                        }
                    }) {
                        Icon(Icons.Default.Notifications, contentDescription = null)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Profile Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF2C64C6))
                    .padding(24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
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
                            Text(
                                text = userName.split(" ").filter { it.isNotEmpty() }.map { it.take(1) }.joinToString(""),
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = userName, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = role,
                                color = Color.White,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Personal Information
            SectionTitle(title = "Personal Information")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color.White
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    InfoItem(icon = Icons.Default.Badge, label = "Employee ID", value = employeeId)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFF1F1F1))
                    InfoItem(icon = Icons.Default.Email, label = "Email", value = email)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFF1F1F1))
                    InfoItem(icon = Icons.Default.Phone, label = "Phone", value = phone)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFF1F1F1))
                    InfoItem(icon = Icons.Default.Business, label = "Department", value = department)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Account Settings
            SectionTitle(title = "Account Settings")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color.White
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingItem(icon = Icons.Default.Person, label = "Edit Profile", onClick = onEditProfileClick)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFF1F1F1))
                    SettingItem(icon = Icons.Default.Lock, label = "Change Password", onClick = onChangePasswordClick)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFF1F1F1))
                    SettingItem(icon = Icons.Default.Notifications, label = "Notification Preferences", onClick = onNotificationPreferencesClick)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA4335))
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Logout", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        modifier = Modifier.padding(bottom = 12.dp)
    )
}

@Composable
fun InfoItem(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFE8F0FE)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Color(0xFF2C64C6), modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, color = Color.Gray, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(text = value, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
fun SettingItem(icon: ImageVector, label: String, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFE8F0FE)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Color(0xFF2C64C6), modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(16.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    LevTheme {
        ProfileScreenContent(
            userName = "John Lim",
            department = "IT Department",
            role = "Manager",
            employeeId = "EMP-2026-0133",
            email = "john.lim@company.com",
            phone = "+60 12-678 9012"
        )
    }
}
