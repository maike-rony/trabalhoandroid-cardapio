package com.example.projetofinalcardapio.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.projetofinalcardapio.model.Expense
import com.example.projetofinalcardapio.model.Person
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CardapioViewModel : ViewModel() {
    private val _persons = MutableStateFlow<List<Person>>(emptyList())
    val persons: StateFlow<List<Person>> = _persons.asStateFlow()

    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()

    fun addPerson(name: String) {
        if (name.isNotBlank()) {
            _persons.update { it + Person(name = name.trim()) }
        }
    }

    fun addExpense(description: String, amount: Double, isShared: Boolean, payerId: String?) {
        val parsedAmount = if (amount.isNaN()) 0.0 else amount
        if (description.isNotBlank() && parsedAmount > 0.0) {
            _expenses.update {
                it + Expense(
                    description = description.trim(),
                    amount = parsedAmount,
                    isShared = isShared,
                    payerId = if (isShared) null else payerId
                )
            }
        }
    }

    fun calculateSplit(currentPersons: List<Person>, currentExpenses: List<Expense>): Map<Person, Double> {
        if (currentPersons.isEmpty()) return emptyMap()

        val result = mutableMapOf<Person, Double>()
        currentPersons.forEach { result[it] = 0.0 }

        val sharedExpenses = currentExpenses.filter { it.isShared }
        val specificExpenses = currentExpenses.filter { !it.isShared }

        if (sharedExpenses.isNotEmpty() && currentPersons.isNotEmpty()) {
            val totalShared = sharedExpenses.sumOf { it.amount }
            val perPersonShared = totalShared / currentPersons.size
            currentPersons.forEach { person ->
                result[person] = (result[person] ?: 0.0) + perPersonShared
            }
        }

        specificExpenses.forEach { expense ->
            expense.payerId?.let { pId ->
                val person = currentPersons.find { it.id == pId }
                if (person != null) {
                    result[person] = (result[person] ?: 0.0) + expense.amount
                }
            }
        }

        return result
    }
}
