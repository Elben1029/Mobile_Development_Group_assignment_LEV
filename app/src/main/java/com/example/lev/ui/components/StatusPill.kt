package com.example.lev.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun StatusPill(status: String) {

    val (backgroundColor, textColor) = when (status.lowercase()) {

        "approved" -> Color(0xFFE8F5E9) to Color(0xFF4CAF50)

        "pending" -> Color(0xFFFFF3E0) to Color(0xFFFF9800)

        "rejected" -> Color(0xFFFFEBEE) to Color(0xFFF44336)

        else -> Color(0xFFE0E0E0) to Color(0xFF757575)
    }

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = status.replaceFirstChar { it.uppercase() },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}