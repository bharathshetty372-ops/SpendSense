package com.example.spendsense.ui.auth

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendsense.repository.AuthRepository
import com.example.spendsense.repository.ApiResult
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val info: String? = null
)

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _state = mutableStateOf(AuthUiState())
    val state: State<AuthUiState> = _state

    fun clearMessages() {
        _state.value = _state.value.copy(error = null, info = null)
    }

    // ---------- Register + OTP ----------
    fun register(
        name: String,
        email: String,
        password: String,
        phone: String,
        onOtpSent: () -> Unit
    ) {
        viewModelScope.launch {
            _state.value = AuthUiState(isLoading = true)
            when (val result = repository.registerAndSendOtp(name, email, password, phone)) {
                is ApiResult.Success -> {
                    _state.value = AuthUiState(info = "OTP sent to your phone")
                    onOtpSent()
                }

                is ApiResult.Error -> {
                    _state.value = AuthUiState(error = result.message)
                }
            }
        }
    }

    // ---------- Send OTP for login ----------
    fun sendLoginOtp(phone: String, onOtpSent: () -> Unit) {
        viewModelScope.launch {
            _state.value = AuthUiState(isLoading = true)
            when (val result = repository.sendLoginOtp(phone)) {
                is ApiResult.Success -> {
                    _state.value = AuthUiState(info = "OTP sent to your phone")
                    onOtpSent()
                }

                is ApiResult.Error -> {
                    _state.value = AuthUiState(error = result.message)
                }
            }
        }
    }

    // ---------- Verify phone OTP ----------
    fun verifyOtp(phone: String, otp: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _state.value = AuthUiState(isLoading = true)
            when (val result = repository.verifyPhoneOtp(phone, otp)) {
                is ApiResult.Success -> {
                    _state.value = AuthUiState(info = "Login successful")
                    onSuccess()
                }

                is ApiResult.Error -> {
                    _state.value = AuthUiState(error = result.message)
                }
            }
        }
    }

    // ---------- Login with email + password ----------
    fun loginWithEmail(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _state.value = AuthUiState(isLoading = true)
            when (val result = repository.loginWithEmail(email, password)) {
                is ApiResult.Success -> {
                    _state.value = AuthUiState(info = "Login successful")
                    onSuccess()
                }

                is ApiResult.Error -> {
                    _state.value = AuthUiState(error = result.message)
                }
            }
        }
    }

    // ---------- Forgot password ----------
    fun forgotPassword(email: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _state.value = AuthUiState(isLoading = true)
            when (val result = repository.forgotPassword(email)) {
                is ApiResult.Success -> {
                    _state.value = AuthUiState(info = "Reset link sent to your email")
                    onSuccess()
                }

                is ApiResult.Error -> {
                    _state.value = AuthUiState(error = result.message)
                }
            }
        }
    }
}
