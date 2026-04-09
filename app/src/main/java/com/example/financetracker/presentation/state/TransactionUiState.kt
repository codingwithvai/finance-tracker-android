package com.example.financetracker.presentation.state

import androidx.room.Transaction

sealed class TransactionUiState {

    object Loading : TransactionUiState()

    data class Success(
        val transactions: List<com.example.financetracker.data.Transaction>,
        val totalIncome: Double,
        val totalExpense: Double,
        val totalBalance: Double
    ) : TransactionUiState()

    data class Error(val message: String) : TransactionUiState()

}