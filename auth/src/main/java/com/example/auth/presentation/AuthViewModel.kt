package com.example.auth.presentation

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.data.FirebaseAuthRepository
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: FirebaseAuthRepository
) : ViewModel() {

    private val _authState = MutableLiveData<AuthState>(AuthState.Idle)
    val authState: LiveData<AuthState> = _authState

    private val _currentUser = MutableLiveData<FirebaseUser?>(authRepository.getCurrentUser())
    val currentUser: LiveData<FirebaseUser?> = _currentUser

    private val _errorMessage = MutableLiveData<String?>(null)
    val errorMessage: LiveData<String?> = _errorMessage

    /**
     * Register a new user
     */
    fun register(email: String, password: String) {
        if (!validateInputs(email, password)) {
            _errorMessage.value = "Please enter valid email and password (min 6 characters)"
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = authRepository.registerUser(email, password)
            result.onSuccess { user ->
                _currentUser.value = user
                _authState.value = AuthState.Success
                _errorMessage.value = null
            }
            result.onFailure { exception ->
                _authState.value = AuthState.Error
                _errorMessage.value = exception.message ?: "Registration failed"
            }
        }
    }

    /**
     * Login an existing user
     */
    fun login(email: String, password: String) {
        if (!validateInputs(email, password)) {
            _errorMessage.value = "Please enter valid email and password"
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = authRepository.loginUser(email, password)
            result.onSuccess { user ->
                _currentUser.value = user
                _authState.value = AuthState.Success
                _errorMessage.value = null
            }
            result.onFailure { exception ->
                _authState.value = AuthState.Error
                _errorMessage.value = exception.message ?: "Login failed"
            }
        }
    }

    /**
     * Sign out the current user
     */
    fun signOut() {
        viewModelScope.launch {
            val result = authRepository.signOutUser()
            result.onSuccess {
                _currentUser.value = null
                _authState.value = AuthState.SignedOut
                _errorMessage.value = null
            }
            result.onFailure { exception ->
                _errorMessage.value = exception.message ?: "Sign out failed"
            }
        }
    }

    /**
     * Reset password for given email
     */
    fun resetPassword(email: String) {
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _errorMessage.value = "Please enter a valid email"
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = authRepository.resetPassword(email)
            result.onSuccess {
                _authState.value = AuthState.Success
                _errorMessage.value = null
            }
            result.onFailure { exception ->
                _authState.value = AuthState.Error
                _errorMessage.value = exception.message ?: "Password reset failed"
            }
        }
    }

    /**
     * Clear error message
     */
    fun clearErrorMessage() {
        _errorMessage.value = null
    }

    /**
     * Check if user is authenticated
     */
    fun isUserAuthenticated(): Boolean = authRepository.isUserAuthenticated()

    /**
     * Validate email and password inputs
     */
    private fun validateInputs(email: String, password: String): Boolean {
        val emailPattern = android.util.Patterns.EMAIL_ADDRESS
        return email.isNotEmpty() &&
                emailPattern.matcher(email).matches() &&
                password.length >= 6
    }

    /**
     * Reset auth state to idle
     */
    fun resetAuthState() {
        _authState.value = AuthState.Idle
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    object Error : AuthState()
    object SignedOut : AuthState()
}

