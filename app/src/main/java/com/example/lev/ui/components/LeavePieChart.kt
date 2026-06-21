package com.example.lev.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry

@Composable
fun LeavePieChart(
    approved: Int,
    rejected: Int,
    modifier: Modifier = Modifier
) {
    MultiCategoryPieChart(
        data = mapOf(
            "Approved" to approved.toFloat(),
            "Rejected" to rejected.toFloat()
        ),
        colors = listOf("#4CAF50", "#F44336"),
        modifier = modifier
    )
}

@Composable
fun MultiCategoryPieChart(
    data: Map<String, Float>,
    colors: List<String>,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            PieChart(context).apply {
                description.isEnabled = false
                isDrawHoleEnabled = true
                holeRadius = 70f // Donut style
                transparentCircleRadius = 75f
                setUsePercentValues(true)
                setDrawEntryLabels(false)
                legend.isEnabled = false // Custom legend in UI
                setHoleColor(AndroidColor.TRANSPARENT)
            }
        },
        update = { chart ->
            val entries = data.map { (label, value) ->
                PieEntry(value, label)
            }

            val dataSet = PieDataSet(entries, "").apply {
                this.colors = colors.map { AndroidColor.parseColor(it) }
                valueTextSize = 0f // Hide values on chart as per prototype
                sliceSpace = 3f
            }

            chart.data = PieData(dataSet)
            chart.invalidate()
        }
    )
}
