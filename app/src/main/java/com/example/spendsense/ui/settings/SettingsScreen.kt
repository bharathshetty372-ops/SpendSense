package com.example.spendsense.ui.settings

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color // <-- THE FIX
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.spendsense.storage.AppStorage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavHostController) {
    val context = LocalContext.current
    val activity = (LocalContext.current as? Activity)
    val storage = AppStorage(context)
    var selectedTheme by remember { mutableStateOf(storage.getTheme()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) {
        Column(
            modifier = Modifier.padding(it).fillMaxSize().padding(16.dp)
        ) {
            // Theme Settings
            Text("Appearance", style = MaterialTheme.typography.titleLarge)
            Text("Choose your preferred theme.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            val themes = listOf("System", "Light", "Dark")
            themes.forEach { theme ->
                Row(
                    Modifier.fillMaxWidth().selectable(selected = (theme == selectedTheme)) {
                        storage.saveTheme(theme)
                        selectedTheme = theme
                        activity?.recreate() // Re-render the activity to apply the theme
                    }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = (theme == selectedTheme), onClick = null)
                    Text(text = theme, modifier = Modifier.padding(start = 16.dp))
                }
            }
            
            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Other settings can go here...
            Text("Tools", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { navController.navigate("currency_converter") }) {
                Text("Open Currency Converter")
            }
        }
    }
}
