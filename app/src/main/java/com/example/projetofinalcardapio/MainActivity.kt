package com.example.projetofinalcardapio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.projetofinalcardapio.ui.screens.ExpenseScreen
import com.example.projetofinalcardapio.ui.screens.MainScreen
import com.example.projetofinalcardapio.ui.screens.PersonScreen
import com.example.projetofinalcardapio.ui.screens.SplitScreen
import com.example.projetofinalcardapio.ui.theme.ProjetoFinalCardapioTheme
import com.example.projetofinalcardapio.ui.viewmodel.CardapioViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProjetoFinalCardapioTheme {
                val navController = rememberNavController()
                val cardapioViewModel: CardapioViewModel = viewModel()

                NavHost(navController = navController, startDestination = "main") {
                    composable("main") {
                        MainScreen(
                            viewModel = cardapioViewModel,
                            onNavigateToPersons = { navController.navigate("persons") },
                            onNavigateToExpenses = { navController.navigate("expenses") },
                            onNavigateToSplit = { navController.navigate("split") }
                        )
                    }
                    composable("persons") {
                        PersonScreen(
                            viewModel = cardapioViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("expenses") {
                        ExpenseScreen(
                            viewModel = cardapioViewModel,
                            onBack = { navController.popBackStack() },
                            onNavigateToSplit = { navController.navigate("split") }
                        )
                    }
                    composable("split") {
                        SplitScreen(
                            viewModel = cardapioViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
