package com.example.expensetracker.utils
import androidx.compose.ui.graphics.Color

fun categoryColor(category: String): Color {
    return when (category.lowercase()) {
        "salary" -> Color(0xFF4CAF50)      // Green
        "freelance" -> Color(0xFF81C784)   // Light Green
        "food" -> Color(0xFFFF7043)        // Orange
        "transport" -> Color(0xFF42A5F5)   // Blue
        "shopping" -> Color(0xFFAB47BC)    // Purple
        "rent" -> Color(0xFFEF5350)        // Red
        "entertainment" -> Color(0xFFFFCA28) // Yellow
        else -> Color(0xFF90A4AE)           // Default Grey
    }
}
