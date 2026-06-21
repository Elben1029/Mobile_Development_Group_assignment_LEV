package com.example.lev.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lev.ui.components.HRBottomNavigationBar
import com.example.lev.ui.components.MultiCategoryPieChart
import com.example.lev.ui.components.LeaveHistoryCard
import com.example.lev.ui.theme.LevTheme
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HRReportsScreen(
    leaveViewModel: com.example.lev.viewmodel.LeaveViewModel,
    onBackClick: () -> Unit,
    onFilterClick: () -> Unit,
    onDashboardClick: () -> Unit,
    onEmployeesClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val leaves by leaveViewModel.getAllProcessedLeaves().collectAsState(initial = emptyList())
    
    val totalLeaves = leaves.size
    val approvedCount = leaves.count { it.status == "Approved" }
    val rejectedCount = leaves.count { it.status == "Rejected" }
    val approvalRate = if (totalLeaves > 0) (approvedCount * 100 / totalLeaves) else 0

    val leaveTypeCounts = leaves.groupBy { it.leaveType }.mapValues { it.value.size.toFloat() }
    val mostCommon = leaveTypeCounts.maxByOrNull { it.value }?.key ?: "N/A"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reports & Analytics", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color(0xFF2C64C6))
                    }
                },
                actions = {
                    IconButton(onClick = onFilterClick) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filter & Generate", tint = Color(0xFF2C64C6))
                    }
                }
            )
        },
        bottomBar = { 
            HRBottomNavigationBar(
                selected = "Reports",
                onDashboardClick = onDashboardClick,
                onEmployeesClick = onEmployeesClick,
                onReportsClick = { /* Already here */ },
                onProfileClick = onProfileClick
            ) 
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FA))
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Stats Grid
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HRReportStatCard(label = "Total Leaves", value = totalLeaves.toString(), icon = Icons.Default.CalendarToday, color = Color(0xFF4285F4), modifier = Modifier.weight(1f))
                    HRReportStatCard(label = "Rejected", value = rejectedCount.toString(), icon = Icons.Default.Cancel, color = Color(0xFFEA4335), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HRReportStatCard(label = "Approval Rate", value = "$approvalRate%", icon = Icons.Default.Group, color = Color(0xFF9333EA), modifier = Modifier.weight(1f))
                    HRReportStatCard(label = "Most Common", value = mostCommon, icon = Icons.Default.Schedule, color = Color(0xFFFF9800), modifier = Modifier.weight(1f))
                }
            }

            // Leave Type Distribution
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(text = "Leave Type Distribution", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(24.dp))
                    if (leaveTypeCounts.isNotEmpty()) {
                        MultiCategoryPieChart(
                            data = leaveTypeCounts,
                            colors = listOf("#4285F4", "#34A853", "#FBBC05", "#EA4335", "#9333EA"),
                            modifier = Modifier.fillMaxWidth().height(200.dp)
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            Text("No data available", color = Color.Gray)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    // Legend
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val chunks = leaveTypeCounts.entries.chunked(2)
                        chunks.forEach { rowItems ->
                            Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                                rowItems.forEach { entry ->
                                    LegendItem(label = entry.key, value = entry.value.toInt().toString(), color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }

            // Monthly Trend
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(text = "Monthly Leave Trend", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    val monthlyLeaves = leaves.groupBy { 
                        val cal = Calendar.getInstance()
                        cal.timeInMillis = it.startDate
                        SimpleDateFormat("MMM", Locale.getDefault()).format(cal.time)
                    }.mapValues { it.value.size }
                    
                    if (monthlyLeaves.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            monthlyLeaves.forEach { (month, count) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = month, color = Color.Gray, fontSize = 14.sp)
                                    LinearProgressIndicator(
                                        progress = { count.toFloat() / (leaves.size.coerceAtLeast(1)) },
                                        modifier = Modifier.weight(1f).padding(horizontal = 16.dp).height(8.dp).clip(RoundedCornerShape(4.dp)),
                                        color = Color(0xFF2C64C6),
                                        trackColor = Color(0xFFF1F1F1)
                                    )
                                    Text(text = count.toString(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                            Text("No data available", color = Color.LightGray)
                        }
                    }
                }
            }

            // Recent Processed Requests
            Text(text = "Recent Processed Requests", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (leaves.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        Text("No processed requests yet", color = Color.Gray)
                    }
                } else {
                    leaves.take(10).forEach { leave ->
                        LeaveHistoryCard(
                            leaveType = leave.leaveType,
                            dateRange = "${SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(leave.startDate))} - ${SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(leave.endDate))}",
                            duration = "${leave.totalDays} days",
                            status = leave.status,
                            managerComment = leave.managerComment
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun HRReportStatCard(label: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = color,
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = value, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(text = label, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
        }
    }
}

@Composable
fun LegendItem(label: String, value: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = "$label: $value", color = Color.Gray, fontSize = 12.sp)
    }
}

@Preview(showBackground = true)
@Composable
fun HRReportsPreview() {
    LevTheme {
        // Mocking
    }
}
