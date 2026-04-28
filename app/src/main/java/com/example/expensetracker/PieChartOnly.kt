package com.example.expensetracker


import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PieChartOnly(data: List<PieChartData>) {

    val total = data.sumOf { it.value.toDouble() }.toFloat()
    if (total == 0f) return

    Canvas(modifier = Modifier.size(140.dp)) {
        var startAngle = -90f

        data.forEach { item ->
            val sweepAngle = (item.value / total) * 360f

            drawArc(
                color = item.color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = true
            )

            startAngle += sweepAngle
        }
    }
}
