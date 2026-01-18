# Diagrama Técnico de Implementación

## Flujo de Datos Completo

```
┌─────────────────────────────────────────────────────────────────┐
│                        PANTALLA PRINCIPAL                       │
│                      (MainActivity)                             │
│                                                                 │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │ RecyclerView: Lista de medicamentos                      │  │
│  │ ┌────────────────────────────────────────────────────┐   │  │
│  │ │ Ibuprofeno 400mg - 14:00 (cada 8h, 7 días)       │   │  │
│  │ │ Vitamina D 2000 IU - 09:00 (indefinido)          │   │  │
│  │ │ Aspirina 500mg - 18:00 (sin intervalo)           │   │  │
│  │ └────────────────────────────────────────────────────┘   │  │
│  │ Botón: "+ Agregar Medicamento"                          │  │
│  └──────────────────────────────────────────────────────────┘  │
│                                                                 │
│  ► Inicia: WidgetUpdateService al onCreate()                  │
└─────────────────────────────────────────────────────────────────┘
                          │
          ┌───────────────┴───────────────┐
          │                               │
          ▼                               ▼
    [Usuario edita]              [Usuario agrega]
          │                               │
          ▼                               ▼
┌─────────────────────────────────────────────────────────────────┐
│           FORMULARIO DE ENTRADA/EDICIÓN                         │
│        (AddEditMedicamentoActivity)                             │
│                                                                 │
│ ScrollView (permite scroll vertical)                            │
│ ┌──────────────────────────────────────────────────────────┐   │
│ │ Nombre: [Ibuprofeno________________]                    │   │
│ │ Descripción: [____________________]                     │   │
│ │ Dosis: [400mg]                                          │   │
│ │ Hora: [14:00]                                           │   │
│ │ Notas: [____________________]                           │   │
│ │                                                          │   │
│ │ --- Configuración de Repetición ---                     │   │
│ │ Intervalo (horas): [8_] ← NUEVO                         │   │
│ │ Última toma: [14:00] ← NUEVO                            │   │
│ │ Duración (días): [7_] [Indefinido] ← NUEVO              │   │
│ │                                                          │   │
│ │ [Guardar]  [Cancelar]  [Eliminar]                       │   │
│ └──────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                          │
                          │ Guardar
                          ▼
┌─────────────────────────────────────────────────────────────────┐
│                     CAPA DE DATOS                               │
│                    (Room Database)                              │
│                                                                 │
│ Tabla: medicamentos                                             │
│ ┌────────┬──────────┬───────┬───────┬──────┬─────────────────┐ │
│ │ id     │ nombre   │ dosis │ hora  │ ... │ intervalo       │ │
│ │ 1      │ Ibupro   │ 400mg │ 14:00 │ ... │ 8               │ │
│ │ 2      │ Vitamina │ 2000  │ 09:00 │ ... │ 24              │ │
│ │ 3      │ Aspirina │ 500mg │ 18:00 │ ... │ 0               │ │
│ └────────┴──────────┴───────┴───────┴─────┴─────────────────┘ │
│                                                                 │
│ Campos nuevos: (ultimaToma, duracionDias, fechaInicio)        │
└─────────────────────────────────────────────────────────────────┘
                          │
         ┌────────────────┼────────────────┐
         │                │                │
         ▼                ▼                ▼
    [Visualizar]    [Editar]         [Eliminar]
         │                │                │
         ├────────────────┴────────────────┤
         │                                 │
         ▼                                 ▼
  [MedicamentoViewModel]         [AlarmScheduler]
  - Observa cambios en DB         - Calcula próximas dosis
  - Notifica a UI con LiveData    - Programa alarmas
                                   - Cancela alarmas
```

---

## Flujo de Scheduling de Alarmas

