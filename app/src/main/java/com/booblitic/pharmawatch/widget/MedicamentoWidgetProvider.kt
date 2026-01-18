package com.booblitic.pharmawatch.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.booblitic.pharmawatch.R
import com.booblitic.pharmawatch.ui.MainActivity
import com.booblitic.pharmawatch.util.DosisCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class MedicamentoWidgetProvider : AppWidgetProvider() {
    
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_medicamento)
            
            GlobalScope.launch(Dispatchers.Main) {
                try {
                    val db = com.booblitic.pharmawatch.data.PharmaDatabase.getDatabase(context)
                    val medicamentos = db.medicamentoDao().getActiveMedicamentos()
                    
                    if (medicamentos.isEmpty()) {
                        views.setTextViewText(R.id.tv_medicamento_nombre, context.getString(R.string.sin_proxima_dosis))
                        views.setTextViewText(R.id.tv_medicamento_dosis, "")
                        views.setTextViewText(R.id.tv_tiempo_restante, "")
                    } else {
                        // Encontrar el medicamento con la próxima dosis más cercana
                        var proximoMedicamento = medicamentos[0]
                        var proximaDosis = DosisCalculator.calcularProximaDosis(proximoMedicamento)
                        var menorTiempoRestante = Long.MAX_VALUE
                        
                        for (medicamento in medicamentos) {
                            val dosis = DosisCalculator.calcularProximaDosis(medicamento)
                            if (dosis != null) {
                                val tiempoRestante = dosis.fecha - System.currentTimeMillis()
                                if (tiempoRestante > 0 && tiempoRestante < menorTiempoRestante) {
                                    menorTiempoRestante = tiempoRestante
                                    proximoMedicamento = medicamento
                                    proximaDosis = dosis
                                }
                            }
                        }
                        
                        if (proximaDosis != null) {
                            val tiempoFormato = DosisCalculator.formatearTiempoRestante(
                                proximaDosis.horas,
                                proximaDosis.minutos
                            )
                            
                            views.setTextViewText(R.id.tv_medicamento_nombre, proximoMedicamento.nombre)
                            views.setTextViewText(R.id.tv_medicamento_dosis, "Dosis: ${proximoMedicamento.dosis}")
                            views.setTextViewText(R.id.tv_tiempo_restante, tiempoFormato)
                        } else {
                            views.setTextViewText(R.id.tv_medicamento_nombre, context.getString(R.string.sin_proxima_dosis))
                            views.setTextViewText(R.id.tv_medicamento_dosis, "")
                            views.setTextViewText(R.id.tv_tiempo_restante, "")
                        }
                    }
                    
                    val intent = Intent(context, MainActivity::class.java)
                    val pendingIntent = PendingIntent.getActivity(
                        context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)
                    
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}
