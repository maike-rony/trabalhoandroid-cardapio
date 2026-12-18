package com.example.projetofinalcardapio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ModelTest {
    @Test
    fun `person uses supplied values`() {
        val person = Person(id = "1", name = "Ana")

        assertEquals("1", person.id)
        assertEquals("Ana", person.name)
    }

    @Test
    fun `person generates an id when omitted`() {
        val person = Person(name = "Ana")

        assertNotEquals("", person.id)
        assertEquals("Ana", person.name)
    }

    @Test
    fun `expense uses supplied values`() {
        val expense = Expense("1", "Cafe", 12.5, false, "Ana")

        assertEquals("1", expense.id)
        assertEquals("Cafe", expense.description)
        assertEquals(12.5, expense.amount, 0.0)
        assertEquals(false, expense.isShared)
        assertEquals("Ana", expense.payerId)
    }

    @Test
    fun `expense generates an id when omitted`() {
        val expense = Expense(description = "Cafe", amount = 12.5, isShared = true, payerId = null)

        assertNotEquals("", expense.id)
        assertEquals(null, expense.payerId)
    }
}
