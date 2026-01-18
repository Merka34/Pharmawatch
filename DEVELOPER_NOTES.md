# 🛠️ Notas Técnicas Desarrollador - Pharmawatch

## Arquitectura General

```
┌─────────────────────────────────────┐
│         USER INTERFACE              │
│  MainActivity + AddEditActivity      │
└─────────────────┬───────────────────┘
                  │
┌─────────────────▼───────────────────┐
│         PRESENTATION LAYER           │
│  MedicamentoViewModel               │
│  MedicamentoAdapter                 │
└─────────────────┬───────────────────┘
                  │
┌─────────────────▼───────────────────┐
│      DATA ACCESS LAYER               │
│  MedicamentoRepository              │
│  MedicamentoDao (Room)              │
└─────────────────┬───────────────────┘
                  │
┌─────────────────▼───────────────────┐
│      PERSISTENCE LAYER               │
│  SQLite (via Room ORM)              │
│  Table: medicamentos                │
└─────────────────────────────────────┘
```

---

## Componentes Principales

### 1. **Data Layer** (`data/`)

#### `Medicamento.kt`
```kotlin
@Entity(tableName = "medicamentos")
data class Medicamento(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,              // Nombre del medicamento
    val descripcion: String,         // Descripción
    val hora: String,                // HH:mm format
    val dosis: String,               // Cantidad/dosis
    val notas: String = "",          // Notas adicionales
    val activo: Boolean = true,      // Estado
    val createdAt: Long = System.currentTimeMillis()
)
```

**Puntos importantes**:
- `id` con autoIncrement
- `hora` en string para facilitar almacenamiento (HH:mm)
- `activo` para soft delete opcional
- `createdAt` para auditoría

#### `MedicamentoDao.kt`
```kotlin
@Dao
interface MedicamentoDao {
    @Insert suspend fun insert(medicamento: Medicamento): Long
    @Update suspend fun update(medicamento: Medicamento)
    @Delete suspend fun delete(medicamento: Medicamento)
    @Query("...") suspend fun getMedicamentoById(id: Int): Medicamento?
    @Query("...") fun getAllMedicamentos(): LiveData<List<Medicamento>>
    @Query("...") suspend fun getActiveMedicamentos(): List<Medicamento>
    @Query("...") suspend fun getMedicamentosByHora(hora: String): List<Medicamento>
}
```

**Características**:
- Métodos `suspend` para operaciones en BD
- `LiveData` para actualizaciones reactivas
- Queries específicas para obtener datos filtrados

#### `PharmaDatabase.kt`
```kotlin
@Database(entities = [Medicamento::class], version = 1, exportSchema = false)
abstract class PharmaDatabase : RoomDatabase() {
    abstract fun medicamentoDao(): MedicamentoDao
    
    companion object {
        @Volatile
        private var INSTANCE: PharmaDatabase? = null
        
        fun getDatabase(context: Context): PharmaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PharmaDatabase::class.java,
                    "pharma_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
```

**Importante**:
- Patrón Singleton para instancia única
- `@Volatile` para visibilidad en múltiples threads
- Nombre de BD: `pharma_database`

---

### 2. **Presentation Layer** (`ui/`)

#### `MedicamentoViewModel.kt`
```kotlin
class MedicamentoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: MedicamentoRepository
    val allMedicamentos: LiveData<List<Medicamento>>
    
    fun insert(medicamento: Medicamento) = viewModelScope.launch {
        repository.insert(medicamento)
    }
}
```

**Responsabilidades**:
- Gestionar datos de BD
- Mantener estado de UI
- Ejecutar operaciones en corrutinas
- Preservar datos en cambios de configuración

#### `MainActivity.kt`
```kotlin
class MainActivity : AppCompatActivity() {
    private lateinit var viewModel: MedicamentoViewModel
    private lateinit var adapter: MedicamentoAdapter
    private lateinit var alarmScheduler: AlarmScheduler
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Setup
    }
}
```

