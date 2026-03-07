package com.gama.field.data.export

import android.content.Context
import java.io.File

/**
 * Utilidades para la generación e interacción con archivos de exportación.
 */
object FileExportUtils {
    fun safeFile(context: Context, filename: String): File {
        val dir = context.getExternalFilesDir("exports") ?: context.filesDir
        if (!dir.exists()) dir.mkdirs()
        return File(dir, filename)
    }
}
