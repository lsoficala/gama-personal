package com.gama.field.data.export

import android.content.Context
import com.gama.field.data.model.User
import com.gama.field.utils.NamingConfig
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream

class UserExcelExporter : DataExporter<User> {
    override fun export(context: Context, items: List<User>, deviceId: String, folderName: String?): File {
        val first = items.firstOrNull()
        val nodo = first?.codigoNodo ?: "ND"
        val transformador = first?.transformador ?: "TR"
        val contador = first?.contador ?: "CT"
        
        val filename = NamingConfig.userFileName(nodo, transformador, contador, 1, "xlsx")
        val file = FileExportUtils.safeFile(context, filename, folderName)
        
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Usuarios")
        
        val headers = listOf("id", "transformador", "direccion", "contador", "marca", "codigoNodo", "acometida", "fases", "carga", "tipoServicio", "observaciones", "createdAt", "fotos")
        
        val headerRow = sheet.createRow(0)
        headers.forEachIndexed { index, header ->
            headerRow.createCell(index).setCellValue(header)
        }
        
        items.forEachIndexed { rowIndex, u ->
            val row = sheet.createRow(rowIndex + 1)
            val fases = u.fases.joinToString(separator = ",")
            
            // Build photo names using NamingConfig
            val fotoNames = u.fotos.mapIndexed { photoIndex, _ ->
                NamingConfig.userPhotoName(u.codigoNodo, u.transformador, u.contador, photoIndex + 1)
            }.joinToString(separator = ", ")

            val values = listOf(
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
            )
            
            values.forEachIndexed { colIndex, value ->
                row.createCell(colIndex).setCellValue(value?.toString() ?: "")
            }
        }
        
        FileOutputStream(file, false).use { out ->
            workbook.write(out)
        }
        workbook.close()
        
        return file
    }
}
