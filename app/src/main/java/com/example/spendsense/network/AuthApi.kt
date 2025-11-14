package com.example.spendsense.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

// ---------- Request models ----------

data class SignupRequest(
    val name: String,
    val email: String,
    val password: String,
    val phoneNumber: String
)

data class LoginEmailRequest(
    val email: String,
    val password: String
)

data class LoginPhoneRequest(
    val phoneNumber: String
)

data class VerifyOtpRequest(
    val phoneNumber: String,
    val otp: String
)

data class ForgotPasswordRequest(
    val email: String
)

// ---------- Response models ----------

data class AuthResponse(
    val success: Boolean,
    val message: String,
    val token: String? = null
)

data class ProfileResponse(
    val name: String?,
    val email: String?,
    val phoneNumber: String?
)

// ---------- API interface ----------

interface AuthApi {

    // Register + send OTP
    @POST("auth/signup")
    suspend fun signup(@Body body: SignupRequest): Response<AuthResponse>

    // Send OTP to existing user
    @POST("auth/send-otp")
    suspend fun sendOtp(@Body body: LoginPhoneRequest): Response<AuthResponse>

    // Verify phone OTP
    @POST("auth/verify-otp")
    suspend fun verifyOtp(@Body body: VerifyOtpRequest): Response<AuthResponse>

    // Login with email + password
    @POST("api/login-email")
    suspend fun loginWithEmail(@Body body: LoginEmailRequest): Response<AuthResponse>

    // Forgot password
    @POST("api/forgot-password")
    suspend fun forgotPassword(@Body body: ForgotPasswordRequest): Response<AuthResponse>

    // Get profile (so we can fill Dashboard profile)
    @GET("api/profile")
    suspend fun getProfile(
        @Header("Authorization") bearerToken: String
    ): Response<ProfileResponse>
}
