package com.example.spendsense.storage

import android.content.Context
import android.content.SharedPreferences
import com.example.spendsense.models.Transaction
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class AppStorage(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    private val gson = Gson()

    // region User and Auth
    fun saveToken(token: String) {
        prefs.edit().putString("jwt_token", token).apply()
    }

    fun getToken(): String? {
        return prefs.getString("jwt_token", null)
    }

    fun clearToken() {
        prefs.edit().remove("jwt_token").apply()
    }

    fun saveUserName(name: String) {
        prefs.edit().putString("user_name", name).apply()
    }

    fun getUserName(): String {
        return prefs.getString("user_name", "User") ?: "User"
    }

    fun saveProfilePicture(uri: String) {
        prefs.edit().putString("profile_picture_uri", uri).apply()
    }

    fun getProfilePicture(): String? {
        return prefs.getString("profile_picture_uri", null)
    }

    fun saveEmail(email: String) {
        prefs.edit().putString("user_email", email).apply()
    }

    fun getEmail(): String? {
        return prefs.getString("user_email", null)
    }

    fun savePhoneNumber(phone: String) {
        prefs.edit().putString("user_phone", phone).apply()
    }

    fun getPhoneNumber(): String? {
        return prefs.getString("user_phone", null)
    }
    // endregion

    // region App Settings
    fun saveTheme(theme: String) {
        prefs.edit().putString("app_theme", theme).apply()
    }

    fun getTheme(): String {
        return prefs.getString("app_theme", "System") ?: "System"
    }

    fun saveCurrency(currency: String) {
        prefs.edit().putString("currency", currency).apply()
    }

    fun getCurrency(): String {
        return prefs.getString("currency", "INR") ?: "INR"
    }
    // endregion

    // region Budget Management
    fun saveBudget(budget: Float) {
        prefs.edit().putFloat("monthly_budget", budget).apply()
    }

    fun getBudget(): Float {
        return prefs.getFloat("monthly_budget", 0f)
    }
    // endregion

    // region Transaction Management
    fun saveTransactions(transactions: List<Transaction>) {
        val json = gson.toJson(transactions)
        prefs.edit().putString("transactions", json).apply()
    }

    fun getTransactions(): List<Transaction> {
        val json = prefs.getString("transactions", null)
        val type = object : TypeToken<List<Transaction>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    fun addTransaction(transaction: Transaction) {
        val transactions = getTransactions().toMutableList()
        transactions.add(transaction)
        saveTransactions(transactions)
    }

    fun clearTransactions() {
        prefs.edit().remove("transactions").apply()
    }
    // endregion
}
