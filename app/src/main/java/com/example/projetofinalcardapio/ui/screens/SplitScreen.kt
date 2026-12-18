package com.example.projetofinalcardapio.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projetofinalcardapio.R
import com.example.projetofinalcardapio.ui.viewmodel.CardapioViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitScreen(
    viewModel: CardapioViewModel,
    onBack: () -> Unit
) {
    val persons by viewModel.persons.collectAsState()
    val expenses by viewModel.expenses.collectAsState()
    
    val splitResults = viewModel.calculateSplit(persons, expenses)
    val totalExpense = splitResults.values.sum()

    val totalGeneralFormat = stringResource(R.string.label_total_general)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_split_bill)) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.btn_back))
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
                .padding(16.dp)
        ) {
            Text(text = stringResource(R.string.header_split_summary), fontSize = 20.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = String.format(Locale.US, totalGeneralFormat, totalExpense), fontSize = 16.sp)
            Spacer(modifier = Modifier.height(16.dp))

            if (splitResults.isEmpty()) {
                Text(text = stringResource(R.string.msg_no_data), fontSize = 14.sp)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(splitResults.entries.toList()) { entry ->
                        val person = entry.key
                        val amount = entry.value
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = person.name, fontSize = 16.sp)
                                Text(text = "R$ ${String.format(Locale.US, "%.2f", amount)}", fontSize = 16.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
