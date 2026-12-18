package com.example.projetofinalcardapio.ui.viewmodel

import android.app.Application
import com.example.projetofinalcardapio.model.Expense
import com.example.projetofinalcardapio.model.Person
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class CardapioViewModelTest {
    private lateinit var application: Application
    private lateinit var viewModel: CardapioViewModel

    @Before
    fun setUp() {
        application = RuntimeEnvironment.getApplication()
        viewModel = CardapioViewModel(application)
        viewModel.clearData()
    }

    @After
    fun tearDown() {
        viewModel.clearData()
    }

    @Test
    fun `person operations trim valid names and ignore blank names`() {
        viewModel.addPerson("  Ana  ")
        viewModel.addPerson("   ")
        viewModel.addPerson("ana")

        assertEquals(listOf("Ana"), viewModel.persons.value.map { it.name })
        assertEquals(listOf("Ana"), viewModel.todasAsPessoas.value)

        assertTrue(viewModel.deletePerson(viewModel.persons.value.single().id))

        assertTrue(viewModel.persons.value.isEmpty())
    }

    @Test
    fun `expense operations validate and normalize values`() {
        viewModel.addPerson("Ana")
        viewModel.addExpense("Cafe", 12.5, true, "Ana")
        viewModel.addExpense("  Almoco  ", 30.0, false, "Ana")
        viewModel.addExpense("", 10.0, true, null)
        viewModel.addExpense("Invalida", 0.0, true, null)
        viewModel.addExpense("NaN", Double.NaN, true, null)
        viewModel.addExpense("Infinita", Double.POSITIVE_INFINITY, true, null)
        viewModel.addExpense("Sem pagador", 10.0, false, null)
        viewModel.addExpense("Pagador inexistente", 10.0, false, "Bruno")

        assertEquals(2, viewModel.expenses.value.size)
        assertEquals("Cafe", viewModel.expenses.value[0].description)
        assertEquals(null, viewModel.expenses.value[0].payerId)
        assertEquals("Almoco", viewModel.expenses.value[1].description)
        assertEquals("Ana", viewModel.expenses.value[1].payerId)

        viewModel.deleteExpense(viewModel.expenses.value.first().id)
        assertEquals(1, viewModel.expenses.value.size)
    }

    @Test
    fun `expense cannot be added when no person is registered`() {
        viewModel.addExpense("Cafe", 12.5, true, null)

        assertTrue(viewModel.expenses.value.isEmpty())
    }

    @Test
    fun `person with a specific expense cannot be deleted`() {
        viewModel.addPerson("Ana")
        viewModel.addExpense("Almoco", 20.0, false, "Ana")

        assertTrue(!viewModel.deletePerson(viewModel.persons.value.single().id))
        assertEquals(listOf("Ana"), viewModel.persons.value.map { it.name })
    }

    @Test
    fun `clear data resets every state flow`() {
        viewModel.addPerson("Ana")
        viewModel.addExpense("Cafe", 12.5, true, null)

        viewModel.clearData()

        assertTrue(viewModel.persons.value.isEmpty())
        assertTrue(viewModel.todasAsPessoas.value.isEmpty())
        assertTrue(viewModel.expenses.value.isEmpty())
    }

    @Test
    fun `split calculation returns empty for no persons`() {
        assertTrue(viewModel.calculateDetailedSplit(emptyList(), emptyList()).isEmpty())
    }

    @Test
    fun `split calculation distributes shared and specific expenses`() {
        val ana = Person("1", "Ana")
        val bruno = Person("2", "Bruno")
        val shared = Expense("1", "Cafe", 30.0, true, null)
        val anaSpecific = Expense("2", "Almoco", 20.0, false, "Ana")
        val brunoSpecific = Expense("3", "Jantar", 10.0, false, "Bruno")

        val result = viewModel.calculateDetailedSplit(
            listOf(ana, bruno),
            listOf(shared, anaSpecific, brunoSpecific)
        )

        assertEquals(2, result.size)
        assertEquals(35.0, result[0].totalAmount, 0.0)
        assertEquals(25.0, result[1].totalAmount, 0.0)
        assertEquals(15.0, result[0].sharedAmount, 0.0)
        assertEquals(listOf(shared), result[0].sharedExpenses)
        assertEquals(listOf(anaSpecific), result[0].specificExpenses)
        assertEquals(listOf(brunoSpecific), result[1].specificExpenses)
    }

    @Test
    fun `split calculation supports one person with only shared expenses`() {
        val person = Person("1", "Ana")
        val expense = Expense("1", "Cafe", 100.0, true, null)

        val result = viewModel.calculateDetailedSplit(listOf(person), listOf(expense))

        assertEquals(100.0, result.single().totalAmount, 0.0)
        assertEquals(100.0, result.single().sharedAmount, 0.0)
        assertTrue(result.single().specificExpenses.isEmpty())
    }

    @Test
    fun `split calculation supports only specific expenses`() {
        val ana = Person("1", "Ana")
        val bruno = Person("2", "Bruno")
        val expense = Expense("1", "Almoco", 40.0, false, "Ana")

        val result = viewModel.calculateDetailedSplit(listOf(ana, bruno), listOf(expense))

        assertEquals(40.0, result[0].totalAmount, 0.0)
        assertEquals(0.0, result[0].sharedAmount, 0.0)
        assertEquals(0.0, result[1].totalAmount, 0.0)
    }

    @Test
    fun `split calculation conserves total with three people`() {
        val people = listOf(Person("1", "Ana"), Person("2", "Bruno"), Person("3", "Clara"))
        val expenses = listOf(Expense("1", "Cafe", 100.0, true, null))

        val result = viewModel.calculateDetailedSplit(people, expenses)

        assertEquals(100.0, result.sumOf { it.totalAmount }, 0.000001)
        result.forEach { assertEquals(100.0 / 3.0, it.sharedAmount, 0.000001) }
    }
}
