package com.gama.field.ui.screens.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.content.Context
import com.gama.field.data.model.User
import com.gama.field.data.repository.UserRepository
import com.gama.field.utils.renamePhotosForRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UserFormState(
    val codigoUsuario: String = "",
    val direccion: String = "",
    val contador: String = "",
    val marca: String = "",
    val codigoNodo: String = "",
    val acometida: String = "", // M, T, B
    val fases: List<String> = emptyList(), // A, B, C, N
    val carga: String = "",
    val tipoServicio: String = "", // R, C, I
    val observaciones: String = "",
    val fotos: List<String> = emptyList(),
    val errors: Map<String, String> = emptyMap()
)

class UsersViewModel(
    private val repository: UserRepository
) : ViewModel() {
    
    private val _formState = MutableStateFlow(UserFormState())
    val formState: StateFlow<UserFormState> = _formState

    val allUsers = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess
    
    fun clearForm() {
        _formState.value = UserFormState()
    }

    fun updateField(field: String, value: String) {
        _formState.value = when (field) {
            "codigoUsuario" -> _formState.value.copy(codigoUsuario = value)
            "direccion" -> _formState.value.copy(direccion = value)
            "contador" -> _formState.value.copy(contador = value)
            "marca" -> _formState.value.copy(marca = value)
            "acometida" -> _formState.value.copy(acometida = value)
            "codigoNodo" -> _formState.value.copy(codigoNodo = value)
            "carga" -> _formState.value.copy(carga = value)
            "tipoServicio" -> _formState.value.copy(tipoServicio = value)
            "observaciones" -> _formState.value.copy(observaciones = value)
            else -> _formState.value
        }
    }
    
    fun addFoto(foto: String) {
        val currentFotos = _formState.value.fotos
        _formState.value = _formState.value.copy(fotos = currentFotos + foto)
    }

    fun removeFoto(foto: String) {
        val currentFotos = _formState.value.fotos
        _formState.value = _formState.value.copy(fotos = currentFotos - foto)
    }
    
    fun toggleFase(fase: String) {
        val currentFases = _formState.value.fases
        val newFases = if (currentFases.contains(fase)) {
            currentFases - fase
        } else {
            currentFases + fase
        }
        _formState.value = _formState.value.copy(fases = newFases)
    }
    
    fun saveUser(context: Context? = null) {
        val state = _formState.value
        val errors = mutableMapOf<String, String>()
        
        if (state.codigoUsuario.isBlank()) {
            errors["codigoUsuario"] = "El código de usuario es obligatorio"
        }
        
        if (errors.isNotEmpty()) {
            _formState.value = state.copy(errors = errors)
            return
        }
        
        viewModelScope.launch {
            val user = User(
                codigoUsuario = state.codigoUsuario,
                direccion = state.direccion,
                contador = state.contador,
                marca = state.marca,
                codigoNodo = state.codigoNodo,
                acometida = state.acometida,
                fases = state.fases,
                carga = state.carga,
                tipoServicio = state.tipoServicio,
                observaciones = state.observaciones,
                fotos = state.fotos
            )
            val insertedId = repository.insert(user)
            
            // Renombrar fotos usando el ID del usuario como nombre base
            val fotosFinales = if (context != null && state.fotos.isNotEmpty()) {
                renamePhotosForRecord(context, state.fotos, insertedId)
            } else {
                state.fotos
            }
            
            if (fotosFinales != state.fotos) {
                // Update user with renamed photos
                val updatedUser = user.copy(id = insertedId, fotos = fotosFinales)
                repository.update(updatedUser)
            }
            
            clearForm()
            _saveSuccess.value = true
        }
    }
    
    fun resetSaveSuccess() {
        _saveSuccess.value = false
    }
}
