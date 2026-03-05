package com.gama.field.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inventory_photos")
data class InventoryPhoto(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val item: String, // identificador de registro inventario
    val nodo: String, // Necesario para renombrar fotos según el requerimiento: Nodo - Id - Fecha - Consecutivo
    val consecutivo: Int, // consecutivo del registro en la tabla que siempre inicia con 1
    val nombreArchivo: String, // el nombre del archivo
    val rutaArchivo: String, // y la ruta donde se encuentra el archivo
    val syncStatus: String = "PENDIENTE",
    val createdAt: Long = System.currentTimeMillis()
)
