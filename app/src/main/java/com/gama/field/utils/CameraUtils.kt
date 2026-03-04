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

fun addWatermarkToImage(context: Context, uri: Uri, info: List<String>) {
    try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return
        val originalBitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
        inputStream.close()

        if (originalBitmap == null) return

        val mutableBitmap = originalBitmap.copy(android.graphics.Bitmap.Config.ARGB_8888, true)
        val canvas = android.graphics.Canvas(mutableBitmap)
        
        val paint = android.graphics.Paint().apply {
            color = android.graphics.Color.YELLOW
            textSize = mutableBitmap.width * 0.04f // Increased to 4% of width
            isAntiAlias = true
            setShadowLayer(10f, 0f, 0f, android.graphics.Color.BLACK)
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
        }

        val padding = mutableBitmap.width * 0.03f
        val lineHeight = paint.textSize * 1.3f
        
        // Calculate text block height
        val textBlockHeight = info.size * lineHeight + padding // extra padding
        
        // Draw background rectangle for better contrast
        val bgPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.argb(120, 0, 0, 0) // Semi-transparent black
            style = android.graphics.Paint.Style.FILL
        }
        
        val bgRect = android.graphics.RectF(
            0f,
            mutableBitmap.height - textBlockHeight - padding,
            mutableBitmap.width.toFloat(),
            mutableBitmap.height.toFloat()
        )
        canvas.drawRect(bgRect, bgPaint)
        
        // Start drawing from bottom-left
        var y = mutableBitmap.height - padding - (info.size * lineHeight) + lineHeight
        
        for (line in info) {
            canvas.drawText(line, padding, y, paint)
            y += lineHeight
        }

        val outputStream = context.contentResolver.openOutputStream(uri)
        outputStream?.use { stream ->
            mutableBitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, stream)
        }
        
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
