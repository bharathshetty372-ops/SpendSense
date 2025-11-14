package com.example.spendsense.repository

import com.example.spendsense.network.*
import com.example.spendsense.storage.AppStorage

class AuthRepository(
    private val api: AuthApi,
    private val storage: AppStorage
) {

    // ---------- Register + OTP ----------
    suspend fun registerAndSendOtp(
        name: String,
        email: String,
        password: String,
        phone: String
    ): ApiResult<Unit> {
        return try {
            val body = SignupRequest(name, email, password, phone)
            val response = api.signup(body)

            if (response.isSuccessful && response.body()?.success == true) {
                // store basic details for profile
                storage.saveUserName(name)
                storage.saveEmail(email)
                storage.savePhoneNumber(phone)
                ApiResult.Success(Unit)
            } else {
                ApiResult.Error(response.body()?.message ?: "Sign up failed")
            }
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Network error")
        }
    }

    // ---------- Send OTP for login ----------
    suspend fun sendLoginOtp(phone: String): ApiResult<Unit> {
        return try {
            val response = api.sendOtp(LoginPhoneRequest(phone))
            if (response.isSuccessful && response.body()?.success == true) {
                storage.savePhoneNumber(phone)
                ApiResult.Success(Unit)
            } else {
                ApiResult.Error(response.body()?.message ?: "Failed to send OTP")
            }
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Network error")
        }
    }

    // ---------- Verify OTP (register/login complete) ----------
    suspend fun verifyPhoneOtp(phone: String, otp: String): ApiResult<Unit> {
        return try {
            val response = api.verifyOtp(VerifyOtpRequest(phone, otp))
            if (response.isSuccessful && response.body()?.success == true) {
                val token = response.body()?.token
                if (!token.isNullOrBlank()) {
                    storage.saveToken(token)
                }
                ApiResult.Success(Unit)
            } else {
                ApiResult.Error(response.body()?.message ?: "OTP verification failed")
            }
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Network error")
        }
    }

    // ---------- Login with Email + Password ----------
    suspend fun loginWithEmail(email: String, password: String): ApiResult<Unit> {
        return try {
            val response = api.loginWithEmail(LoginEmailRequest(email, password))
            if (response.isSuccessful && response.body()?.success == true) {
                val token = response.body()?.token
                if (!token.isNullOrBlank()) {
                    storage.saveToken(token)
                }
                storage.saveEmail(email)
                ApiResult.Success(Unit)
            } else {
                ApiResult.Error(response.body()?.message ?: "Login failed")
            }
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Network error")
        }
    }

    // ---------- Forgot Password ----------
    suspend fun forgotPassword(email: String): ApiResult<Unit> {
        return try {
            val response = api.forgotPassword(ForgotPasswordRequest(email))
            if (response.isSuccessful && response.body()?.success == true) {
                ApiResult.Success(Unit)
            } else {
                ApiResult.Error(response.body()?.message ?: "Failed to send reset link")
            }
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Network error")
        }
    }
}
