package com.example.expensetracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun DonutChart(
    values: List<Float>,
    colors: List<Color>,
    size: Dp = 180.dp,
    thickness: Dp = 26.dp
) {
    val total = values.sum()
    if (total == 0f) return

    Canvas(modifier = Modifier.size(size)) {

        var startAngle = -90f

        values.forEachIndexed { index, value ->
            val sweep = (value / total) * 360f

            drawArc(
                color = colors[index % colors.size],
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                style = Stroke(thickness.toPx())
            )

            startAngle += sweep
        }
    }
}
