package com.example.lev.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun EmployeeBottomNavigationBar(
    selected: String,
    onHomeClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = selected == "Home",
            onClick = onHomeClick,
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = selected == "Profile",
            onClick = onProfileClick,
            icon = { Icon(Icons.Default.Person, contentDescription = null) },
            label = { Text("Profile") }
        )
    }
}

@Composable
fun ManagerBottomNavigationBar(
    selected: String,
    unreadApprovalsCount: Int = 0,
    onHomeClick: () -> Unit,
    onApprovalsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = selected == "Home",
            onClick = onHomeClick,
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = selected == "Approvals",
            onClick = onApprovalsClick,
            icon = { 
                BadgedBox(badge = { if (unreadApprovalsCount > 0) Badge { Text(unreadApprovalsCount.toString()) } }) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null) 
                }
            },
            label = { Text("Approvals") }
        )
        NavigationBarItem(
            selected = selected == "Profile",
            onClick = onProfileClick,
            icon = { Icon(Icons.Default.Person, contentDescription = null) },
            label = { Text("Profile") }
        )
    }
}

@Composable
fun HRBottomNavigationBar(
    selected: String,
    unreadApprovalsCount: Int = 0,
    onDashboardClick: () -> Unit,
    onEmployeesClick: () -> Unit,
    onReportsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = selected == "Dashboard",
            onClick = onDashboardClick,
            icon = { Icon(Icons.Default.BarChart, contentDescription = null) },
            label = { Text("Dashboard") }
        )
        NavigationBarItem(
            selected = selected == "Employees",
            onClick = onEmployeesClick,
            icon = { 
                BadgedBox(badge = { if (unreadApprovalsCount > 0) Badge { Text(unreadApprovalsCount.toString()) } }) {
                    Icon(Icons.Default.PeopleOutline, contentDescription = null)
                }
            },
            label = { Text("Employees") }
        )
        NavigationBarItem(
            selected = selected == "Reports",
            onClick = onReportsClick,
            icon = { Icon(Icons.AutoMirrored.Filled.Article, contentDescription = null) },
            label = { Text("Reports") }
        )
        NavigationBarItem(
            selected = selected == "Profile",
            onClick = onProfileClick,
            icon = { Icon(Icons.Default.PersonOutline, contentDescription = null) },
            label = { Text("Profile") }
        )
    }
}
