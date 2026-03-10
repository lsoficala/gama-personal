package com.gama.field.data.export

import android.content.Context
import com.gama.field.data.model.InventoryItem
import com.gama.field.utils.NamingConfig
import java.io.File
import java.io.FileOutputStream

class InventoryCsvExporter : DataExporter<InventoryItem> {
    override fun export(context: Context, items: List<InventoryItem>, deviceId: String, folderName: String?): File {
        val nodo = items.firstOrNull()?.nodo ?: "ND"
        val filename = NamingConfig.inventoryFileName(nodo, "csv")
        val file = FileExportUtils.safeFile(context, filename, folderName)
        FileOutputStream(file, false).bufferedWriter().use { out ->
            out.write("fecha;nodo;contrato;municipio;sector;subestacion;codigoLinea;item;estructura;descripcion;cantidad;latitud;longitud;altitud;latitudFin;longitudFin;altitudFin;material;fasesAlimentacion;calibreConductorR;calibreConductorS;calibreConductorT;calibreConductorN;tipoConductor;sistemaPuestaATierra;senalizacionSeguridad;alturaApoyo;resistenciaRuptura;funcionEstructura;tipoConexion;serieEquipos;marca;capacidadNominal;ubicacionMontaje;observaciones;createdAt;fotos")
            out.newLine()
            items.forEachIndexed { index, it ->
                val consecutiveItem = index + 1
                // Build photo names using NamingConfig
                val fotoNames = it.fotos.mapIndexed { photoIndex, _ ->
                    NamingConfig.inventoryPhotoName(it.nodo, it.estructura, photoIndex + 1)
                }.joinToString(separator = ", ")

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
                    it.cantidad,
                    it.latitud,
                    it.longitud,
                    it.altitud,
                    it.latitudFin,
                    it.longitudFin,
                    it.altitudFin,
                    it.material,
                    it.fasesAlimentacion,
                    it.calibreConductorR,
                    it.calibreConductorS,
                    it.calibreConductorT,
                    it.calibreConductorN,
                    it.tipoConductor,
                    it.sistemaPuestaATierra,
                    it.senalizacionSeguridad,
                    it.alturaApoyo,
                    it.resistenciaRuptura,
                    it.funcionEstructura,
                    it.tipoConexion,
                    it.serieEquipos,
                    it.marca,
                    it.capacidadNominal,
                    it.ubicacionMontaje,
                    it.observaciones,
                    it.createdAt,
                    fotoNames
                ).joinToString(separator = ";")
                out.write(line)
                out.newLine()
            }
        }
        return file
    }
}
