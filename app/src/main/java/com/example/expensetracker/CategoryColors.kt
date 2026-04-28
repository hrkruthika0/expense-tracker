package com.example.expensetracker

import androidx.compose.ui.graphics.Color

fun fixedCategoryColor(title: String): Color {
    return when (title.lowercase()) {
        "salary" -> Color(0xFF66BB6A)
        "freelance" -> Color(0xFF42A5F5)
        "food" -> Color(0xFFFFA726)
        "transport" -> Color(0xFFEF5350)
        else -> Color.Gray
    }
}
