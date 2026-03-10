package com.gama.field.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val transformador: String,       // antes: codigoUsuario
    val direccion: String,
    val contador: String,
    val marca: String,
    val acometida: String, // M, T, B
    val fases: List<String>, // A, B, C, N
    val carga: String,
    val tipoServicio: String, // R, C, I
    val observaciones: String,
    val fotos: List<String> = emptyList(),
    val codigoNodo: String = "",
    val estado: String = "PENDIENTE",
    val createdAt: Long = System.currentTimeMillis()
)

// Converters para la lista de fases
class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        val listType = object : TypeToken<List<String>>() {}.type
        return Gson().fromJson(value, listType)
    }
}
