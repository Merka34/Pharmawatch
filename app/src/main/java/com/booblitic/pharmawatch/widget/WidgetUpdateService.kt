package com.booblitic.pharmawatch.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.Service
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import java.util.Calendar

class WidgetUpdateService : Service() {
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("WidgetUpdateService", "Servicio iniciado")
        scheduleWidgetUpdate()
        return START_STICKY
    }
    
    private fun scheduleWidgetUpdate() {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        val updateIntent = Intent(this, WidgetUpdateReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            WIDGET_UPDATE_REQUEST_CODE,
            updateIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val calendar = Calendar.getInstance().apply {
            add(Calendar.MINUTE, 1)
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
                    60000, // 60 segundos
                    pendingIntent
                )
            }
            Log.d("WidgetUpdateService", "Alarma programada para actualizar widget cada minuto")
        } catch (e: SecurityException) {
            Log.e("WidgetUpdateService", "Error al programar alarma", e)
        }
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    companion object {
        const val WIDGET_UPDATE_REQUEST_CODE = 9999
    }
}
