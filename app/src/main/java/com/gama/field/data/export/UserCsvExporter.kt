package com.gama.field.data.export

import android.content.Context
import com.gama.field.data.model.User
import java.io.File
import java.io.FileOutputStream

class UserCsvExporter : DataExporter<User> {
    override fun export(context: Context, items: List<User>, deviceId: String): File {
        val filename = "USUARIOS-$deviceId.csv"
        val file = FileExportUtils.safeFile(context, filename)
        FileOutputStream(file, false).bufferedWriter().use { out ->
            out.write("id;codigoUsuario;direccion;contador;marca;codigoNodo;acometida;fases;carga;tipoServicio;observaciones;createdAt")
            out.newLine()
            items.forEach { u ->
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