```
┌───────────────────────────────────────────────────────────────┐
│           saveMedicamento() en AddEditMedicamentoActivity      │
│                                                               │
│ Crea objeto Medicamento con:                                  │
│ - intervalo = 8 (horas)                                       │
│ - ultimaToma = 1704067200000 (timestamp de 14:00)             │
│ - duracionDias = 7                                            │
│ - fechaInicio = System.currentTimeMillis()                    │
└───────────────────────────────────────────────────────────────┘
                          │
                          │ alarmScheduler.scheduleMedicamento()
                          ▼
┌───────────────────────────────────────────────────────────────┐
│         AlarmScheduler.scheduleMedicamento()                   │
│                                                               │
│ if (medicamento.intervalo > 0) {                              │
│     scheduleRepeatingDoses(alarmManager, medicamento)         │
│ } else {                                                      │
│     scheduleSingleDose(alarmManager, medicamento)             │
│ }                                                             │
└───────────────────────────────────────────────────────────────┘
                          │
                          ▼
┌───────────────────────────────────────────────────────────────┐
│       scheduleRepeatingDoses() - Calcula dosis                 │
│                                                               │
│ proximaToma = ultimaToma                                      │
│ while (proximaToma < fechaFin && contador < 30):              │
│   - proximaToma = ultimaToma + (intervalo * 3600000)          │
│   - Crea Intent con medicamento_id, nombre, dosis             │
│   - requestCode = medicamento_id * 1000 + contador            │
│   - Programa alarma exacta con AlarmManager                   │
│   - contador++                                                │
│                                                               │
│ Resultado: ~20 alarmas programadas                            │
│   Hoy: 14:00, 22:00                                           │
│   Mañana: 06:00, 14:00, 22:00                                 │
│   ... etc (hasta día 7)                                       │
└───────────────────────────────────────────────────────────────┘
                          │
                          │ AlarmManager.setAndAllowWhileIdle()
                          ▼
┌───────────────────────────────────────────────────────────────┐
│            ALARMAS PROGRAMADAS EN SO ANDROID                  │
│                                                               │
│ Alarma 1000: t=14:00 - Ibuprofeno 400mg                       │
│ Alarma 1001: t=22:00 - Ibuprofeno 400mg                       │
│ Alarma 1002: t=06:00+1d - Ibuprofeno 400mg                    │
│ ... (hasta 30 alarmas o fecha fin)                            │
│                                                               │
│ Cada alarma dispara AlarmReceiver.onReceive()                 │
└───────────────────────────────────────────────────────────────┘
                          │
                          │ En el tiempo programado
                          ▼
┌───────────────────────────────────────────────────────────────┐
│              AlarmReceiver.onReceive()                         │
│                                                               │
│ Extrae datos del Intent:                                      │
│ - medicamento_nombre: "Ibuprofeno"                            │
│ - medicamento_dosis: "400mg"                                  │
│ - medicamento_id: 1                                           │
│                                                               │
│ Llama: showNotification(...)                                  │
└───────────────────────────────────────────────────────────────┘
                          │
                          ▼
┌───────────────────────────────────────────────────────────────┐
│            showNotification() - Notifica usuario               │
│                                                               │
│ Crea NotificationCompat.Builder con:                          │
│ - Título: "Hora de tomar: Ibuprofeno"                         │
│ - Contenido: "Dosis: 400mg"                                   │
│ - Sonido de alarma                                            │
│ - Vibración                                                   │
│ - Prioridad: HIGH                                             │
│                                                               │
│ notificationManager.notify()                                  │
│                                                               │
│ Resultado: Alarma visual + sonora en dispositivo              │
└───────────────────────────────────────────────────────────────┘
```

---

## Flujo de Actualización del Widget

