package com.example.lev.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lev.viewmodel.LeaveViewModel
import com.example.lev.ui.components.LeaveHistoryCard
import com.example.lev.utils.DateFormatter

@Composable
fun LeaveHistoryScreen(
    viewModel: LeaveViewModel,
    employeeId: Int,
    onBackClick: () -> Unit = {},
    onLeaveClick: (com.example.lev.data.LeaveApplication) -> Unit = {}
) {
    val leaveList by viewModel.getLeaveHistory(employeeId).collectAsState(initial = emptyList())

    LeaveHistoryContent(
        leaveList = leaveList,
        onBackClick = onBackClick,
        onLeaveClick = onLeaveClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaveHistoryContent(
    leaveList: List<com.example.lev.data.LeaveApplication>,
    onBackClick: () -> Unit = {},
    onLeaveClick: (com.example.lev.data.LeaveApplication) -> Unit = {}
) {
    val focusManager = LocalFocusManager.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }

    val filters = listOf("All", "Pending", "Approved", "Rejected")

    val filteredList = leaveList.filter {
        (selectedFilter == "All" || it.status == selectedFilter) &&
                (it.reason.contains(searchQuery, ignoreCase = true) || it.leaveType.contains(searchQuery, ignoreCase = true))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Leave History", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF2C64C6))
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FA))
        ) {

            // 🔍 SEARCH BAR
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                placeholder = { Text("Search leave requests...", color = Color.LightGray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                singleLine = true,
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = Color(0xFFF1F1F1)
                )
            )

            // 🔘 FILTER CHIPS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                filters.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF2C64C6),
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = Color.Gray
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedFilter == filter,
                            borderColor = Color(0xFFF1F1F1),
                            selectedBorderColor = Color(0xFF2C64C6)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 📄 CONTENT
            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "No leave records found", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredList) { leave ->
                        Box(modifier = Modifier.clickable { onLeaveClick(leave) }) {
                            LeaveHistoryCard(
                                leaveType = leave.leaveType,
                                dateRange = DateFormatter.formatRange(leave.startDate, leave.endDate),
                                duration = "${leave.totalDays} days",
                                status = leave.status,
                                managerComment = leave.managerComment
                            )
                        }
                    }
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun LeaveHistoryPreview() {
    com.example.lev.ui.theme.LevTheme {
        LeaveHistoryContent(leaveList = emptyList())
    }
}
