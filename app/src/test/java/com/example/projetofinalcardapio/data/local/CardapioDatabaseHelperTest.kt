package com.example.projetofinalcardapio.data.local

import com.example.projetofinalcardapio.model.Expense
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class CardapioDatabaseHelperTest {
    private lateinit var helper: CardapioDatabaseHelper

    @Before
    fun setUp() {
        helper = CardapioDatabaseHelper(RuntimeEnvironment.getApplication())
        helper.clearAllData()
    }

    @After
    fun tearDown() {
        helper.clearAllData()
        helper.close()
    }

    @Test
    fun `person data can be inserted and read`() {
        helper.insertPerson("Ana")
        helper.insertPerson("Bruno")

        assertEquals(listOf("Ana", "Bruno"), helper.getAllTodasAsPessoas())
        assertEquals(listOf("Ana", "Bruno"), helper.getPessoasParaRatear().map { it.name })
        assertEquals("1", helper.getPessoasParaRatear().first().id)
    }

    @Test
    fun `duplicate person name is ignored in both tables`() {
        helper.insertPerson("Ana")
        helper.insertPerson("Ana")

        assertEquals(listOf("Ana"), helper.getAllTodasAsPessoas())
        assertEquals(listOf("Ana"), helper.getPessoasParaRatear().map { it.name })
    }

    @Test
    fun `person can be deleted by id`() {
        helper.insertPerson("Ana")
        helper.insertPerson("Bruno")
        val id = helper.getPessoasParaRatear().first().id

        helper.deletePerson(id)

        assertEquals(listOf("Bruno"), helper.getPessoasParaRatear().map { it.name })
        assertEquals(listOf("Ana", "Bruno"), helper.getAllTodasAsPessoas())
    }

    @Test
    fun `shared and specific expenses preserve their data`() {
        helper.insertExpense("Cafe", 12.5, true, "ignored")
        helper.insertExpense("Almoco", 30.0, false, "Ana")

        val expenses = helper.getAllExpenses()

        assertEquals(2, expenses.size)
        assertEquals(Expense("1", "Cafe", 12.5, true, "ignored"), expenses[0])
        assertEquals(Expense("2", "Almoco", 30.0, false, "Ana"), expenses[1])
    }

    @Test
    fun `blank payer is read as null and expense can be deleted`() {
        helper.insertExpense("Cafe", 12.5, true, null)
        val id = helper.getAllExpenses().single().id

        assertNull(helper.getAllExpenses().single().payerId)
        helper.deleteExpense(id)

        assertTrue(helper.getAllExpenses().isEmpty())
    }

    @Test
    fun `clear removes all data`() {
        helper.insertPerson("Ana")
        helper.insertExpense("Cafe", 12.5, true, null)

        helper.clearAllData()

        assertTrue(helper.getAllTodasAsPessoas().isEmpty())
        assertTrue(helper.getPessoasParaRatear().isEmpty())
        assertTrue(helper.getAllExpenses().isEmpty())
    }

    @Test
    fun `upgrade preserves existing data`() {
        helper.insertPerson("Ana")
        helper.insertExpense("Cafe", 12.5, true, null)

        helper.onUpgrade(helper.writableDatabase, 2, 3)

        assertEquals(listOf("Ana"), helper.getAllTodasAsPessoas())
        assertEquals(listOf("Ana"), helper.getPessoasParaRatear().map { it.name })
        assertEquals("Cafe", helper.getAllExpenses().single().description)
    }
}
