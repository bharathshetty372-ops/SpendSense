package com.example.spendsense.ui.converter

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyConverterScreen(navController: NavHostController, viewModel: CurrencyViewModel = viewModel()) {
    var message by remember { mutableStateOf("") }
    val conversation = remember { mutableStateListOf<Pair<String, Boolean>>() }
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gemini Currency Chat") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) {
        Column(modifier = Modifier.padding(it).fillMaxSize()) {
            LazyColumn(state = listState, modifier = Modifier.weight(1f).padding(16.dp), reverseLayout = true) {
                items(conversation.reversed()) { (text, isUser) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            tonalElevation = 1.dp
                        ) {
                            Text(text, modifier = Modifier.padding(12.dp))
                        }
                    }
                }
            }

            // Handle UI state changes
            LaunchedEffect(uiState) {
                when (val state = uiState) {
                    is UiState.Success -> {
                        val lastMessage = conversation.lastOrNull()
                        if (lastMessage?.second == false && lastMessage.first == "Gemini is thinking...") {
                            conversation[conversation.size - 1] = state.output to false
                        } else {
                            conversation.add(state.output to false)
                        }
                    }
                    is UiState.Error -> {
                        val lastMessage = conversation.lastOrNull()
                        if (lastMessage?.second == false && lastMessage.first == "Gemini is thinking...") {
                            conversation[conversation.size - 1] = state.error to false
                        } else {
                            conversation.add(state.error to false)
                        }
                    }
                    is UiState.Loading -> {
                        conversation.add("Gemini is thinking..." to false)
                    }
                    else -> {}
                }
                if (conversation.isNotEmpty()) listState.animateScrollToItem(0)
            }

            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("e.g., 100 USD to INR") }
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = {
                    if (message.isNotBlank()) {
                        val userMessage = message
                        conversation.add(userMessage to true)
                        viewModel.sendMessage(userMessage)
                        message = ""
                    }
                }) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                }
            }
        }
    }
}
