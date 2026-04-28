package com.example.expensetracker.model


data class UserSettings(
    val darkMode: Boolean = false,
    val currency: String = "INR",
    val incomeMin: Int = 0,
    val incomeMax: Int = 0
)
