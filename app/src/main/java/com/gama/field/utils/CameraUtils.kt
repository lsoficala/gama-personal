package com.gama.field.utils

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import android.provider.Settings
import com.gama.field.data.model.InventoryPhoto
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.util.Log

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

fun getDeviceId(context: Context): String {
    return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown"
}

/**
 * Renames physical photo files using the inserted record ID as base name.
 * Single photo: "{id}.jpg"
 * Multiple photos: "{id}_1.jpg", "{id}_2.jpg", ...
 * Returns updated "name|uri" entries.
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
        } catch (_: Exception) {
            photoData
        }
    }
}

fun processInventoryPhotos(
    context: Context,
    fotos: List<String>,
    nodo: String,
    itemId: String
): List<InventoryPhoto> {
    Log.d("GAMA_PHOTO_DBG", "Starting processInventoryPhotos for item $itemId with ${fotos.size} photos")
    if (fotos.isEmpty()) return emptyList()
    
    val timeFormat = SimpleDateFormat("yyMMdd-HHmmss", Locale.getDefault())
    val deviceId = getDeviceId(context)
    val safeNodo = nodo.replace(Regex("[^a-zA-Z0-9_-]"), "_")
    
    val targetDir = File(context.getExternalFilesDir(null), "fotosGama")
    Log.d("GAMA_PHOTO_DBG", "Target directory is: ${targetDir.absolutePath}")
    if (!targetDir.exists()) {
        val created = targetDir.mkdirs()
        Log.d("GAMA_PHOTO_DBG", "Target dir created: $created")
    }

    val inventoryPhotos = mutableListOf<InventoryPhoto>()

    fotos.forEachIndexed { index, photoData ->
        Log.d("GAMA_PHOTO_DBG", "Processing photoData: $photoData")
        val parts = photoData.split("|", limit = 2)
        val name = parts.getOrNull(0) ?: photoData
        val uriString = parts.getOrNull(1) ?: return@forEachIndexed
        
        try {
            val uri = Uri.parse(uriString)
            // sumamos segundos basados en el indice para evitar nombres duplicados
            val captureTime = Date(System.currentTimeMillis() + index * 1000)
            val dateStr = timeFormat.format(captureTime)
            
            val newFileName = "$safeNodo-$deviceId-$dateStr-$itemId.jpg"
            val newFile = File(targetDir, newFileName)
            Log.d("GAMA_PHOTO_DBG", "New file path: ${newFile.absolutePath}")
            
            // Usar contentResolver para leer con seguridad los datos enviados desde un content URI
            context.contentResolver.openInputStream(uri)?.use { input ->
                newFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            
            Log.d("GAMA_PHOTO_DBG", "File copied. exists=${newFile.exists()}, length=${newFile.length()}")
            
            if (newFile.exists() && newFile.length() > 0) {
                // Borrar archivo original de la memoria interna
                try {
                    val originalFilename = uri.lastPathSegment
                    if (originalFilename != null) {
                        val originalFile = File(context.filesDir, "Pictures/$originalFilename")
                        if (originalFile.exists()) {
                            originalFile.delete()
                        }
                    }
                } catch (e: Exception) {
                    Log.e("GAMA_PHOTO_DBG", "Could not delete original file", e)
                }
                
                val newInventoryPhoto = InventoryPhoto(
                    item = itemId,
                    nodo = nodo,
                    consecutivo = index + 1,
                    nombreArchivo = newFileName,
                    rutaArchivo = newFile.absolutePath
                )
                Log.d("GAMA_PHOTO_DBG", "Adding InventoryPhoto record: $newInventoryPhoto")
                inventoryPhotos.add(newInventoryPhoto)
            } else {
                Log.w("GAMA_PHOTO_DBG", "New file is empty or does not exist, skipping rename")
            }
        } catch (e: Exception) {
            Log.e("GAMA_PHOTO_DBG", "Exception processing photo", e)
        }
    }
    return inventoryPhotos
}

/**
 * Backward-compatible alias kept for teammates with older ViewModels.
 * Delegates to renamePhotosForRecord to keep a single naming behavior.
 */
fun processInventoryPhotos(context: Context, fotos: List<String>, recordId: Long): List<String> {
    return renamePhotosForRecord(context, fotos, recordId)
}

/**
 * Overload for legacy call sites that still pass the record ID as string.
 */
fun processInventoryPhotos(context: Context, fotos: List<String>, recordId: String): List<String> {
    val id = recordId.toLongOrNull() ?: return fotos
    return renamePhotosForRecord(context, fotos, id)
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


