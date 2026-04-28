package com.example.expensetracker.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.content.MediaType.Companion.Text
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AnimatedDonutChart(
    values: List<Float>,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    centerText: String,
    centerSubText: String
) {
    val total = values.sum().takeIf { it > 0 } ?: 1f
    val animatedProgress = remember { Animatable(0f) }

    LaunchedEffect(values) {
        animatedProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(900)
        )
    }

    Box(
        modifier = modifier.size(220.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            var startAngle = -90f

            values.forEachIndexed { index, value ->
                val sweepAngle =
                    (value / total) * 360f * animatedProgress.value

                drawArc(
                    color = colors[index % colors.size],
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    style = Stroke(
                        width = 38.dp.toPx(),
                        cap = StrokeCap.Round
                    ),
                    size = Size(size.width, size.height),
                    topLeft = Offset.Zero
                )

                startAngle += sweepAngle
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = centerSubText,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}
