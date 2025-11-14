package com.example.spendsense.utils

import java.util.*

object PhoneUtils {

    // Auto detect country code based on SIM/Locale
    fun detectCountryCode(): String {
        return try {
            val locale = Locale.getDefault()
            val countryCode = locale.country.uppercase()

            // Basic country → dial code map
            val countryMap = mapOf(
                "IN" to "+91",
                "US" to "+1",
                "UK" to "+44",
                "AE" to "+971",
                "CA" to "+1",
                "AU" to "+61"
            )

            countryMap[countryCode] ?: "+91"
        } catch (e: Exception) {
            "+91"
        }
    }
}
