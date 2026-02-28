package com.gama.field.utils

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Context.createImageFile(): File {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val imageFileName = "JPEG_" + timeStamp + "_"
    val storageDir = File(filesDir, "Pictures")
    if (!storageDir.exists()) {
        storageDir.mkdirs()
    }
    return File.createTempFile(
        imageFileName,
        ".jpg",
        storageDir
    )
}

fun Context.getUriForFile(file: File): Uri {
    return FileProvider.getUriForFile(
        this,
        "${packageName}.fileprovider",
        file
    )
}

/**
 * Renombra los archivos físicos de fotos usando el ID del registro como base.
 * Si hay una sola foto: "{id}.jpg"
 * Si hay varias: "{id}_1.jpg", "{id}_2.jpg", ...
 * Devuelve la lista actualizada con los nuevos URIs.
 */
fun renamePhotosForRecord(context: Context, fotos: List<String>, recordId: Long): List<String> {
    if (fotos.isEmpty()) return fotos
    val picturesDir = File(context.filesDir, "Pictures")
    val useSuffix = fotos.size > 1
    return fotos.mapIndexed { index, photoData ->
        val parts = photoData.split("|", limit = 2)
        val name = parts.getOrNull(0) ?: photoData
        val uriString = parts.getOrNull(1) ?: return@mapIndexed photoData
        try {
            val uri = Uri.parse(uriString)
            // El último segmento del URI de FileProvider es el nombre del archivo
            val originalFilename = uri.lastPathSegment ?: return@mapIndexed photoData
            val originalFile = File(picturesDir, originalFilename)
            val suffix = if (useSuffix) "_${index + 1}" else ""
            val newFile = File(picturesDir, "${recordId}${suffix}.jpg")
            if (originalFile.exists() && originalFile.renameTo(newFile)) {
                val newUri = context.getUriForFile(newFile)
                "$name|$newUri"
            } else {
                photoData
            }
        } catch (e: Exception) {
            photoData
        }
    }
}
