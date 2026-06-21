package com.example.lev.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lev.ui.theme.LevTheme
import kotlinx.coroutines.delay

import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun WelcomeScreen(onTimeout: () -> Unit) {
    
    // Splash screen effect
    LaunchedEffect(Unit) {
        delay(2000)
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF2C64C6)), // The primary blue from the image
        contentAlignment = Alignment.Center
    ) {
        // Abstract shapes to match image 1
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Circle at top left
            drawCircle(
                color = Color.White.copy(alpha = 0.1f),
                radius = 100.dp.toPx(),
                center = Offset(50.dp.toPx(), 100.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )
            
            // Smaller circle near it
            drawCircle(
                color = Color.White.copy(alpha = 0.1f),
                radius = 40.dp.toPx(),
                center = Offset(130.dp.toPx(), 150.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )
        }
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(100.dp),
                shape = RoundedCornerShape(20.dp),
                color = Color.White
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "LEV",
                        color = Color(0xFF2C64C6),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Leave Management System",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
        
        // Bottom dots/indicator if any
        Column(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
             Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                 Box(modifier = Modifier.size(6.dp).background(Color.White.copy(alpha = 0.3f), RoundedCornerShape(3.dp)))
                 Box(modifier = Modifier.size(6.dp).background(Color.White, RoundedCornerShape(3.dp)))
                 Box(modifier = Modifier.size(6.dp).background(Color.White.copy(alpha = 0.3f), RoundedCornerShape(3.dp)))
             }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WelcomeScreenPreview() {
    LevTheme {
        WelcomeScreen(onTimeout = {})
    }
}
