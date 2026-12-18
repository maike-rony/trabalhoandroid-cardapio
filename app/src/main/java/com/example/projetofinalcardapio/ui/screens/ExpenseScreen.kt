package com.example.projetofinalcardapio.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projetofinalcardapio.R
import com.example.projetofinalcardapio.ui.viewmodel.CardapioViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseScreen(
    viewModel: CardapioViewModel,
    onBack: () -> Unit,
    onNavigateToSplit: () -> Unit
) {
    val persons by viewModel.persons.collectAsState()
    val expenses by viewModel.expenses.collectAsState()

    var description by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var isShared by remember { mutableStateOf(true) }
    var selectedPayerName by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var showNoPersonsAlert by remember { mutableStateOf(false) }

    val amountFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    val promptSelectPayer = stringResource(R.string.prompt_select_payer)
    val labelPayerFormat = stringResource(R.string.label_payer)
    val labelDescFormat = stringResource(R.string.label_expense_desc)
    val labelAmtFormat = stringResource(R.string.label_expense_amt)
    val typeSharedText = stringResource(R.string.type_shared)
    val typeSpecificFormat = stringResource(R.string.type_specific)
    val everyoneText = stringResource(R.string.prompt_select_payer).let { if (it.contains("Select")) "Everyone" else "Todos" }

    val parsedAmount = amount.replace(',', '.').toDoubleOrNull() ?: 0.0
    val isFormValid = description.isNotBlank() && parsedAmount > 0.0 && (isShared || !selectedPayerName.isNullOrBlank())

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_record_expenses)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.btn_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.hint_expense_description)) },
                    isError = description.isBlank() && amount.isNotBlank(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { amountFocusRequester.requestFocus() }),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = amount,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() || it == '.' || it == ',' }) {
                            amount = input
                        }
                    },
                    label = { Text(stringResource(R.string.hint_expense_amount)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    isError = amount.isNotBlank() && parsedAmount <= 0.0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(amountFocusRequester)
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
                        if (persons.isEmpty()) {
                            showNoPersonsAlert = true
                        } else if (isFormValid) {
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
                            focusManager.clearFocus()
                        }
                    },
                    enabled = isFormValid,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.btn_add_expense))
                }

                if (expenses.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onNavigateToSplit,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.menu_split_bill))
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.header_recorded_expenses),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                LazyColumn(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(expenses) { expense ->
                        val payerName = expense.payerId ?: everyoneText
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = labelDescFormat.format(expense.description), fontSize = 16.sp)
                                    Text(text = String.format(Locale.US, labelAmtFormat, expense.amount), fontSize = 14.sp)
                                    Text(text = if (expense.isShared) typeSharedText else typeSpecificFormat.format(payerName), fontSize = 14.sp)
                                }
                                TextButton(
                                    onClick = { viewModel.deleteExpense(expense.id) },
                                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                ) {
                                    Text(stringResource(R.string.btn_delete))
                                }
                            }
                        }

                    }
                }
            }

        }
    }

    if (showNoPersonsAlert) {
        AlertDialog(
            onDismissRequest = { showNoPersonsAlert = false },
            title = { Text(stringResource(R.string.alert_no_persons_title)) },
            text = { Text(stringResource(R.string.alert_no_persons_message)) },
            confirmButton = {
                TextButton(onClick = { showNoPersonsAlert = false }) {
                    Text(stringResource(R.string.btn_ok))
                }
            }
        )
    }
}
