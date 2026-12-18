package com.example.projetofinalcardapio.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.projetofinalcardapio.data.local.CardapioDatabaseHelper
import com.example.projetofinalcardapio.model.Expense
import com.example.projetofinalcardapio.model.Person
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CardapioViewModel(application: Application) : AndroidViewModel(application) {
    private val dbHelper = CardapioDatabaseHelper(application)

    private val _persons = MutableStateFlow<List<Person>>(dbHelper.getPessoasParaRatear())
    val persons: StateFlow<List<Person>> = _persons.asStateFlow()

    private val _todasAsPessoas = MutableStateFlow<List<String>>(dbHelper.getAllTodasAsPessoas())
    val todasAsPessoas: StateFlow<List<String>> = _todasAsPessoas.asStateFlow()

    private val _expenses = MutableStateFlow<List<Expense>>(dbHelper.getAllExpenses())
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()

    fun addPerson(name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotBlank()) {
            dbHelper.insertPerson(trimmed)
            _persons.value = dbHelper.getPessoasParaRatear()
            _todasAsPessoas.value = dbHelper.getAllTodasAsPessoas()
        }
    }

    fun deletePerson(id: String) {
        dbHelper.deletePerson(id)
        _persons.value = dbHelper.getPessoasParaRatear()
    }

    fun addExpense(description: String, amount: Double, isShared: Boolean, payerName: String?) {
        val parsedAmount = if (amount.isNaN()) 0.0 else amount
        if (description.isNotBlank() && parsedAmount > 0.0) {
            dbHelper.insertExpense(
                description = description.trim(),
                amount = parsedAmount,
                isShared = isShared,
                payerName = if (isShared) null else payerName
            )
            _expenses.value = dbHelper.getAllExpenses()
        }
    }

    fun deleteExpense(id: String) {
        dbHelper.deleteExpense(id)
        _expenses.value = dbHelper.getAllExpenses()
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
            expense.payerId?.let { payerName ->
                val person = currentPersons.find { it.name == payerName }
                if (person != null) {
                    result[person] = (result[person] ?: 0.0) + expense.amount
                }
            }
        }

        return result
    }
}
