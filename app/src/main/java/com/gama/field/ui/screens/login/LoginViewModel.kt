package com.gama.field.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gama.field.data.auth.AuthRepository
import com.gama.field.data.auth.LoginResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val errorMessage: String? = null
)

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState

    private val _loginCompleted = MutableStateFlow(false)
    val loginCompleted: StateFlow<Boolean> = _loginCompleted

    fun updateUsername(value: String) {
        _uiState.value = _uiState.value.copy(username = value, errorMessage = null)
    }

    fun updatePassword(value: String) {
        _uiState.value = _uiState.value.copy(password = value, errorMessage = null)
    }

    fun submitLogin() {
        val state = _uiState.value
        if (state.loading) return

        if (state.username.isBlank() || state.password.isBlank()) {
            _uiState.value = state.copy(errorMessage = "Usuario y contraseña son obligatorios.")
            return
        }

        _uiState.value = state.copy(loading = true, errorMessage = null)
        viewModelScope.launch {
            when (val result = authRepository.login(state.username.trim(), state.password)) {
                is LoginResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        loading = false,
                        password = "",
                        errorMessage = null
                    )
                    _loginCompleted.value = true
                }
                is LoginResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        loading = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    fun consumeLoginCompleted() {
        _loginCompleted.value = false
    }

    fun canAccessWithStoredSession(): Boolean = authRepository.isOfflineAccessAllowed()

    fun logout() {
        authRepository.logout()
        _uiState.value = LoginUiState()
    }
}
