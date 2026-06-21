package com.example.lev.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.lev.data.LeaveWithEmployee
import com.example.lev.ui.theme.LevTheme
import com.example.lev.viewmodel.LeaveViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamCalendarScreen(
    viewModel: LeaveViewModel,
    department: String,
    onBackClick: () -> Unit
) {
    val leaves by viewModel.getApprovedLeavesWithEmployeeByDepartment(department).collectAsState(initial = emptyList())
    
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val today = Calendar.getInstance()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Team Calendar", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color(0xFF2C64C6))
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
            // Calendar Header placeholder
            Surface(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF2C64C6)
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(today.time), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(text = department, color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                }
            }

            Text(
                text = "Upcoming Team Leaves",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )

            if (leaves.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No upcoming team leaves", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(leaves) { leave ->
                        TeamLeaveCard(leave, sdf)
                    }
                }
            }
        }
    }
}

@Composable
fun TeamLeaveCard(leave: LeaveWithEmployee, sdf: SimpleDateFormat) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
                    Text(text = initials, color = Color(0xFF2C64C6), fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = leave.employeeName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = leave.leaveType, color = Color(0xFF2C64C6), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(text = "${sdf.format(Date(leave.startDate))} - ${sdf.format(Date(leave.endDate))}", color = Color.Gray, fontSize = 12.sp)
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
