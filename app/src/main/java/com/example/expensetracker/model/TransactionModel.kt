package com.example.expensetracker.model

data class TransactionModel(
    val amount: Long = 0L,
    val type: String = "",
    val title: String = "",
    val timestamp: Long = 0L
)
