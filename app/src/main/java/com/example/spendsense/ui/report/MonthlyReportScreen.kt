package com.example.spendsense.ui.report

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.spendsense.models.Transaction
import com.example.spendsense.storage.AppStorage
import com.example.spendsense.ui.converter.CurrencyViewModel
import com.example.spendsense.ui.dashboard.TransactionRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyReportScreen(navController: NavHostController, currencyViewModel: CurrencyViewModel = viewModel()) {
    val context = LocalContext.current
    val storage = AppStorage(context)
    val transactions = storage.getTransactions()
    var showAiReport by remember { mutableStateOf(false) }
    val uiState by currencyViewModel.uiState.collectAsState()

    fun shareReport() {
        val reportText = transactions.joinToString(separator = "\n") { 
            "${it.date}: ${it.title} (${it.category}) - ${storage.getCurrency()}${it.amount}"
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "Here is your monthly report:\n\n$reportText")
        }
        context.startActivity(Intent.createChooser(intent, "Share Report"))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Monthly Report") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { shareReport() }) {
                        Icon(Icons.Default.Download, contentDescription = "Download Report")
                    }
                }
            )
        }
    ) {
        Column(
            modifier = Modifier.padding(it).fillMaxSize().padding(16.dp)
        ) {
            Text("Report for November 2025", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = {
                showAiReport = true
                currencyViewModel.sendMessage("Analyze these transactions and provide a summary: \n" + transactions.joinToString())
            }) {
                Text("Generate Report with Gemini")
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Button(onClick = { 
                storage.clearTransactions()
                navController.popBackStack()
            }) {
                Text("Clear All Entries")
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(modifier = Modifier.fillMaxHeight()) {
                items(transactions) { tx ->
                    TransactionRow(tx, storage.getCurrency())
                }
            }
        }

        if (showAiReport) {
             val reportText = when(val state = uiState) {
                is com.example.spendsense.ui.converter.UiState.Success -> state.output
                is com.example.spendsense.ui.converter.UiState.Error -> state.error
                is com.example.spendsense.ui.converter.UiState.Loading -> "Generating..."
                else -> ""
            }
            AlertDialog(
                onDismissRequest = { showAiReport = false },
                title = { Text("AI-Generated Report") },
                text = { Text(reportText) },
                confirmButton = {
                    Button(onClick = { showAiReport = false }) {
                        Text("Close")
                    }
                }
            )
        }
    }
}
