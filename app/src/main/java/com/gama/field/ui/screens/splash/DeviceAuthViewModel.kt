package com.gama.field.ui.screens.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gama.field.data.auth.DeviceAuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class DeviceAuthState {
    LOADING,
    AUTHORIZED,
    UNAUTHORIZED
}

class DeviceAuthViewModel(
    private val repository: DeviceAuthRepository
) : ViewModel() {

    private val _authState = MutableStateFlow(DeviceAuthState.LOADING)
    val authState: StateFlow<DeviceAuthState> = _authState.asStateFlow()

    fun checkDeviceAuthorization() {
        viewModelScope.launch {
            _authState.value = DeviceAuthState.LOADING
            val isAuthorized = repository.runStartupAuthFlow()
            if (isAuthorized) {
                _authState.value = DeviceAuthState.AUTHORIZED
            } else {
                _authState.value = DeviceAuthState.UNAUTHORIZED
            }
        }
    }
}

class DeviceAuthViewModelFactory(
    private val repository: DeviceAuthRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DeviceAuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DeviceAuthViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