**Flujo**:
1. Observa `viewModel.allMedicamentos`
2. Actualiza adaptador al cambiar datos
2. Programa alarmas para medicamentos activos
3. Maneja eventos de UI (clicks)

#### `MedicamentoAdapter.kt`
```kotlin
class MedicamentoAdapter(
    private var medicamentos: List<Medicamento> = emptyList(),
    private val onEdit: (Medicamento) -> Unit,
    private val onDelete: (Medicamento) -> Unit
) : RecyclerView.Adapter<MedicamentoAdapter.MedicamentoViewHolder>()
```

**Características**:
- ViewHolder pattern
- Callbacks lambda para eventos
- Actualización con `notifyDataSetChanged()`

#### `AddEditMedicamentoActivity.kt`
Actividad para crear/editar medicamentos con validación.

---

### 3. **Alarm System** (`alarm/`)

#### `AlarmReceiver.kt`
```kotlin
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Recibe el intent cuando se dispara la alarma
        // Muestra notificación con sonido/vibración
    }
}

class AlarmScheduler(private val context: Context) {
    fun scheduleMedicamento(medicamento: Medicamento) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hours)
            set(Calendar.MINUTE, minutes)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_MONTH, 1)  // Próximo día si ya pasó
            }
        }
        
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )
    }
}
```

**Puntos importantes**:
- `RTC_WAKEUP`: Despierta el dispositivo si está dormido
- `setAndAllowWhileIdle()`: Funciona incluso con Doze
- PendingIntent para ejecutar en el receptor
- Cálculo de siguiente día si la hora ya pasó

#### **Flujo de Alarma**
```
Medicamento Agregado/Editado
    ↓
AlarmScheduler.scheduleMedicamento()
    ↓
AlarmManager (sistema Android)
    ↓
[Tiempo Especificado]
    ↓
AlarmReceiver.onReceive()
    ↓
showNotification()
    ↓
NotificationManager
    ↓
Sonido + Vibración + Notificación
```

---

### 4. **Widget** (`widget/`)

#### `MedicamentoWidgetProvider.kt`
```kotlin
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
}
```

**Lógica Widget**:
1. Obtiene medicamentos activos de BD
2. Encuentra el próximo medicamento
3. Calcula minutos restantes
4. Actualiza RemoteViews
5. Se llama cada 60 segundos

**Cálculo de tiempo**:
```kotlin
val minutosRestantes = (proximaHora - horaActual) / 60000
if (minutosRestantes < 0) {
    proximaHora += 1 día
    recalcular...
}
```

---

## Flujos de Datos Principales

### **Agregar Medicamento**
```
Usuario abre formulario
    ↓
Completa campos
    ↓
Presiona Guardar
    ↓
AddEditMedicamentoActivity valida
    ↓
ViewModel.insert(medicamento)
    ↓
Repository.insert()
    ↓
Dao.insert() [suspend]
    ↓
Room inserta en BD
    ↓
LiveData notifica cambios
    ↓
MainActivity observa cambio
    ↓
Adapter actualiza RecyclerView
    ↓
AlarmScheduler programa alarma
```

### **Alarma Dispara**
```
AlarmManager dispara en hora especificada
    ↓
AlarmReceiver.onReceive()
    ↓
showNotification()
    ↓
NotificationManager crea notificación
    ↓
Sonido + vibración + LED
    ↓
Usuario presiona notificación
    ↓
MainActivity abre con medicamento seleccionado
```

### **Widget Actualiza**
```
Cada 60 segundos (updatePeriodMillis)
    ↓
onUpdate() llamado
    ↓
getProximoMedicamento() [suspend]
    ↓
Accesa BD vía Room
    ↓
Calcula minutos restantes
    ↓
updateAppWidget() actualiza RemoteViews
    ↓
AppWidgetManager notifica cambio
    ↓
Widget se redibuja en launcher
```

---

## Ciclo de Vida de Componentes

### **Activity Lifecycle**
```
onCreate()
    ↓
    ├─ Inicializa ViewModel
    ├─ Obtiene RecyclerView
    ├─ Setup Adapter
    └─ Observa LiveData
    ↓
onStart()
    ↓
onResume()
    ↓
    ... usuario interactúa ...
    ↓
onPause()
    ↓
onStop()
    ↓
onDestroy()
    └─ ViewModel persiste estado
```

