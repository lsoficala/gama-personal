package com.gama.field.ui.screens.inventory

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gama.field.data.model.InventoryItem
import com.gama.field.data.repository.InventoryRepository
import com.gama.field.data.repository.PhotoRepository
import com.gama.field.utils.processInventoryPhotos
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
    val cantidad: String = "",
    val latitud: String = "",
    val longitud: String = "",
    val altitud: String = "",
    val latitudFin: String = "",
    val longitudFin: String = "",
    val altitudFin: String = "",
    val material: String = "",
    val fasesAlimentacion: String = "",
    val calibreConductorR: String = "",
    val calibreConductorS: String = "",
    val calibreConductorT: String = "",
    val calibreConductorN: String = "",
    val tipoConductor: String = "",
    val sistemaPuestaATierra: String = "",
    val senalizacionSeguridad: String = "",
    val alturaApoyo: String = "",
    val resistenciaRuptura: String = "",
    val funcionEstructura: String = "",
    val tipoConexion: String = "",
    val serieEquipos: String = "",
    val marca: String = "",
    val capacidadNominal: String = "",
    val ubicacionMontaje: String = "",
    val observaciones: String = "",
    val fotos: List<String> = emptyList(),
    val errors: Map<String, String> = emptyMap()
)

class InventoryViewModel(
    private val repository: InventoryRepository,
    private val photoRepository: PhotoRepository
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
            "cantidad" -> _formState.value.copy(cantidad = value)
            "latitud" -> _formState.value.copy(latitud = value)
            "longitud" -> _formState.value.copy(longitud = value)
            "altitud" -> _formState.value.copy(altitud = value)
            "latitudFin" -> _formState.value.copy(latitudFin = value)
            "longitudFin" -> _formState.value.copy(longitudFin = value)
            "altitudFin" -> _formState.value.copy(altitudFin = value)
            "material" -> _formState.value.copy(material = value)
            "fasesAlimentacion" -> _formState.value.copy(fasesAlimentacion = value)
            "calibreConductorR" -> _formState.value.copy(calibreConductorR = value)
            "calibreConductorS" -> _formState.value.copy(calibreConductorS = value)
            "calibreConductorT" -> _formState.value.copy(calibreConductorT = value)
            "calibreConductorN" -> _formState.value.copy(calibreConductorN = value)
            "tipoConductor" -> _formState.value.copy(tipoConductor = value)
            "sistemaPuestaATierra" -> _formState.value.copy(sistemaPuestaATierra = value)
            "senalizacionSeguridad" -> _formState.value.copy(senalizacionSeguridad = value)
            "alturaApoyo" -> _formState.value.copy(alturaApoyo = value)
            "resistenciaRuptura" -> _formState.value.copy(resistenciaRuptura = value)
            "funcionEstructura" -> _formState.value.copy(funcionEstructura = value)
            "tipoConexion" -> _formState.value.copy(tipoConexion = value)
            "serieEquipos" -> _formState.value.copy(serieEquipos = value)
            "marca" -> _formState.value.copy(marca = value)
            "capacidadNominal" -> _formState.value.copy(capacidadNominal = value)
            "ubicacionMontaje" -> _formState.value.copy(ubicacionMontaje = value)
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
            val nextItemNum = (allInventory.value.size + 1).toString()
            
            val itemToInsert = InventoryItem(
                fecha = state.fecha,
                nodo = state.nodo,
                contrato = state.contrato,
                municipio = state.municipio,
                sector = state.sector,
                subestacion = state.subestacion,
                codigoLinea = state.codigoLinea,
                item = nextItemNum,
                estructura = state.estructura,
                descripcion = state.descripcion,
                cantidad = state.cantidad,
                latitud = state.latitud,
                longitud = state.longitud,
                altitud = state.altitud,
                latitudFin = state.latitudFin,
                longitudFin = state.longitudFin,
                altitudFin = state.altitudFin,
                material = state.material,
                fasesAlimentacion = state.fasesAlimentacion,
                calibreConductorR = state.calibreConductorR,
                calibreConductorS = state.calibreConductorS,
                calibreConductorT = state.calibreConductorT,
                calibreConductorN = state.calibreConductorN,
                tipoConductor = state.tipoConductor,
                sistemaPuestaATierra = state.sistemaPuestaATierra,
                senalizacionSeguridad = state.senalizacionSeguridad,
                alturaApoyo = state.alturaApoyo,
                resistenciaRuptura = state.resistenciaRuptura,
                funcionEstructura = state.funcionEstructura,
                tipoConexion = state.tipoConexion,
                serieEquipos = state.serieEquipos,
                marca = state.marca,
                capacidadNominal = state.capacidadNominal,
                ubicacionMontaje = state.ubicacionMontaje,
                observaciones = state.observaciones,
                fotos = emptyList() // Guardamos temporalmente vacío
            )
            val insertedId = repository.insert(itemToInsert)
            
            val inventoryPhotos = if (context != null && state.fotos.isNotEmpty()) {
                com.gama.field.utils.processInventoryPhotos(
                    context, state.fotos, state.nodo, state.estructura, nextItemNum
                )
            } else {
                emptyList()
            }

            inventoryPhotos.forEach { photoRepository.insertPhoto(it) }

            // Sincronizar el ID generado y guardar los nombres reales de las fotos
            val finalPhotoNames = inventoryPhotos.map { it.nombreArchivo }
            val itemWithSyncedId = itemToInsert.copy(
                id = insertedId,
                fotos = finalPhotoNames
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
