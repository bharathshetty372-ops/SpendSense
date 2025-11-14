package com.example.spendsense.models

data class Transaction(
    val id: String,
    val title: String,
    val amount: Float,     // ← FIXED (was Double)
    val category: String,
    val date: String
)
