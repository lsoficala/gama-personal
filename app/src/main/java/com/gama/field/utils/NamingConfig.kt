package com.gama.field.utils

/**
 * NamingConfig: Fuente única de verdad para todas las convenciones de nomenclatura
 * de archivos, carpetas y fotos en Gama.
 *
 * Principios aplicados:
 *  - Single Responsibility: Solo maneja nombres, sin lógica de negocio ni Android.
 *  - Open/Closed: Agregar un nuevo tipo de exportación no requiere tocar los existentes.
 *  - DRY: Todos los prefijos y separadores están en un solo lugar.
 */
object NamingConfig {

    // ──────────────────────────────────────────
    // Prefijos
    // ──────────────────────────────────────────
    const val PREFIX_INVENTORY = "INVENTARIO_ND_"
    const val PREFIX_USERS     = "USUARIOS_ND_"

    // ──────────────────────────────────────────
    // Separadores
    // ──────────────────────────────────────────
    private const val SEP = "_"

    // ──────────────────────────────────────────
    // Carpeta de destino
    // ──────────────────────────────────────────

    /**
     * Genera el nombre de la carpeta de sincronización.
     * Formato: YYMMDD_NombreUsuario  (ej: "260307_Nelson")
     *
     * @param date  Fecha en formato YYMMDD (ej: "260307")
     * @param username Nombre del usuario autenticado (ej: "Nelson")
     */
    fun folderName(date: String, username: String): String =
        "${date}${SEP}${username}"

    // ──────────────────────────────────────────
    // Nombres de archivo – Inventario
    // ──────────────────────────────────────────

    /**
     * Nombre del archivo de inventario.
     * Formato: INVENTARIO_ND_{nodo}.csv|xlsx  (ej: "INVENTARIO_ND_123456.xlsx")
     *
     * @param nodo      Código del nodo del inventario
     * @param extension Extensión sin punto ("csv" o "xlsx")
     */
    fun inventoryFileName(nodo: String, extension: String): String =
        "${PREFIX_INVENTORY}${nodo}.${extension}"

    // ──────────────────────────────────────────
    // Nombres de fotos – Inventario
    // ──────────────────────────────────────────

    /**
     * Nombre de una foto de inventario.
     * Formato: INVENTARIO_ND_{nodo}_{estructura}_{consec:02d}.jpg
     * Ej: "INVENTARIO_ND_123456_T1_01.jpg"
     *
     * @param nodo        Código del nodo
     * @param estructura  Valor del campo estructura del ítem
     * @param consecutivo Número de foto en orden cronológico (1-based)
     */
    fun inventoryPhotoName(nodo: String, estructura: String, consecutivo: Int): String =
        "${PREFIX_INVENTORY}${nodo}${SEP}${estructura}${SEP}${consecutivo.toString().padStart(2, '0')}.jpg"

    // ──────────────────────────────────────────
    // Nombres de archivo – Usuarios
    // ──────────────────────────────────────────

    /**
     * Nombre del archivo de usuarios.
     * Formato: USUARIOS_ND_{nodo}_{transformador}_{contador}_{consec:02d}.csv|xlsx
     * Ej: "USUARIOS_ND_123456_12345_C1234.xlsx"
     *
     * @param nodo          Código del nodo
     * @param transformador Código del transformador (campo `transformador` del usuario)
     * @param contador      Código del contador
     * @param consecutivo   Número de ítem en orden (1-based)
     * @param extension     Extensión sin punto ("csv" o "xlsx")
     */
    fun userFileName(nodo: String, transformador: String, contador: String, consecutivo: Int, extension: String): String =
        "${PREFIX_USERS}${nodo}${SEP}${transformador}${SEP}${contador}${SEP}${consecutivo.toString().padStart(2, '0')}.${extension}"

    // ──────────────────────────────────────────
    // Nombres de fotos – Usuarios
    // ──────────────────────────────────────────

    /**
     * Nombre de una foto de usuario.
     * Formato: USUARIOS_ND_{nodo}_{transformador}_{contador}_{consec:02d}.jpg
     * Ej: "USUARIOS_ND_123456_12345_C1234_01.jpg"
     *
     * @param nodo          Código del nodo
     * @param transformador Código del transformador
     * @param contador      Código del contador
     * @param consecutivo   Número de foto en orden (1-based)
     */
    fun userPhotoName(nodo: String, transformador: String, contador: String, consecutivo: Int): String =
        "${PREFIX_USERS}${nodo}${SEP}${transformador}${SEP}${contador}${SEP}${consecutivo.toString().padStart(2, '0')}.jpg"

    // ──────────────────────────────────────────
    // Utilidad de fecha
    // ──────────────────────────────────────────

    /**
     * Formatea la fecha de hoy en YYMMDD para usar en el nombre de la carpeta.
     */
    fun todayDateYYMMDD(): String {
        val cal = java.util.Calendar.getInstance()
        val yy = (cal.get(java.util.Calendar.YEAR) % 100).toString().padStart(2, '0')
        val mm = (cal.get(java.util.Calendar.MONTH) + 1).toString().padStart(2, '0')
        val dd = cal.get(java.util.Calendar.DAY_OF_MONTH).toString().padStart(2, '0')
        return "$yy$mm$dd"
    }
}
