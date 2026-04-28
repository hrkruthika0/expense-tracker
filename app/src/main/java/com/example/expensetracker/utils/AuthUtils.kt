package com.example.expensetracker.utils

import androidx.compose.ui.graphics.Color

fun randomColor(): Color {
    val colors = listOf(
        Color(0xFFEF5350),
        Color(0xFFAB47BC),
        Color(0xFF42A5F5),
        Color(0xFF26A69A),
        Color(0xFFFFA726)
    )
    return colors.random()
}
