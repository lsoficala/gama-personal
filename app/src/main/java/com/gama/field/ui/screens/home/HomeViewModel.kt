package com.gama.field.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gama.field.data.repository.InventoryRepository
import com.gama.field.data.repository.UserRepository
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
    
    fun onSyncClicked() {
        // Implementación futura para sincronización
    }
}
