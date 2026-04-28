package com.example.expensetracker

import com.google.firebase.Timestamp

data class Transaction(
    val title: String = "",
    val amount: Int = 0,
    val category: String = "",   // ✅ FIXED
    val type: String = "",       // "income" or "expense"
    val timestamp: Timestamp? = null
)
