package com.example.gastofacil.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gastofacil.model.Expense
import com.example.gastofacil.repository.ExpenseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExpenseViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = ExpenseRepository(app.applicationContext)

    // READ: lista de gastos desde DataStore
    val expenses: StateFlow<List<Expense>> =
        repo.expensesFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // CREATE: agregar gasto
    fun addExpense(amount: Double, category: String, description: String, date: String) {
        viewModelScope.launch {
            val current = expenses.value
            val newId = (current.maxOfOrNull { it.id } ?: 0) + 1

            val updated = current + Expense(
                id = newId,
                amount = amount,
                category = category,
                description = description,
                date = date
            )

            repo.saveExpenses(updated)
        }
    }

    // DELETE
    fun deleteExpense(id: Int) {
        viewModelScope.launch {
            val updated = expenses.value.filterNot { it.id == id }
            repo.saveExpenses(updated)
        }
    }

    // UPDATE
    fun updateExpense(updatedExpense: Expense) {
        viewModelScope.launch {
            val updated = expenses.value.map {
                if (it.id == updatedExpense.id) updatedExpense else it
            }
            repo.saveExpenses(updated)
        }
    }
}