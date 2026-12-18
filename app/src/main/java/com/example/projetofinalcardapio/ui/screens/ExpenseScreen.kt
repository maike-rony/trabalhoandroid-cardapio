package com.example.projetofinalcardapio.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projetofinalcardapio.R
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
    var selectedPayerName by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }

    val promptSelectPayer = stringResource(R.string.prompt_select_payer)
    val labelPayerFormat = stringResource(R.string.label_payer)
    val labelDescFormat = stringResource(R.string.label_expense_desc)
    val labelAmtFormat = stringResource(R.string.label_expense_amt)
    val typeSharedText = stringResource(R.string.type_shared)
    val typeSpecificFormat = stringResource(R.string.type_specific)
    val everyoneText = stringResource(R.string.prompt_select_payer).let { if (it.contains("Select")) "Everyone" else "Todos" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_record_expenses)) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text(stringResource(R.string.btn_back))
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
                label = { Text(stringResource(R.string.hint_expense_description)) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text(stringResource(R.string.hint_expense_amount)) },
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
                Text(stringResource(R.string.label_shared_expense))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Spinner / Dropdown for "Quem Paga" (Disabled / ignored if isShared is true)
            val currentSelectedPayer = selectedPayerName ?: promptSelectPayer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentSize(Alignment.TopStart)
            ) {
                OutlinedButton(
                    onClick = { if (!isShared) expanded = true },
                    enabled = !isShared,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = labelPayerFormat.format(if (isShared) (if (promptSelectPayer.contains("Select")) "N/A (Shared)" else "N/A (Compartilhada)") else currentSelectedPayer))
                }
                if (!isShared) {
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        persons.forEach { person ->
                            DropdownMenuItem(
                                text = { Text(person.name) },
                                onClick = {
                                    selectedPayerName = person.name
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val parsedAmount = amount.toDoubleOrNull() ?: 0.0
                    if (description.isNotBlank() && parsedAmount > 0.0) {
                        viewModel.addExpense(
                            description = description,
                            amount = parsedAmount,
                            isShared = isShared,
                            payerName = if (isShared) null else selectedPayerName
                        )
                        description = ""
                        amount = ""
                        isShared = true
                        selectedPayerName = null
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.btn_add_expense))
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(stringResource(R.string.header_recorded_expenses), fontSize = 18.sp)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(expenses) { expense ->
                    val payerName = expense.payerId ?: everyoneText
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = labelDescFormat.format(expense.description), fontSize = 16.sp)
                            Text(text = labelAmtFormat.format(expense.amount), fontSize = 14.sp)
                            Text(text = if (expense.isShared) typeSharedText else typeSpecificFormat.format(payerName), fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}
