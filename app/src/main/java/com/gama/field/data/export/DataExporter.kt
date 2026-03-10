package com.gama.field.data.export

import android.content.Context
import java.io.File

/**
 * Interfaz genérica para la exportación de datos (SOLID - Abierto/Cerrado).
 */
interface DataExporter<T> {
    /**
     * Exporta una lista de datos a un archivo específico.
     * @param context Contexto de la aplicación
     * @param items Lista de elementos a exportar
     * @param deviceId Identificador del dispositivo para nombrar el archivo
     * @return El archivo generado
     */
    fun export(context: Context, items: List<T>, deviceId: String, folderName: String? = null): File
}
