package com.gama.field.data.export

import android.content.Context
import android.os.Environment
import com.gama.field.data.model.InventoryItem
import com.gama.field.data.model.User
import java.io.File
import java.io.FileOutputStream

object CsvGenerator {
    private fun safeFile(context: Context, filename: String): File {
        val dir = context.getExternalFilesDir("exports") ?: context.filesDir
        if (!dir.exists()) dir.mkdirs()
        return File(dir, filename)
    }

    fun generateInventoryCsv(context: Context, items: List<InventoryItem>, deviceId: String): File {
        val filename = "INVENTARIO-$deviceId.csv"
        val file = safeFile(context, filename)
        FileOutputStream(file, false).bufferedWriter().use { out ->
            // header
            out.write("fecha;nodo;contrato;municipio;sector;subestacion;codigoLinea;item;estructura;descripcion;latitud;longitud;altitud;material;observaciones;createdAt")
            out.newLine()
            items.forEachIndexed { index, it ->
                val consecutiveItem = index + 1
                val line = listOf(
                    it.fecha,
                    it.nodo,
                    it.contrato,
                    it.municipio,
                    it.sector,
                    it.subestacion,
                    it.codigoLinea,
                    consecutiveItem.toString(),
                    it.estructura,
                    it.descripcion,
                    it.latitud,
                    it.longitud,
                    it.altitud,
                    it.material,
                    it.observaciones,
                    it.createdAt
                ).joinToString(separator = ";")
                out.write(line)
                out.newLine()
            }
        }
        return file
    }

    fun generateUsersCsv(context: Context, users: List<User>, deviceId: String): File {
        val filename = "USUARIOS-$deviceId.csv"
        val file = safeFile(context, filename)
        FileOutputStream(file, false).bufferedWriter().use { out ->
            out.write("id;codigoUsuario;direccion;contador;marca;codigoNodo;acometida;fases;carga;tipoServicio;observaciones;createdAt")
            out.newLine()
            users.forEach { u ->
                val fases = u.fases.joinToString(separator = ",")
                val line = listOf(
                    u.id,
                    u.codigoUsuario,
                    u.direccion,
                    u.contador,
                    u.marca,
                    u.codigoNodo,
                    u.acometida,
                    fases,
                    u.carga,
                    u.tipoServicio,
                    u.observaciones,
                    u.createdAt
                ).joinToString(separator = ";")
                out.write(line)
                out.newLine()
            }
        }
        return file
    }
}