### **ViewModel Lifecycle**
```
Creado cuando Activity se crea
    ↓
Retiene datos si Configuration cambia
    ↓
Persiste estado durante rotación
    ↓
Se destruye cuando Activity finaliza
```

### **LiveData Lifecycle**
```
Observado cuando Activity resume
    ↓
Emite cambios
    ↓
Observer recibe notificaciones
    ↓
Observación se elimina cuando Activity pausa
```

---

## Consideraciones de Seguridad

1. **Permisos en Runtime**
   - Android 12+: SCHEDULE_EXACT_ALARM
   - Android 13+: POST_NOTIFICATIONS
   - Solicitados automáticamente en instalación

2. **Datos Sensibles**
   - Medicamentos guardados localmente en SQLite
   - No hay sincronización con servidor
   - Cada usuario tiene su propia BD

3. **Thread Safety**
   - Singleton patrón con @Volatile
   - Corrutinas manejadas por viewModelScope
   - Room maneja concurrencia

---

## Optimizaciones Realizadas

1. **Memoria**
   - ViewHolder pattern en Adapter
   - Lazy initialization de ViewModel
   - LiveData evita memory leaks

2. **Batería**
   - `setAndAllowWhileIdle()` en alarmas
   - Widget actualiza cada 60s (no más frecuente)
   - No hay polling de BD

3. **UI**
   - Operaciones BD en threads separados
   - RecyclerView reutiliza vistas
   - No bloquea UI con notifyDataSetChanged()

---

## Testing Suggestions

### Unit Tests
```kotlin
@RunWith(AndroidTestRunner::class)
class MedicamentoViewModelTest {
    // Test insert, update, delete
    // Test LiveData emissions
}
```

### Instrumented Tests
```kotlin
@RunWith(AndroidJUnit4::class)
class MedicamentoDaoTest {
    // Test Room queries
    // Test database persistence
}
```

### Manual Testing
1. Agregar/editar/eliminar medicamentos
2. Verificar alarmas en diferentes horas
3. Agregar/actualizar widget
4. Cambiar configuración de hora del sistema
5. Cambiar orientación de pantalla
6. Matar app y reabrirla

---

## Posibles Mejoras Futuras

1. **Funcionalidades**
   - Repetición de dosis (diaria, semanal, etc.)
   - Historial de medicamentos tomados
   - Foto del medicamento
   - Recordatorio de surtido

2. **Sincronización**
   - Cloud backup
   - Sincronización con dispositivos
   - Compartir con doctores

3. **Notificaciones Avanzadas**
   - Geolocalización
   - Consumo con comidas
   - Interacciones de medicamentos

4. **Analytics**
   - Adherencia a tratamiento
   - Reportes de uso
   - Estadísticas

---

## Debugging Tips

### Logcat Filters
```
tag:MedicamentoViewModel
tag:AlarmReceiver
tag:MedicamentoWidgetProvider
```

### Common Issues
```kotlin
// BD vacía
PharmaDatabase.getDatabase(context).medicamentoDao().getAllMedicamentos()

// Alarma no dispara
AlarmReceiver no registrado en Manifest
PendingIntent flags incorrectos
Permisos no concedidos

// Widget no actualiza
updatePeriodMillis muy bajo (<60000)
RemoteViews no actualizado
AppWidgetManager no llamado
```

---

## Versionado

- **Versión Actual**: 1.0
- **API Mínima**: 24 (Android 7.0)
- **API Objetivo**: 36 (Android 15)
- **Gradle**: 8.13.2
- **Kotlin**: 2.0.21

---

## Contacto/Soporte

Revisa los archivos:
- `README.md` - Documentación de usuario
- `QUICK_START.md` - Guía rápida
- `IMPLEMENTATION_SUMMARY.md` - Resumen técnico

---

**¡Happy Coding! 🚀**
