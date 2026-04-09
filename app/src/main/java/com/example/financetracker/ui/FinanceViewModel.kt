package com.example.financetracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.financetracker.data.Transaction
import com.example.financetracker.data.TransactionRepository
import com.example.financetracker.presentation.state.TransactionUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FinanceViewModel @Inject constructor(private val repository: TransactionRepository) :
    ViewModel() {

    private val _uiState = MutableStateFlow<TransactionUiState>(TransactionUiState.Loading)
    val uiState: StateFlow<TransactionUiState> = _uiState

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            try {
                repository.getAllTransactions().collect { list ->
                    val income = list.filter { it.amount > 0 }.sumOf { it.amount }
                    val expense = list.filter { it.amount < 0 }.sumOf { it.amount }
                    val balance = list.sumOf { it.amount }

                    _uiState.value = TransactionUiState.Success(
                        transactions = list,
                        totalIncome = income,
                        totalExpense = expense,
                        totalBalance = balance
                    )
                }
            } catch (e: Exception) {
                _uiState.value = TransactionUiState.Error(e.message ?: "Something went wrong")
            }
        }
    }

    fun addTransaction(name: String, amount: Double, type: String, category: String) {
        viewModelScope.launch {
            val transaction = Transaction(
                name = name,
                amount = if (type == "Expense") -kotlin.math.abs(amount) else kotlin.math.abs(amount),
                type = type,
                category = category
            )
            repository.insertTransaction(transaction)
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }
}
