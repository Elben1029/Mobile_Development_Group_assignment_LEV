package com.example.lev.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.lev.viewmodel.LeaveViewModel
import com.example.lev.ui.components.LeaveHistoryCard
import com.example.lev.ui.components.LeavePieChart
import com.example.lev.utils.LeaveReportPdfGenerator
import com.example.lev.data.LeaveWithEmployee
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HRReportScreen(
    viewModel: LeaveViewModel,
    context: Context
) {
    val leaves by viewModel.getAllProcessedLeaves().collectAsState(initial = emptyList())
    HRReportContent(
        leaves = leaves,
        onExportPdf = {
            val approved = leaves.count { it.status == "Approved" }
            val rejected = leaves.count { it.status == "Rejected" }
            LeaveReportPdfGenerator.generatePdf(
                context = context,
                leaves = leaves,
                approved = approved,
                rejected = rejected
            )
        }
    )
}

@Composable
fun HRReportContent(
    leaves: List<LeaveWithEmployee>,
    onExportPdf: () -> Unit
) {
    val approved = leaves.count { it.status == "Approved" }
    val rejected = leaves.count { it.status == "Rejected" }

    fun formatDate(time: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date(time))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "HR Analytics Dashboard",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ---------------- PIE CHART ----------------
        LeavePieChart(
            approved = approved,
            rejected = rejected,
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ---------------- SUMMARY CARD ----------------
        Card {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Total Requests: ${leaves.size}")
                Text("Approved: $approved")
                Text("Rejected: $rejected")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ---------------- EXPORT PDF BUTTON ----------------
        Button(
            onClick = onExportPdf,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Export PDF Report")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Recent Requests",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        // ---------------- LIST ----------------
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(leaves) { leave ->
                LeaveHistoryCard(
                    leaveType = leave.leaveType,
                    dateRange = "${formatDate(leave.startDate)} - ${formatDate(leave.endDate)}",
                    duration = "${leave.totalDays} days",
                    status = leave.status,
                    managerComment = leave.managerComment
                )
            }
        }
    }
}
