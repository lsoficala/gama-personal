package com.gama.field.data.export

import android.content.Context
import com.gama.field.data.model.User
import com.gama.field.utils.NamingConfig
import java.io.File
import java.io.FileOutputStream

class UserCsvExporter : DataExporter<User> {
    override fun export(context: Context, items: List<User>, deviceId: String, folderName: String?): File {
        val first = items.firstOrNull()
        val nodo = first?.codigoNodo ?: "ND"
        val transformador = first?.transformador ?: "TR"
        val contador = first?.contador ?: "CT"
        
        val filename = NamingConfig.userFileName(nodo, transformador, contador, 1, "csv")
        val file = FileExportUtils.safeFile(context, filename, folderName)
        FileOutputStream(file, false).bufferedWriter().use { out ->
            out.write("id;transformador;direccion;contador;marca;codigoNodo;acometida;fases;carga;tipoServicio;observaciones;createdAt;fotos")
            out.newLine()
            items.forEachIndexed { index, u ->
                val fases = u.fases.joinToString(separator = ",")
                
                // Build photo names using NamingConfig
                val fotoNames = u.fotos.mapIndexed { photoIndex, _ ->
                    NamingConfig.userPhotoName(u.codigoNodo, u.transformador, u.contador, photoIndex + 1)
                }.joinToString(separator = ", ")

                val line = listOf(
                    u.id,
                    u.transformador,
                    u.direccion,
                    u.contador,
                    u.marca,
                    u.codigoNodo,
                    u.acometida,
                    fases,
                    u.carga,
                    u.tipoServicio,
                    u.observaciones,
                    u.createdAt,
                    fotoNames
                ).joinToString(separator = ";")
                out.write(line)
                out.newLine()
            }
        }
        return file
    }
}
