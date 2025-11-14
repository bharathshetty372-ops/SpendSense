package com.example.spendsense

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember // <-- THE FIX
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.spendsense.ui.auth.*
import com.example.spendsense.ui.budget.BudgetScreen
import com.example.spendsense.ui.calculator.CalculatorScreen
import com.example.spendsense.ui.converter.CurrencyConverterScreen
import com.example.spendsense.ui.dashboard.DashboardScreen
import com.example.spendsense.ui.profile.EditProfileScreen
import com.example.spendsense.ui.profile.ProfileScreen
import com.example.spendsense.ui.report.MonthlyReportScreen
import com.example.spendsense.ui.settings.SettingsScreen
import com.example.spendsense.ui.transaction.AddExpenseScreen
import com.example.spendsense.ui.transaction.AddIncomeScreen
import com.example.spendsense.ui.welcome.WelcomeScreen
import com.example.spendsense.ui.about.AboutScreen

@Composable
fun SpendSenseNav(startDestination: String = "welcome") {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = startDestination) {
        composable("welcome") { WelcomeScreen(navController) }
        navigation(startDestination = "phone_login", route = "auth") {
            composable("phone_login") { backStackEntry ->
                val parentEntry = remember(backStackEntry) { navController.getBackStackEntry("auth") }
                val authViewModel = viewModel<AuthViewModel>(parentEntry)
                PhoneLoginScreen(navController = navController, authViewModel = authViewModel)
            }
            composable("otp_verify/{phoneNumber}", arguments = listOf(navArgument("phoneNumber") { type = NavType.StringType })) { backStackEntry ->
                val parentEntry = remember(backStackEntry) { navController.getBackStackEntry("auth") }
                val authViewModel = viewModel<AuthViewModel>(parentEntry)
                val phoneNumber = backStackEntry.arguments?.getString("phoneNumber") ?: ""
                OtpVerificationScreen(navController = navController, phoneNumber = phoneNumber, authViewModel = authViewModel)
            }
             composable("sign_up") { backStackEntry ->
                val parentEntry = remember(backStackEntry) { navController.getBackStackEntry("auth") }
                val authViewModel = viewModel<AuthViewModel>(parentEntry)
                SignUpScreen(navController = navController, authViewModel = authViewModel)
            }
        }
        composable("verified") { VerificationSuccessfulScreen(navController) }
        composable("dashboard") { DashboardScreen(navController) }
        composable("add_expense") { AddExpenseScreen(navController) }
        composable("add_income") { AddIncomeScreen(navController) }
        composable("settings") { SettingsScreen(navController) }
        composable("budget") { BudgetScreen(navController) }
        composable("monthly_report") { MonthlyReportScreen(navController) }
        composable("currency_converter") { CurrencyConverterScreen(navController) }
        composable("profile") { ProfileScreen(navController) }
        composable("edit_profile") { EditProfileScreen(navController) }
        composable("about") { AboutScreen(navController) }
        composable("calculator") { CalculatorScreen() }
    }
}
