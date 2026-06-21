package com.example.lev.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onApplyClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onNotificationClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Lev - Leave Management System",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        // APPLY LEAVE
        Button(
            onClick = onApplyClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Apply Leave")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // LEAVE HISTORY
        Button(
            onClick = onHistoryClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Leave History")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 🔔 NOTIFICATIONS (NEW)
        Button(
            onClick = onNotificationClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Notifications")
        }
    }
}