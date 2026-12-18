package com.example.projetofinalcardapio.model

data class Person(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String
)
