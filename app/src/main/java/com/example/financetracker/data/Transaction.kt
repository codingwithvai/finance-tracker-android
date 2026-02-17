package com.example.financetracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a single financial transaction.
 */
@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val amount: Double,
    val type: String, // "Income" or "Expense"
    val category: String,
    val date: Long = System.currentTimeMillis()
)
