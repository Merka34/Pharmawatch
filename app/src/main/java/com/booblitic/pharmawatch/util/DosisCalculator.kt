package com.booblitic.pharmawatch.util

import com.booblitic.pharmawatch.data.Medicamento
import java.util.Calendar

data class ProximaDosis(
    val hora: String,
    val fecha: Long, // timestamp
    val minutos: Int, // minutos restantes
    val horas: Int, // horas completas
    val esHoy: Boolean
)

object DosisCalculator {
    
    /**
     * Calcula la próxima dosis basada en el medicamento
     */
    fun calcularProximaDosis(medicamento: Medicamento): ProximaDosis? {
        // Si está vencido, devuelve null
        if (!estaActivo(medicamento)) {
            return null
        }
        
        val ahora = Calendar.getInstance()
        val ultimaToma = Calendar.getInstance().apply {
            timeInMillis = medicamento.ultimaToma
        }
        
        val proximaToma = if (medicamento.intervalo > 0) {
            // Tiene repetición cada X horas
            Calendar.getInstance().apply {
                timeInMillis = medicamento.ultimaToma
                add(Calendar.HOUR_OF_DAY, medicamento.intervalo)
            }
        } else {
            // Sin repetición, solo toma la hora especificada
            val partes = medicamento.hora.split(":")
            Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, partes[0].toInt())
                set(Calendar.MINUTE, partes[1].toInt())
                set(Calendar.SECOND, 0)
                
                // Si ya pasó, es para mañana
                if (timeInMillis <= ahora.timeInMillis) {
                    add(Calendar.DAY_OF_MONTH, 1)
                }
            }
        }
        
        val diferencia = proximaToma.timeInMillis - ahora.timeInMillis
        if (diferencia < 0) {
            return null
        }
        
        val minutosRestantes = (diferencia / 60000).toInt()
        val horasRestantes = minutosRestantes / 60
        val minutosResto = minutosRestantes % 60
        
        val formatoHora = String.format("%02d:%02d", 
            proximaToma.get(Calendar.HOUR_OF_DAY),
            proximaToma.get(Calendar.MINUTE)
        )
        
        return ProximaDosis(
            hora = formatoHora,
            fecha = proximaToma.timeInMillis,
            minutos = minutosResto,
            horas = horasRestantes,
            esHoy = proximaToma.get(Calendar.DAY_OF_YEAR) == ahora.get(Calendar.DAY_OF_YEAR) &&
                    proximaToma.get(Calendar.YEAR) == ahora.get(Calendar.YEAR)
        )
    }
    
    /**
     * Formatea tiempo restante de manera legible
     */
    fun formatearTiempoRestante(horas: Int, minutos: Int): String {
        return when {
            horas == 0 && minutos == 0 -> "¡Ahora!"
            horas == 0 -> "$minutos minuto${if (minutos != 1) "s" else ""}"
            minutos == 0 -> "$horas hora${if (horas != 1) "s" else ""}"
            else -> "$horas hora${if (horas != 1) "s" else ""} y $minutos minuto${if (minutos != 1) "s" else ""}"
        }
    }
    
    /**
     * Verifica si el medicamento aún está activo (no vencido)
     */
    fun estaActivo(medicamento: Medicamento): Boolean {
        if (!medicamento.activo) return false
        
        if (medicamento.duracionDias == -1) {
            // Indefinido
            return true
        }
        
        val hoy = Calendar.getInstance()
        val fechaFin = Calendar.getInstance().apply {
            timeInMillis = medicamento.fechaInicio
            add(Calendar.DAY_OF_MONTH, medicamento.duracionDias)
        }
        
        return hoy.before(fechaFin)
    }
    
    /**
     * Calcula la fecha de fin del tratamiento
     */
    fun calcularFechaFin(medicamento: Medicamento): Long? {
        if (medicamento.duracionDias == -1) {
            return null // Indefinido
        }
        
        return Calendar.getInstance().apply {
            timeInMillis = medicamento.fechaInicio
            add(Calendar.DAY_OF_MONTH, medicamento.duracionDias)
        }.timeInMillis
    }
}
