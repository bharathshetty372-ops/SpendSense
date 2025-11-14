package com.example.spendsense.ui.dashboard

import android.app.Activity
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.spendsense.models.Transaction
import com.example.spendsense.storage.AppStorage
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavHostController) {
    val context = LocalContext.current
    val storage = AppStorage(context)
    val userName = storage.getUserName()
    var profilePicUri by remember { mutableStateOf(storage.getProfilePicture()) }

    var showProfileMenu by remember { mutableStateOf(false) }
    var showAddMenu by remember { mutableStateOf(false) }
    var selectedCurrency by remember { mutableStateOf(storage.getCurrency()) }

    val transactions by remember { mutableStateOf(storage.getTransactions()) }
    val budget: Float = storage.getBudget()

    // -------- NUMERIC FIXES (Float Safe) --------
    val totalIncome: Float = transactions
        .filter { it.amount > 0 }
        .sumOf { it.amount.toDouble() }
        .toFloat()

    val totalExpense: Float = transactions
        .filter { it.amount < 0 }
        .sumOf { it.amount.toDouble() }
        .toFloat()


    val balance: Float = totalIncome + totalExpense
    val expensesFloat: Float = abs(totalExpense)
    val savings: Float = budget - expensesFloat

    // -------- Animations --------
    val animatedBalance by animateFloatAsState(targetValue = balance, label = "")
    val animatedBudget by animateFloatAsState(targetValue = budget, label = "")
    val animatedExpenses by animateFloatAsState(targetValue = expensesFloat, label = "")
    val animatedSavings by animateFloatAsState(targetValue = savings, label = "")

    val currencySymbol = when (selectedCurrency) {
        "INR" -> "₹"
        "USD" -> "$"
        "EUR" -> "€"
        else -> ""
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            profilePicUri = it.toString()
            storage.saveProfilePicture(it.toString())
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hi, $userName 👋", fontWeight = FontWeight.Bold) },
                actions = {
                    var currencyExpanded by remember { mutableStateOf(false) }

                    // CURRENCY MENU
                    Box {
                        TextButton(onClick = { currencyExpanded = true }) {
                            Text(selectedCurrency)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }

                        DropdownMenu(
                            expanded = currencyExpanded,
                            onDismissRequest = { currencyExpanded = false }
                        ) {
                            listOf("INR", "USD", "EUR").forEach { currency ->
                                DropdownMenuItem(
                                    text = { Text(currency) },
                                    onClick = {
                                        selectedCurrency = currency
                                        storage.saveCurrency(currency)
                                        currencyExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // PROFILE MENU
                    Box {
                        IconButton(onClick = { showProfileMenu = true }) {
                            if (profilePicUri != null) {
                                Image(
                                    painter = rememberAsyncImagePainter(profilePicUri),
                                    contentDescription = null,
                                    modifier = Modifier.size(32.dp).clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(Icons.Default.AccountCircle, contentDescription = null)
                            }
                        }

                        DropdownMenu(
                            expanded = showProfileMenu,
                            onDismissRequest = { showProfileMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Profile") },
                                onClick = { navController.navigate("profile") }
                            )
                            DropdownMenuItem(
                                text = { Text("Settings") },
                                onClick = { navController.navigate("settings") }
                            )
                            DropdownMenuItem(
                                text = { Text("About") },
                                onClick = { navController.navigate("about") }
                            )
                            Divider()
                            DropdownMenuItem(
                                text = { Text("Logout") },
                                onClick = {
                                    storage.clearToken()
                                    navController.navigate("welcome") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            )
        },

        bottomBar = {
            BottomAppBar {
                IconButton(
                    onClick = { navController.navigate("calculator") },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Calculate, contentDescription = null)
                }
                Spacer(Modifier.weight(1f))
                IconButton(
                    onClick = { navController.navigate("currency_converter") },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CurrencyExchange, contentDescription = null)
                }
            }
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddMenu = true },
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { innerPadding ->

        Box(Modifier.padding(innerPadding)) {

            Column(Modifier.fillMaxSize().padding(16.dp)) {

                // ===== Balance Card =====
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Current Balance", fontWeight = FontWeight.Bold)
                            TextButton(onClick = { navController.navigate("monthly_report") }) {
                                Text("View Report")
                            }
                        }

                        Text(
                            "$currencySymbol${String.format("%.2f", animatedBalance)}",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(12.dp))

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Metric("Budget", "$currencySymbol${String.format("%.2f", animatedBudget)}", Color.Gray)
                            Metric("Expenses", "$currencySymbol${String.format("%.2f", animatedExpenses)}", Color.Red)
                            Metric("Savings", "$currencySymbol${String.format("%.2f", animatedSavings)}", Color.Green)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // ===== Tip of the day =====
                Card {
                    Column(Modifier.padding(16.dp)) {
                        Text("Financial Tip", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("Saving consistently, even small amounts, builds big wealth over time!")
                    }
                }

                Spacer(Modifier.height(16.dp))

                // ===== Transaction List =====
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Recent Transactions", fontWeight = FontWeight.Bold)
                    TextButton(onClick = { navController.navigate("budget") }) {
                        Text("Edit Budget")
                    }
                }

                Spacer(Modifier.height(8.dp))

                LazyColumn(Modifier.fillMaxHeight()) {
                    items(transactions) { tx ->
                        TransactionRow(tx, currencySymbol)
                    }
                }
            }

            // ===== Add Menu =====
            AnimatedVisibility(visible = showAddMenu, enter = fadeIn(), exit = fadeOut()) {
                Box(
                    Modifier.fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable { showAddMenu = false },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Button(
                            onClick = {
                                navController.navigate("add_income")
                                showAddMenu = false
                            },
                            modifier = Modifier.fillMaxWidth(0.6f)
                        ) {
                            Text("Add Income")
                        }

                        Spacer(Modifier.height(8.dp))

                        Button(
                            onClick = {
                                navController.navigate("add_expense")
                                showAddMenu = false
                            },
                            modifier = Modifier.fillMaxWidth(0.6f)
                        ) {
                            Text("Add Expense")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Metric(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color.Gray)
        Text(value, color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun getIconForCategory(category: String): ImageVector {
    return when (category.lowercase()) {
        "food" -> Icons.Default.Fastfood
        "bills" -> Icons.Default.Receipt
        "entertainment" -> Icons.Default.Movie
        "salary" -> Icons.Default.AttachMoney
        "freelance" -> Icons.Default.Work
        "investment" -> Icons.Default.ShowChart
        else -> Icons.Default.Category
    }
}

@Composable
fun TransactionRow(tx: Transaction, currencySymbol: String) {
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {

            Icon(
                imageVector = getIconForCategory(tx.category),
                contentDescription = null,
                modifier = Modifier.size(40.dp).padding(end = 12.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Column(Modifier.weight(1f)) {
                Text(tx.title, fontWeight = FontWeight.SemiBold)
                Text(tx.category, fontSize = 12.sp, color = Color.Gray)
            }

            Column(horizontalAlignment = Alignment.End) {
                val prefix = if (tx.amount < 0) "-" else "+"
                val color = if (tx.amount < 0) Color.Red else Color.Green
                val amountFloat = abs(tx.amount.toFloat())

                Text(
                    "$prefix$currencySymbol${String.format("%.2f", amountFloat)}",
                    color = color,
                    fontWeight = FontWeight.Bold
                )
                Text(tx.date, fontSize = 12.sp)
            }
        }
    }
}
