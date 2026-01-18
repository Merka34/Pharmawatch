package com.booblitic.pharmawatch.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicamentos")
data class Medicamento(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val descripcion: String,
    val hora: String, // Formato HH:mm (ej: "08:30") - hora inicial o única
    val dosis: String, // ej: "500mg"
    val notas: String = "",
    
    // Nuevos campos para repetición
    val intervalo: Int = 0, // Cada cuántas horas (0 = solo una vez al día)
    val ultimaToma: Long = System.currentTimeMillis(), // Timestamp de última toma
    val duracionDias: Int = -1, // -1 = indefinido, >0 = días de tratamiento
    val fechaInicio: Long = System.currentTimeMillis(), // Fecha de inicio del tratamiento
    
    val activo: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
