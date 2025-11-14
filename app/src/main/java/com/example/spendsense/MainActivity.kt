package com.example.spendsense

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import com.example.spendsense.storage.AppStorage
import com.example.spendsense.ui.theme.SpendSenseTheme
import com.example.spendsense.SpendSenseNav   // <-- Your NavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            // 🔥 Initialize storage
            val storage = remember { AppStorage(this) }

            // 🔥 Theme based on stored preference
            var currentTheme by remember { mutableStateOf(storage.getTheme()) }

            SpendSenseTheme(
                darkTheme = when (currentTheme) {
                    "Light" -> false
                    "Dark" -> true
                    else -> isSystemInDarkTheme()
                }
            ) {

                Surface(color = MaterialTheme.colorScheme.background) {

                    // 🔥 Check login state
                    val token = storage.getToken()

                    // Choose correct starting screen
                    val startDestination = if (token != null) {
                        "dashboard"      // User stays logged in
                    } else {
                        "get_started"    // New users / logged-out users
                    }

                    // 🚀 Load Navigation Graph
                    SpendSenseNav(startDestination = startDestination)
                }
            }
        }
    }
}
