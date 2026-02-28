package com.gama.field.ui.screens.inventory

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gama.field.data.model.InventoryItem
import com.gama.field.data.repository.InventoryRepository
import com.gama.field.utils.renamePhotosForRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class InventoryFormState(
    val fecha: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
    val nodo: String = "",
    val contrato: String = "",
    val municipio: String = "",
    val sector: String = "",
    val subestacion: String = "",
    val codigoLinea: String = "",
    val item: String = "",
    val estructura: String = "",
    val descripcion: String = "",
    val latitud: String = "",
    val longitud: String = "",
    val altitud: String = "",
    val material: String = "",
    val observaciones: String = "",
    val fotos: List<String> = emptyList(),
    val errors: Map<String, String> = emptyMap()
)

class InventoryViewModel(
    private val repository: InventoryRepository
) : ViewModel() {
    
    private val _formState = MutableStateFlow(InventoryFormState())
    val formState: StateFlow<InventoryFormState> = _formState

    val allInventory = repository.allInventory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess
    
    fun clearForm() {
        _formState.value = InventoryFormState()
    }

    fun updateField(field: String, value: String) {
        _formState.value = when (field) {
            "fecha" -> _formState.value.copy(fecha = value)
            "nodo" -> _formState.value.copy(nodo = value)
            "contrato" -> _formState.value.copy(contrato = value)
            "municipio" -> _formState.value.copy(municipio = value)
            "sector" -> _formState.value.copy(sector = value)
            "subestacion" -> _formState.value.copy(subestacion = value)
            "codigoLinea" -> _formState.value.copy(codigoLinea = value)
            "item" -> _formState.value.copy(item = value)
            "estructura" -> _formState.value.copy(estructura = value)
            "descripcion" -> _formState.value.copy(descripcion = value)
            "latitud" -> _formState.value.copy(latitud = value)
            "longitud" -> _formState.value.copy(longitud = value)
            "altitud" -> _formState.value.copy(altitud = value)
            "material" -> _formState.value.copy(material = value)
            "observaciones" -> _formState.value.copy(observaciones = value)
            else -> _formState.value
        }
    }
    
    fun addFoto(uri: String) {
        val currentFotos = _formState.value.fotos.toMutableList()
        currentFotos.add(uri)
        _formState.value = _formState.value.copy(fotos = currentFotos)
    }

    fun removeFoto(uri: String) {
        val currentFotos = _formState.value.fotos.toMutableList()
        currentFotos.remove(uri)
        _formState.value = _formState.value.copy(fotos = currentFotos)
    }

    fun saveInventory(context: Context? = null) {
        val state = _formState.value
        val errors = mutableMapOf<String, String>()
        
        if (state.nodo.isBlank()) {
            errors["nodo"] = "El nodo es obligatorio"
        }
        if (state.estructura.isBlank()) {
            errors["estructura"] = "La estructura es obligatoria"
        }
        
        if (errors.isNotEmpty()) {
            _formState.value = state.copy(errors = errors)
            return
        }
        
        viewModelScope.launch {
            val itemToInsert = InventoryItem(
                fecha = state.fecha,
                nodo = state.nodo,
                contrato = state.contrato,
                municipio = state.municipio,
                sector = state.sector,
                subestacion = state.subestacion,
                codigoLinea = state.codigoLinea,
                item = state.item,
                estructura = state.estructura,
                descripcion = state.descripcion,
                latitud = state.latitud,
                longitud = state.longitud,
                altitud = state.altitud,
                material = state.material,
                observaciones = state.observaciones,
                fotos = state.fotos
            )
            val insertedId = repository.insert(itemToInsert)
            
            // Renombrar fotos usando el consecutivo del registro como nombre base
            val fotosFinales = if (context != null && state.fotos.isNotEmpty()) {
                renamePhotosForRecord(context, state.fotos, insertedId)
            } else {
                state.fotos
            }

            // Sincronizar campo item con el ID generado y guardar fotos renombradas
            val itemWithSyncedId = itemToInsert.copy(
                id = insertedId,
                item = insertedId.toString(),
                fotos = fotosFinales
            )
            repository.update(itemWithSyncedId)
            
            clearForm()
            _saveSuccess.value = true
        }
    }
    
    fun resetSaveSuccess() {
        _saveSuccess.value = false
    }
}
