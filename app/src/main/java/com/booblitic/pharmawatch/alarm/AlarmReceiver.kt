package com.booblitic.pharmawatch.alarm

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.booblitic.pharmawatch.R
import com.booblitic.pharmawatch.ui.MainActivity
import java.util.Calendar

class AlarmReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        val medicamentoNombre = intent.getStringExtra("medicamento_nombre") ?: "Medicamento"
        val medicamentoDosis = intent.getStringExtra("medicamento_dosis") ?: ""
        val medicamentoNotas = intent.getStringExtra("medicamento_notas") ?: ""
        val medicamentoId = intent.getIntExtra("medicamento_id", -1)
        
        showNotification(context, medicamentoNombre, medicamentoDosis, medicamentoNotas, medicamentoId)
    }
    
    private fun showNotification(context: Context, nombre: String, dosis: String, notas: String, id: Int) {
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        
        val notificationId = id.coerceAtLeast(1)
        
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("medicamento_id", id)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context, 
            notificationId, 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val contentText = "Dosis: $dosis" + if (notas.isNotEmpty()) "\n$notas" else ""
        
        val notification = NotificationCompat.Builder(context, "medicamento_channel")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Hora de tomar: $nombre")
            .setContentText(contentText)
            .setSound(soundUri)
            .setVibrate(longArrayOf(0, 500, 200, 500))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notification)
    }
}

class AlarmScheduler(private val context: Context) {
    
    fun scheduleMedicamento(medicamento: com.booblitic.pharmawatch.data.Medicamento) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        if (medicamento.intervalo > 0) {
            // Medicamento con intervalos repetidos
            scheduleRepeatingDoses(alarmManager, medicamento)
        } else {
            // Medicamento con dosis única por día
            scheduleSingleDose(alarmManager, medicamento)
        }
    }
    
    private fun scheduleSingleDose(alarmManager: AlarmManager, medicamento: com.booblitic.pharmawatch.data.Medicamento) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("medicamento_nombre", medicamento.nombre)
            putExtra("medicamento_dosis", medicamento.dosis)
            putExtra("medicamento_notas", medicamento.notas)
            putExtra("medicamento_id", medicamento.id)
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            medicamento.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val (hours, minutes) = medicamento.hora.split(":").takeIf { it.size >= 2 }?.let {
            it[0].toInt() to it[1].toInt()
        } ?: run {
            0 to 0
        }
        
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hours)
            set(Calendar.MINUTE, minutes)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setInexactRepeating(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    AlarmManager.INTERVAL_DAY,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            Log.e("AlarmScheduler", "Error scheduling alarm", e)
        }
    }
    
    private fun scheduleRepeatingDoses(alarmManager: AlarmManager, medicamento: com.booblitic.pharmawatch.data.Medicamento) {
        val ahora = System.currentTimeMillis()
        var proximaToma = medicamento.ultimaToma
        
        // Si la última toma fue hace mucho, calcular la próxima
        while (proximaToma < ahora) {
            proximaToma += (medicamento.intervalo * 60 * 60 * 1000L)
        }
        
        val fechaFin = if (medicamento.duracionDias > 0) {
            medicamento.fechaInicio + (medicamento.duracionDias * 24 * 60 * 60 * 1000L)
        } else {
            Long.MAX_VALUE
        }
        
        var tomaActual = proximaToma
        var contador = 0
        
        while (tomaActual <= fechaFin && contador < 30) {
            val intent = Intent(context, AlarmReceiver::class.java).apply {
                putExtra("medicamento_id", medicamento.id)
                putExtra("medicamento_nombre", medicamento.nombre)
                putExtra("medicamento_dosis", medicamento.dosis)
                putExtra("medicamento_notas", medicamento.notas)
                putExtra("dosis_numero", contador)
            }
            
            val requestCode = medicamento.id * 1000 + contador
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        tomaActual,
                        pendingIntent
                    )
                } else {
                    alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        tomaActual,
                        pendingIntent
                    )
                }
                Log.d("AlarmScheduler", "Alarma programada para ${medicamento.nombre}: $tomaActual")
            } catch (e: SecurityException) {
                Log.e("AlarmScheduler", "Error scheduling alarm", e)
            }
            
            tomaActual += (medicamento.intervalo * 60 * 60 * 1000L)
            contador++
        }
    }
    
    fun cancelMedicamento(medicamentoId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        // Cancelar todas las posibles alarmas de este medicamento
        for (i in 0..30) {
            val intent = Intent(context, AlarmReceiver::class.java)
            val requestCode = medicamentoId * 1000 + i
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            try {
                alarmManager.cancel(pendingIntent)
            } catch (e: Exception) {
                Log.e("AlarmScheduler", "Error canceling alarm", e)
            }
        }
        
        // También cancelar la alarma de dosis única
        val singleIntent = Intent(context, AlarmReceiver::class.java)
        val singlePendingIntent = PendingIntent.getBroadcast(
            context,
            medicamentoId,
            singleIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            alarmManager.cancel(singlePendingIntent)
        } catch (e: Exception) {
            Log.e("AlarmScheduler", "Error canceling single alarm", e)
        }
    }
}
