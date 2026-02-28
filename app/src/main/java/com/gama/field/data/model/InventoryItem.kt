package com.gama.field.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "inventory")
data class InventoryItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fecha: String,
    val nodo: String,
    val contrato: String,
    val municipio: String,
    val sector: String,
    val subestacion: String,
    val codigoLinea: String,
    val item: String,
    val estructura: String,
    val descripcion: String,          // dropdown: Apoyo, Vano de red, Transformador...
    val cantidad: String = "",        // Cantidad (Unidad-Longitud-Vano/Fase)
    val latitud: String,              // Latitud-Inicio
    val longitud: String,             // Longitud-Inicio
    val altitud: String = "",         // Altitud-Inicio
    val latitudFin: String = "",      // Latitud-Fin
    val longitudFin: String = "",     // Longitud-Fin
    val altitudFin: String = "",      // Altitud-Fin
    val material: String,             // dropdown: ALUMINIO, CONCRETO...
    val fasesAlimentacion: String = "",   // dropdown: A,B,AB,ABC,ABCN...
    val calibreConductorR: String = "",  // dropdown: AWG/kcmil
    val calibreConductorS: String = "",
    val calibreConductorT: String = "",
    val calibreConductorN: String = "",
    val tipoConductor: String = "",    // dropdown: ACSR, AAAC...
    val sistemaPuestaATierra: String = "",  // dropdown: SI, NO
    val senalizacionSeguridad: String = "", // dropdown: SI, NO
    val alturaApoyo: String = "",     // dropdown: 8, 10, 12, 14
    val resistenciaRuptura: String = "", // dropdown: 510, 750...
    val funcionEstructura: String = "",  // dropdown: RETENCION, SUSPENSION
    val tipoConexion: String = "",    // dropdown: MONOFASICO, BIFASICO, TRIFASICO
    val serieEquipos: String = "",    // Serie del equipo
    val marca: String = "",           // dropdown: ABB, MAGNETRON...
    val capacidadNominal: String = "",// dropdown: KVA del transformador
    val ubicacionMontaje: String = "", // dropdown: Aéreo, Pedestal, Subestación
    val observaciones: String,
    val estado: String = "PENDIENTE",
    val fotos: List<String> = emptyList(), // URIs de evidencia fotográfica
    val createdAt: Long = System.currentTimeMillis()
)
