package com.gama.field.data.export

import android.content.Context
import com.gama.field.data.model.InventoryItem
import com.gama.field.utils.NamingConfig
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream

class InventoryExcelExporter : DataExporter<InventoryItem> {
    override fun export(context: Context, items: List<InventoryItem>, deviceId: String, folderName: String?): File {
        val nodo = items.firstOrNull()?.nodo ?: "ND"
        val filename = NamingConfig.inventoryFileName(nodo, "xlsx")
        val file = FileExportUtils.safeFile(context, filename, folderName)
        
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Inventario")
        
        val headers = listOf("fecha", "nodo", "contrato", "municipio", "sector", "subestacion", "codigoLinea", "item", "estructura", "descripcion", "cantidad", "latitud", "longitud", "altitud", "latitudFin", "longitudFin", "altitudFin", "material", "fasesAlimentacion", "calibreConductorR", "calibreConductorS", "calibreConductorT", "calibreConductorN", "tipoConductor", "sistemaPuestaATierra", "senalizacionSeguridad", "alturaApoyo", "resistenciaRuptura", "funcionEstructura", "tipoConexion", "serieEquipos", "marca", "capacidadNominal", "ubicacionMontaje", "observaciones", "createdAt", "fotos")
        
        val headerRow = sheet.createRow(0)
        headers.forEachIndexed { index, header ->
            headerRow.createCell(index).setCellValue(header)
        }
        
        items.forEachIndexed { rowIndex, item ->
            val row = sheet.createRow(rowIndex + 1)
            val consecutiveItem = rowIndex + 1
            
            val values = listOf(
                item.fecha,
                item.nodo,
                item.contrato,
                item.municipio,
                item.sector,
                item.subestacion,
                item.codigoLinea,
                consecutiveItem.toString(),
                item.estructura,
                item.descripcion,
                item.cantidad,
                item.latitud,
                item.longitud,
                item.altitud,
                item.latitudFin,
                item.longitudFin,
                item.altitudFin,
                item.material,
                item.fasesAlimentacion,
                item.calibreConductorR,
                item.calibreConductorS,
                item.calibreConductorT,
                item.calibreConductorN,
                item.tipoConductor,
                item.sistemaPuestaATierra,
                item.senalizacionSeguridad,
                item.alturaApoyo,
                item.resistenciaRuptura,
                item.funcionEstructura,
                item.tipoConexion,
                item.serieEquipos,
                item.marca,
                item.capacidadNominal,
                item.ubicacionMontaje,
                item.observaciones,
                item.createdAt,
                item.fotos.joinToString(separator = ", ")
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