```
┌────────────────────────────────────────────────────────────────┐
│         MainActivity.onCreate()                                │
│                                                                │
│ startService(Intent(this, WidgetUpdateService::class.java))   │
└────────────────────────────────────────────────────────────────┘
                          │
                          ▼
┌────────────────────────────────────────────────────────────────┐
│       WidgetUpdateService.onStartCommand()                     │
│                                                                │
│ scheduleWidgetUpdate() {                                       │
│   Programa alarma cada 60 segundos                             │
│   PendingIntent → WidgetUpdateReceiver                         │
│ }                                                              │
└────────────────────────────────────────────────────────────────┘
                          │
     ┌────────────────────┴────────────────────┐
     │                                         │
     ▼ (t=0s)                                  ▼ (t=60s)
┌──────────────────────────────────────────────────────────────┐
│  WidgetUpdateReceiver.onReceive()                            │
│                                                              │
│  AppWidgetManager.getInstance().getAppWidgetIds()           │
│  for (each widget):                                          │
│      MedicamentoWidgetProvider.updateAppWidget()            │
│                                                              │
│  Reprograma para siguiente ciclo (t=120s)                    │
└──────────────────────────────────────────────────────────────┘
                          │
                          ▼
┌────────────────────────────────────────────────────────────────┐
│    MedicamentoWidgetProvider.updateAppWidget()                │
│                                                                │
│    1. Obtiene lista de medicamentos activos de BD              │
│    2. Para cada medicamento:                                   │
│       proximaDosis = DosisCalculator.calcularProximaDosis()   │
│    3. Encuentra el que tiene próxima dosis más cercana         │
│    4. Calcula tiempo restante (horas, minutos)                │
│    5. Formatea: tiempoTexto = formatearTiempoRestante()       │
│    6. Actualiza RemoteViews del widget                        │
└────────────────────────────────────────────────────────────────┘
                          │
                          ▼
┌────────────────────────────────────────────────────────────────┐
│        DosisCalculator.calcularProximaDosis()                 │
│                                                                │
│  if (intervalo > 0) {                                         │
│      proximaToma = ultimaToma + (intervalo * ms)              │
│  } else {                                                     │
│      proximaToma = siguiente ocurrencia de hora               │
│  }                                                            │
│                                                                │
│  Valida contra duracionDias                                   │
│  Retorna ProximaDosis con hora, fecha, horas, minutos         │
└────────────────────────────────────────────────────────────────┘
                          │
                          ▼
┌────────────────────────────────────────────────────────────────┐
│    DosisCalculator.formatearTiempoRestante(horas, minutos)    │
│                                                                │
│    when {                                                      │
│        horas==0 && minutos==0 → "¡Ahora!"                     │
│        horas==0 → "$minutos minutos"                          │
│        minutos==0 → "$horas horas"                            │
│        else → "$horas hora(s) y $minutos minuto(s)"           │
│    }                                                           │
│                                                                │
│    Ejemplos:                                                   │
│    - 1 hora, 38 minutos → "1 hora y 38 minutos"              │
│    - 0 horas, 45 minutos → "45 minutos"                      │
│    - 2 horas, 0 minutos → "2 horas"                          │
└────────────────────────────────────────────────────────────────┘
                          │
                          ▼
┌────────────────────────────────────────────────────────────────┐
│             RemoteViews - Widget en pantalla                  │
│                                                                │
│  ┌──────────────────────────────────────┐                     │
│  │ Ibuprofeno                           │                     │
│  │ Dosis: 400mg                         │                     │
│  │                                      │                     │
│  │ 1 hora y 38 minutos ← ACTUALIZADO    │                     │
│  └──────────────────────────────────────┘                     │
│                                                                │
│  appWidgetManager.updateAppWidget(appWidgetId, views)        │
└────────────────────────────────────────────────────────────────┘
```

---

## Estructura de Clases

```
com.booblitic.pharmawatch
│
├── data/
│   ├── Medicamento.kt
│   │   ├── id: Int
│   │   ├── nombre: String
│   │   ├── dosis: String
│   │   ├── hora: String (HH:mm)
│   │   ├── intervalo: Int ← NUEVO
│   │   ├── ultimaToma: Long ← NUEVO
│   │   ├── duracionDias: Int ← NUEVO
│   │   └── fechaInicio: Long ← NUEVO
│   │
│   ├── MedicamentoDao.kt
│   │   ├── insert()
│   │   ├── update()
│   │   ├── delete()
│   │   ├── getActiveMedicamentos()
│   │   └── getMedicamentoById()
│   │
│   ├── MedicamentoRepository.kt
│   │   └── Wrapper del DAO
│   │
│   └── PharmaDatabase.kt
│       └── Room Database
│
├── viewmodel/
│   └── MedicamentoViewModel.kt
│       └── Maneja persistencia y observables
│
├── ui/
│   ├── MainActivity.kt ← MODIFICADO
│   │   └── Inicia WidgetUpdateService
│   │
│   ├── AddEditMedicamentoActivity.kt ← MODIFICADO
│   │   └── Bindings para nuevos campos
│   │
│   └── MedicamentoAdapter.kt
│       └── RecyclerView adapter
│
├── alarm/
│   └── AlarmReceiver.kt ← MODIFICADO
│       └── AlarmScheduler class:
│           ├── scheduleMedicamento()
│           ├── scheduleSingleDose()
│           ├── scheduleRepeatingDoses() ← NUEVO
│           └── cancelMedicamento()
│
├── widget/
│   ├── MedicamentoWidgetProvider.kt ← MODIFICADO
│   │   └── updateAppWidget()
│   │
│   ├── WidgetUpdateService.kt ← NUEVO
│   │   └── Programa actualizaciones cada 60s
│   │
│   └── WidgetUpdateReceiver.kt ← NUEVO
│       └── Dispara actualización del widget
│
└── util/
    └── DosisCalculator.kt ← NUEVO
        ├── ProximaDosis data class
        ├── calcularProximaDosis()
        ├── formatearTiempoRestante()
        ├── estaActivo()
        └── calcularFechaFin()
```

