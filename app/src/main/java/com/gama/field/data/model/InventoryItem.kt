package com.gama.field.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "inventory")
data class InventoryItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fecha: String,
    val nodo: String,
    val contrato: String,
    val municipio: String,
    val sector: String,
    val subestacion: String,
    val codigoLinea: String,
    val item: String,
    val estructura: String,
    val descripcion: String,
    val latitud: String,
    val longitud: String,
    val altitud: String = "",
    val material: String,
    val observaciones: String,
    val estado: String = "PENDIENTE",
    val fotos: List<String> = emptyList(), // URIs de evidencia fotográfica
    val createdAt: Long = System.currentTimeMillis()
)
