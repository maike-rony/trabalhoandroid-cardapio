package com.example.projetofinalcardapio.model

data class Expense(
    val id: String = java.util.UUID.randomUUID().toString(),
    val description: String,
    val amount: Double,
    val isShared: Boolean,
    val payerId: String?
)
