package com.esgi.a4alandroidgroupe16.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.esgi.a4alandroidgroupe16.R
import com.esgi.a4alandroidgroupe16.data.AuthRepository
import com.esgi.a4alandroidgroupe16.data.SessionManager
import com.esgi.a4alandroidgroupe16.data.local.AppDatabase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class
AuthViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = AuthRepository(
        AppDatabase.getInstance(application).userDao()
    )
    private val sessionManager = SessionManager()

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()

    val currentUserId = sessionManager.userId

    fun login(email: String, password: String) {
        if (_uiState.value.isLoading || !validateCredentials(email, password)) return

        authenticate(R.string.invalid_credentials) {
            repository.login(email, password)
        }
    }

    fun register(
        email: String,
        password: String,
        confirmation: String
    ) {
        if (_uiState.value.isLoading || !validateCredentials(email, password)) return

        if (password != confirmation) {
            _uiState.value = AuthUiState(
                errorMessageRes = R.string.passwords_do_not_match
            )
            return
        }

        authenticate(R.string.email_already_used) {
            repository.register(email, password)
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessageRes = null)
    }

    fun logout() {
        sessionManager.logout()
        _uiState.value = AuthUiState()
    }

    private fun validateCredentials(email: String, password: String): Boolean {
        val errorMessageRes = when {
            email.trim().isBlank() -> R.string.email_required
            password.trim().isBlank() -> R.string.password_required
            else -> return true
        }

        _uiState.value = AuthUiState(errorMessageRes = errorMessageRes)
        return false
    }

    private fun authenticate(errorMessageRes: Int, action: suspend () -> Long?) {
        _uiState.value = AuthUiState(isLoading = true)

        viewModelScope.launch {
            try {
                val userId = action()
                if (userId == null) {
                    _uiState.value = AuthUiState(errorMessageRes = errorMessageRes)
                } else {
                    sessionManager.login(userId)
                    _uiState.value = AuthUiState()
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.value = AuthUiState(
                    errorMessageRes = R.string.unexpected_error
                )
            }
        }
    }
}
