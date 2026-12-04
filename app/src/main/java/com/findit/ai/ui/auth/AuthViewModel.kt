
package com.findit.ai.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.findit.ai.domain.model.User
import com.findit.ai.domain.repository.AuthRepository
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

data class AuthUiState(
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val isEmailVerified: Boolean = false,
    val currentUser: User? = null,
    val message: String? = null,
    val error: String? = null
)

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(isLoading = true)
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkExistingSession()
    }

    private fun getReadableError(
        exception: Exception,
        operation: String
    ): String {
        if (
            exception is FirebaseNetworkException ||
            exception is IOException
        ) {
            return "No internet connection. Please check your network and try again."
        }

        if (exception is FirebaseAuthException) {
            return when (exception.errorCode) {
                "ERROR_INVALID_EMAIL" ->
                    "Please enter a valid email address."

                "ERROR_USER_NOT_FOUND" ->
                    "No account found with this email address."

                "ERROR_WRONG_PASSWORD",
                "ERROR_INVALID_CREDENTIAL" ->
                    "Incorrect email or password."

                "ERROR_EMAIL_ALREADY_IN_USE" ->
                    "This email is already registered. Please log in instead."

                "ERROR_WEAK_PASSWORD" ->
                    "Your password is too weak. Please choose a stronger password."

                "ERROR_TOO_MANY_REQUESTS" ->
                    "Too many attempts. Please try again later."

                "ERROR_USER_DISABLED" ->
                    "This account has been disabled."

                "ERROR_OPERATION_NOT_ALLOWED" ->
                    "This authentication method is currently unavailable."

                "ERROR_REQUIRES_RECENT_LOGIN" ->
                    "Please log in again before performing this action."

                else -> when (exception.errorCode) {
                    "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" ->
                        "An account already exists with this email."

                    else -> "Unable to complete this operation. Please try again."
                }
            }
        }

        return when (operation) {
            "login" ->
                "Login failed. Please check your details and try again."

            "register" ->
                "Registration failed. Please try again."

            "reset" ->
                "Unable to send the password reset email. Please try again."

            "verification" ->
                "Unable to update email verification. Please try again."

            "profile" ->
                "Unable to update your profile. Please try again."

            "session" ->
                "Unable to check your login session. Please try again."

            else ->
                "Something went wrong. Please try again."
        }
    }

    private fun checkExistingSession() {
        viewModelScope.launch {
            try {
                val user = repository.getCurrentUser()

                if (user != null) {
                    val verified = repository.refreshVerificationStatus()

                    _uiState.value = AuthUiState(
                        isAuthenticated = verified,
                        isEmailVerified = verified,
                        currentUser = user.copy(isVerified = verified)
                    )
                } else {
                    _uiState.value = AuthUiState()
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState(
                    error = getReadableError(e, "session")
                )
            }
        }
    }

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            try {
                val user = repository.register(name, email, password)

                _uiState.value = AuthUiState(
                    currentUser = user,
                    message = "Verification email sent to ${user.email}"
                )
            } catch (e: Exception) {
                _uiState.value = AuthUiState(
                    error = getReadableError(e, "register")
                )
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            try {
                val user = repository.login(email, password)
                val verified = user.isVerified

                _uiState.value = AuthUiState(
                    isAuthenticated = verified,
                    isEmailVerified = verified,
                    currentUser = user,
                    message = if (verified) {
                        "Login successful."
                    } else {
                        "Please verify your email before continuing."
                    }
                )
            } catch (e: Exception) {
                _uiState.value = AuthUiState(
                    error = getReadableError(e, "login")
                )
            }
        }
    }

    fun updateName(newName: String) {
        viewModelScope.launch {
            val cleanName = newName.trim()

            if (cleanName.isBlank()) {
                _uiState.value = _uiState.value.copy(
                    error = "Name cannot be empty.",
                    message = null
                )
                return@launch
            }

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                message = null
            )

            try {
                val updatedUser = repository.updateName(cleanName)

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    currentUser = updatedUser,
                    message = "Name updated successfully.",
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = getReadableError(e, "profile")
                )
            }
        }
    }

    fun refreshVerification() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                message = null
            )

            try {
                val verified = repository.refreshVerificationStatus()
                val user = repository.getCurrentUser()

                _uiState.value = AuthUiState(
                    isAuthenticated = verified,
                    isEmailVerified = verified,
                    currentUser = user?.copy(isVerified = verified),
                    message = if (verified) {
                        "Email verified successfully!"
                    } else {
                        "Email not verified yet. Please check your inbox."
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = getReadableError(e, "verification")
                )
            }
        }
    }

    fun resendVerificationEmail() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                message = null
            )

            try {
                repository.resendVerificationEmail()

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    message = "Verification email sent again."
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = getReadableError(e, "verification")
                )
            }
        }
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            try {
                repository.sendPasswordReset(email)

                _uiState.value = AuthUiState(
                    message = "Password reset link sent to your email."
                )
            } catch (e: Exception) {
                _uiState.value = AuthUiState(
                    error = getReadableError(e, "reset")
                )
            }
        }
    }

    fun logout() {
        repository.logout()
        _uiState.value = AuthUiState()
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            message = null,
            error = null
        )
    }
}
