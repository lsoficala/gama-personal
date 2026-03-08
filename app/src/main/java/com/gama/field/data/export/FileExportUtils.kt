package com.gama.field.data.export

import android.content.Context
import java.io.File

/**
 * Utilidades para la generación e interacción con archivos de exportación.
 */
object FileExportUtils {
    fun safeFile(context: Context, filename: String, subfolder: String? = null): File {
        var dir = context.getExternalFilesDir("exports") ?: context.filesDir
        if (subfolder != null) {
            dir = File(dir, subfolder)
        }
        if (!dir.exists()) dir.mkdirs()
        return File(dir, filename)
    }
}
