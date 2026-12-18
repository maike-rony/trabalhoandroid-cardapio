package com.example.projetofinalcardapio.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projetofinalcardapio.R
import com.example.projetofinalcardapio.ui.viewmodel.CardapioViewModel

@Composable
fun MainScreen(
    viewModel: CardapioViewModel,
    onNavigateToPersons: () -> Unit,
    onNavigateToExpenses: () -> Unit,
    onNavigateToSplit: () -> Unit
) {
    val persons by viewModel.persons.collectAsState()
    var showNoPersonsAlert by remember { mutableStateOf(false) }
    var showClearDataAlert by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = stringResource(R.string.menu_title),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            Button(
                onClick = onNavigateToPersons,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(text = stringResource(R.string.menu_register_persons))
            }

            Button(
                onClick = {
                    if (persons.isEmpty()) {
                        showNoPersonsAlert = true
                    } else {
                        onNavigateToExpenses()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(text = stringResource(R.string.menu_record_expenses))
            }

            Button(
                onClick = onNavigateToSplit,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(text = stringResource(R.string.menu_split_bill))
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = { showClearDataAlert = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(text = stringResource(R.string.btn_clear_data))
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

    if (showClearDataAlert) {
        AlertDialog(
            onDismissRequest = { showClearDataAlert = false },
            title = { Text(stringResource(R.string.alert_clear_data_title)) },
            text = { Text(stringResource(R.string.alert_clear_data_message)) },
            dismissButton = {
                TextButton(onClick = { showClearDataAlert = false }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearData()
                        showClearDataAlert = false
                    }
                ) {
                    Text(stringResource(R.string.btn_confirm))
                }
            }
        )
    }
}