---

## Flujo de Datos: Datos → Vista

```
┌─────────────────────────────────────────────────────────────┐
│                    DATOS EN BD                              │
│                                                             │
│ Medicamento(                                                │
│   id = 1,                                                   │
│   nombre = "Ibuprofeno",                                    │
│   dosis = "400mg",                                          │
│   hora = "14:00",                                           │
│   intervalo = 8,           ← NUEVO                          │
│   ultimaToma = 1704067200, ← NUEVO                          │
│   duracionDias = 7,        ← NUEVO                          │
│   fechaInicio = 1704000000 ← NUEVO                          │
│ )                                                           │
└─────────────────────────────────────────────────────────────┘
                          │
                          │ MedicamentoRepository
                          │ MedicamentoViewModel
                          ▼
┌─────────────────────────────────────────────────────────────┐
│                   LÓGICA DE NEGOCIO                         │
│                                                             │
│ DosisCalculator.calcularProximaDosis(medicamento)           │
│                                                             │
│ proximaToma = ultimaToma + (intervalo * 3600000)            │
│             = 1704067200 + (8 * 3600000)                    │
│             = 1704067200 + 28800000                         │
│             = 1704096000  ← Timestamp 22:00                 │
│                                                             │
│ ahora = System.currentTimeMillis()                          │
│ tiempoRestante = proximaToma - ahora                        │
│ horas = tiempoRestante / 3600000 = 1                        │
│ minutos = (tiempoRestante % 3600000) / 60000 = 38          │
│                                                             │
│ Retorna:                                                    │
│ ProximaDosis(                                               │
│   hora = "22:00",                                           │
│   fecha = 1704096000,                                       │
│   minutos = 38,                                             │
│   horas = 1,                                                │
│   esHoy = true                                              │
│ )                                                           │
└─────────────────────────────────────────────────────────────┘
                          │
                          │ DosisCalculator.formatearTiempoRestante()
                          ▼
┌─────────────────────────────────────────────────────────────┐
│                   FORMATO USUARIO                           │
│                                                             │
│ formatearTiempoRestante(1, 38)                              │
│                                                             │
│ return "$1 hora y $38 minutos"                              │
│      = "1 hora y 38 minutos" ← AMIGABLE PARA USUARIO       │
└─────────────────────────────────────────────────────────────┘
                          │
                          │ RemoteViews
                          ▼
┌─────────────────────────────────────────────────────────────┐
│                  PANTALLA DEL USUARIO                       │
│                                                             │
│  ┌───────────────────────────────────┐                      │
│  │ 🏥 Widget Pharmawatch             │                      │
│  ├───────────────────────────────────┤                      │
│  │ Ibuprofeno                        │                      │
│  │ Dosis: 400mg                      │                      │
│  │                                   │                      │
│  │ ⏱️  1 hora y 38 minutos            │ ← RESULTADO        │
│  └───────────────────────────────────┘                      │
│                                                             │
│  [Se actualiza cada 60 segundos automáticamente]            │
└─────────────────────────────────────────────────────────────┘
```

---

## Estado de la Implementación

