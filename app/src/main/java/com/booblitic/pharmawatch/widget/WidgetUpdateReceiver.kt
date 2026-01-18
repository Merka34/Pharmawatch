package com.booblitic.pharmawatch.widget

import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class WidgetUpdateReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context != null) {
            Log.d("WidgetUpdateReceiver", "Recibida solicitud de actualizar widget")
            
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val ids = appWidgetManager.getAppWidgetIds(
                android.content.ComponentName(context, MedicamentoWidgetProvider::class.java)
            )
            
            for (appWidgetId in ids) {
                MedicamentoWidgetProvider.updateAppWidget(context, appWidgetManager, appWidgetId)
            }
            
            // Reprogramar la siguiente actualización
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
            val pendingIntent = android.app.PendingIntent.getBroadcast(
                context,
                WidgetUpdateService.WIDGET_UPDATE_REQUEST_CODE,
                Intent(context, WidgetUpdateReceiver::class.java),
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
            
            val calendar = java.util.Calendar.getInstance().apply {
                add(java.util.Calendar.MINUTE, 1)
            }
            
            try {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                    alarmManager.setAndAllowWhileIdle(
                        android.app.AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setInexactRepeating(
                        android.app.AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        60000,
                        pendingIntent
                    )
                }
                Log.d("WidgetUpdateReceiver", "Próxima actualización programada")
            } catch (e: SecurityException) {
                Log.e("WidgetUpdateReceiver", "Error al programar actualización", e)
            }
        }
    }
}
