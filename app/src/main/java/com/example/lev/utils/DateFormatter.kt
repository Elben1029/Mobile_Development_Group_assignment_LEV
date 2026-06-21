package com.example.lev.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatter {

    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun formatRange(start: Long, end: Long): String {
        val startStr = formatDate(start)
        val endStr = formatDate(end)

        return "$startStr - $endStr"
    }
}