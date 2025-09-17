package com.angelodev.composeauth.viewmodels

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.angelodev.composeauth.repositories.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _authState = mutableStateOf<String?>(null)
    val authState: State<String?> = _authState

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _emailError = mutableStateOf<String?>(null)
    val emailError: State<String?> = _emailError

    private val _passwordError = mutableStateOf<String?>(null)
    val passwordError: State<String?> = _passwordError


    fun login(email: String, password: String) {
        validateAndRun(email, password) {
            _isLoading.value = true
            viewModelScope.launch {
                val result = authRepository.login(email, password)
                _authState.value = result.fold(
                    onSuccess = { "Login Success" },
                    onFailure = { it.message }
                )
                _isLoading.value = false
            }
        }
    }

    fun signUp(email: String, password: String) {
        validateAndRun(email, password) {
            _isLoading.value = true
            viewModelScope.launch {
                val result = authRepository.signUp(email, password)
                _authState.value = result.fold(
                    onSuccess = { "Sign Up Success" },
                    onFailure = { it.message }
                )
                _isLoading.value = false
            }
        }
    }

    fun clearAuthState() {
        _authState.value = null
    }


    private fun validateAndRun(email: String, password: String, action: () -> Unit) {
        _emailError.value = null
        _passwordError.value = null
        var isValid = true

        if (email.isBlank()) {
            _emailError.value = "*Email is required"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _emailError.value = "Please enter a valid email address"
            isValid = false
        }

        if (password.isBlank()) {
            _passwordError.value = "*Password is required"
            isValid = false
        }

        if (isValid) action()
    }
}