| Componente | Estado | Descripción |
|-----------|--------|-------------|
| Medicamento.kt | ✅ COMPLETO | Todos los campos nuevos agregados |
| MedicamentoDao.kt | ✅ COMPLETO | DAO funcional sin cambios necesarios |
| MedicamentoRepository.kt | ✅ COMPLETO | Repository funcional sin cambios |
| AddEditMedicamentoActivity.kt | ✅ COMPLETO | Binding de todos los campos nuevos |
| AlarmReceiver.kt (AlarmScheduler) | ✅ COMPLETO | Soporte completo para intervalos |
| MedicamentoWidgetProvider.kt | ✅ COMPLETO | Integración con DosisCalculator |
| MainActivity.kt | ✅ COMPLETO | Inicia WidgetUpdateService |
| DosisCalculator.kt | ✅ NUEVO | Completo con todas las funciones |
| WidgetUpdateService.kt | ✅ NUEVO | Servicio de actualización |
| WidgetUpdateReceiver.kt | ✅ NUEVO | Receptor de actualización |
| AndroidManifest.xml | ✅ ACTUALIZADO | Registra nuevos componentes |
| activity_add_edit_medicamento.xml | ✅ ACTUALIZADO | Contiene nuevos campos UI |

---

## Diagrama de Casos de Uso

```
┌──────────────────┐
│     Usuario      │
└────────┬─────────┘
         │
    ┌────┴──────┐
    │            │
    ▼            ▼
[Crear]      [Editar]
  │            │
  └────┬───────┘
       │
       ▼
┌─────────────────────────────────┐
│  Completa formulario             │
│  ├─ Nombre, dosis, hora          │
│  ├─ Intervalo (horas)            │ ← NUEVO
│  ├─ Última toma                  │ ← NUEVO
│  ├─ Duración (días/indefinido)   │ ← NUEVO
│  └─ Guarda                       │
└─────────────────────────────────┘
       │
       ▼
┌─────────────────────────────────┐
│  AlarmScheduler programa alarmas │
│  ├─ Si intervalo > 0:            │
│  │  └─ Múltiples alarmas         │
│  └─ Si intervalo == 0:           │
│     └─ Una alarma diaria         │
└─────────────────────────────────┘
       │
       ▼
┌─────────────────────────────────┐
│  Alarmas en el tiempo            │
│  ├─ Disparan AlarmReceiver       │
│  ├─ Muestran notificación        │
│  └─ Usuario recibe alerta        │
└─────────────────────────────────┘
       │
       ▼
┌─────────────────────────────────┐
│  Widget se actualiza cada minuto │
│  ├─ DosisCalculator.calcula...   │
│  ├─ Formatea tiempo amigable     │
│  └─ Muestra en pantalla           │
└─────────────────────────────────┘
```

---

## Requerimientos del Sistema

**Software**:
- Android SDK 24+ (API Level 24+)
- Java 17+ (para compilación)
- Gradle 8.13.2+

**Permisos Android Requeridos**:
```xml
<uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.VIBRATE" />
```

**Dependencias Gradle**:
```kotlin
androidx.room:room-runtime:2.6.1
androidx.room:room-compiler:2.6.1
androidx.room:room-ktx:2.6.1
androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0
androidx.lifecycle:lifecycle-livedata-ktx:2.7.0
androidx.work:work-runtime-ktx:2.9.1
```

---

## Testing Manual

### Test 1: Crear medicamento con intervalo
```
1. Abrir app → MainActivity
2. Clic en "Agregar Medicamento"
3. Llenar:
   - Nombre: "Ibuprofeno"
   - Dosis: "400mg"
   - Hora: "14:00"
   - Intervalo: "8"
   - Última toma: "14:00"
   - Duración: "7"
4. Clic Guardar
✓ Medicamento guardado
✓ 20 alarmas programadas
```

### Test 2: Verificar widget
```
1. Agregar widget a pantalla principal
2. Widget muestra medicamento más próximo
3. Widget muestra "X horas y Y minutos"
4. Esperar 60 segundos
5. Widget actualiza tiempo automáticamente
✓ Formato correcto
✓ Actualización cada minuto
```

### Test 3: Alarma suena
```
1. Cambiar hora del sistema a tiempo de dosis
2. Verificar que suena alarma
3. Verificar notificación con nombre y dosis
✓ Sonido y vibración
✓ Información correcta
```

---

## Conclusión

El sistema ha sido completamente rediseñado para soportar:
- ✅ Medicamentos con intervalos de repetición
- ✅ Registro de última toma
- ✅ Especificación de duración de tratamiento
- ✅ Widget con formato amigable de tiempo
- ✅ Actualización automática cada minuto

Todos los cambios están implementados y listos para compilación con Java 17+.
