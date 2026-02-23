package com.gama.field.ui.screens.home

import android.app.Activity
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gama.field.data.repository.InventoryRepository
import com.gama.field.data.repository.UserRepository
import com.gama.field.data.sync.OneDriveAuthManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val inventoryRepository: InventoryRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _inventoryCount = MutableStateFlow(0)
    val inventoryCount: StateFlow<Int> = _inventoryCount
    
    private val _usersCount = MutableStateFlow(0)
    val usersCount: StateFlow<Int> = _usersCount
    
    init {
        loadCounts()
    }
    
    private fun loadCounts() {
        viewModelScope.launch {
            inventoryRepository.allInventory.collect { items ->
                _inventoryCount.value = items.size
            }
        }
        
        viewModelScope.launch {
            userRepository.allUsers.collect { users ->
                _usersCount.value = users.size
            }
        }
    }
    
    private val _syncing = MutableStateFlow(false)
    val syncing: StateFlow<Boolean> = _syncing

    private val _syncResult = MutableStateFlow<String?>(null)
    val syncResult: StateFlow<String?> = _syncResult

    private val _syncSuccess = MutableStateFlow<Boolean?>(null)
    val syncSuccess: StateFlow<Boolean?> = _syncSuccess

    private val _syncEmpty = MutableStateFlow<Boolean?>(null)
    val syncEmpty: StateFlow<Boolean?> = _syncEmpty

    // Estado de conexión con OneDrive
    private val _isOneDriveConnected = MutableStateFlow(OneDriveAuthManager.isSignedIn())
    val isOneDriveConnected: StateFlow<Boolean> = _isOneDriveConnected

    private val _connectingOneDrive = MutableStateFlow(false)
    val connectingOneDrive: StateFlow<Boolean> = _connectingOneDrive

    /**
     * Lanza el login interactivo de Microsoft. Solo necesario la primera vez.
     * Después de esto, los syncs usan token silencioso automáticamente.
     */
    fun connectOneDrive(activity: Activity) {
        if (_connectingOneDrive.value) return
        viewModelScope.launch {
            _connectingOneDrive.value = true
            val token = OneDriveAuthManager.loginInteractive(activity)
            _isOneDriveConnected.value = (token != null)
            _connectingOneDrive.value = false
        }
    }

    /** Refresca el estado de conexión (llamar al volver al foco). */
    fun refreshOneDriveStatus() {
        _isOneDriveConnected.value = OneDriveAuthManager.isSignedIn()
    }

    fun onSyncClicked(context: Context) {
        if (_syncing.value) return
        
        viewModelScope.launch {
            _syncing.value = true
            _syncResult.value = null
            _syncSuccess.value = null
            _syncEmpty.value = null
            
            val result = com.gama.field.data.sync.SyncManager.exportAndSync(
                context = context,
                inventoryRepo = inventoryRepository,
                userRepo = userRepository
            )
            
            when (result) {
                is com.gama.field.data.sync.SyncResult.Success -> {
                    _syncSuccess.value = true
                }
                is com.gama.field.data.sync.SyncResult.Empty -> {
                    _syncEmpty.value = true
                }
                is com.gama.field.data.sync.SyncResult.Error -> {
                    _syncSuccess.value = false
                    _syncResult.value = result.message
                }
            }
            _syncing.value = false
        }
    }

    fun resetSyncResult() {
        _syncResult.value = null
        _syncSuccess.value = null
        _syncEmpty.value = null
    }
}
