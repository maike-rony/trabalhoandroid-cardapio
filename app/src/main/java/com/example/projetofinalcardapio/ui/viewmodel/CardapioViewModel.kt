package com.example.projetofinalcardapio.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.projetofinalcardapio.data.local.CardapioDatabaseHelper
import com.example.projetofinalcardapio.model.Expense
import com.example.projetofinalcardapio.model.Person
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PersonSplitDetail(
    val person: Person,
    val totalAmount: Double,
    val sharedAmount: Double,
    val sharedExpenses: List<Expense>,
    val specificExpenses: List<Expense>
)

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
        val alreadyRegistered = _persons.value.any { it.name.equals(trimmed, ignoreCase = true) }
        if (trimmed.isNotBlank() && !alreadyRegistered) {
            dbHelper.insertPerson(trimmed)
            _persons.value = dbHelper.getPessoasParaRatear()
            _todasAsPessoas.value = dbHelper.getAllTodasAsPessoas()
        }
    }

    fun deletePerson(id: String): Boolean {
        val person = _persons.value.firstOrNull { it.id == id } ?: return false
        val hasSpecificExpenses = _expenses.value.any { !it.isShared && it.payerId == person.name }
        if (hasSpecificExpenses) return false

        dbHelper.deletePerson(id)
        _persons.value = dbHelper.getPessoasParaRatear()
        return true
    }

    fun addExpense(description: String, amount: Double, isShared: Boolean, payerName: String?) {
        val parsedAmount = if (amount.isFinite()) amount else 0.0
        val validPayer = isShared || persons.value.any { it.name == payerName }
        if (persons.value.isNotEmpty() && description.isNotBlank() && parsedAmount > 0.0 && validPayer) {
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

    fun clearData() {
        dbHelper.clearAllData()
        _persons.value = dbHelper.getPessoasParaRatear()
        _todasAsPessoas.value = dbHelper.getAllTodasAsPessoas()
        _expenses.value = dbHelper.getAllExpenses()
    }

    fun calculateDetailedSplit(currentPersons: List<Person>, currentExpenses: List<Expense>): List<PersonSplitDetail> {
        if (currentPersons.isEmpty()) return emptyList()

        val sharedExpenses = currentExpenses.filter { it.isShared }
        val specificExpenses = currentExpenses.filter { !it.isShared }

        val totalShared = sharedExpenses.sumOf { it.amount }
        val perPersonShared = totalShared / currentPersons.size

        return currentPersons.map { person ->
            val personSpecifics = specificExpenses.filter { it.payerId == person.name }
            val specificTotal = personSpecifics.sumOf { it.amount }
            val total = perPersonShared + specificTotal

            PersonSplitDetail(
                person = person,
                totalAmount = total,
                sharedAmount = perPersonShared,
                sharedExpenses = sharedExpenses,
                specificExpenses = personSpecifics
            )
        }
    }

    override fun onCleared() {
        dbHelper.close()
        super.onCleared()
    }
}
