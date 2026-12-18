package com.example.projetofinalcardapio.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projetofinalcardapio.ui.viewmodel.CardapioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseScreen(
    viewModel: CardapioViewModel,
    onBack: () -> Unit
) {
    val persons by viewModel.persons.collectAsState()
    val expenses by viewModel.expenses.collectAsState()

    var description by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var isShared by remember { mutableStateOf(true) }
    var selectedPayerId by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lançar Despesas") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Voltar")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descrição da Despesa") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Valor (R$)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = isShared,
                    onCheckedChange = { isShared = it }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Despesa Compartilhada")
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (!isShared) {
                val selectedPersonName = persons.find { it.id == selectedPayerId }?.name ?: "Selecione quem paga"
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentSize(Alignment.TopStart)
                ) {
                    OutlinedButton(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Quem Paga: $selectedPersonName")
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        persons.forEach { person ->
                            DropdownMenuItem(
                                text = { Text(person.name) },
                                onClick = {
                                    selectedPayerId = person.id
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(
                onClick = {
                    val parsedAmount = amount.toDoubleOrNull() ?: 0.0
                    if (description.isNotBlank() && parsedAmount > 0.0) {
                        viewModel.addExpense(
                            description = description,
                            amount = parsedAmount,
                            isShared = isShared,
                            payerId = if (isShared) null else selectedPayerId
                        )
                        description = ""
                        amount = ""
                        isShared = true
                        selectedPayerId = null
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Adicionar Despesa")
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Despesas Lançadas:", fontSize = 18.sp)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(expenses) { expense ->
                    val payerName = persons.find { it.id == expense.payerId }?.name ?: "Todos"
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "Descrição: ${expense.description}", fontSize = 16.sp)
                            Text(text = "Valor: R$ ${expense.amount}", fontSize = 14.sp)
                            Text(text = if (expense.isShared) "Tipo: Compartilhada" else "Tipo: Específica (Pago por: $payerName)", fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}
