package com.example.projetofinalcardapio.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projetofinalcardapio.R
import com.example.projetofinalcardapio.ui.viewmodel.CardapioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonScreen(
    viewModel: CardapioViewModel,
    onBack: () -> Unit
) {
    val persons by viewModel.persons.collectAsState()
    val todasAsPessoas by viewModel.todasAsPessoas.collectAsState()
    var nameInput by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var showDeleteBlockedAlert by remember { mutableStateOf(false) }

    val filteredSuggestions = remember(nameInput, todasAsPessoas) {
        if (nameInput.isBlank()) emptyList()
        else todasAsPessoas.filter { it.contains(nameInput, ignoreCase = true) && it != nameInput }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_register_persons)) },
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
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it
                            expanded = true
                        },
                        label = { Text(stringResource(R.string.hint_person_name)) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (filteredSuggestions.isNotEmpty() && expanded) {
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            properties = androidx.compose.ui.window.PopupProperties(focusable = false)
                        ) {
                            filteredSuggestions.forEach { suggestion ->
                                DropdownMenuItem(
                                    text = { Text(suggestion) },
                                    onClick = {
                                        nameInput = suggestion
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
                        if (nameInput.isNotBlank()) {
                            viewModel.addPerson(nameInput)
                            nameInput = ""
                            expanded = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.btn_add))
                }

                if (persons.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(R.string.header_registered_persons),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                }

                LazyColumn(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(persons) { person ->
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
                                Text(
                                    text = person.name,
                                    fontSize = 16.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = {
                                        if (!viewModel.deletePerson(person.id)) {
                                            showDeleteBlockedAlert = true
                                        }
                                    },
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

    if (showDeleteBlockedAlert) {
        AlertDialog(
            onDismissRequest = { showDeleteBlockedAlert = false },
            title = { Text(stringResource(R.string.alert_delete_person_title)) },
            text = { Text(stringResource(R.string.alert_delete_person_message)) },
            confirmButton = {
                TextButton(onClick = { showDeleteBlockedAlert = false }) {
                    Text(stringResource(R.string.btn_ok))
                }
            }
        )
    }
}
