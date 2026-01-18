# Pharmawatch - Aplicación de Gestión de Medicamentos

Una aplicación Android completa para gestionar medicamentos y recibir recordatorios de dosis con alarmas.

## Características Principales

### 1. **CRUD de Medicamentos**
- ✅ Agregar nuevos medicamentos
- ✅ Editar medicamentos existentes
- ✅ Eliminar medicamentos
- ✅ Ver lista de medicamentos registrados

Información que se registra:
- Nombre del medicamento
- Descripción
- Dosis (ej: 500mg, 2 comprimidos)
- Hora de toma (formato HH:mm)
- Notas adicionales

### 2. **Sistema de Alarmas**
- ✅ Alarma automática a la hora especificada
- ✅ Notificación con sonido, vibración y luz
- ✅ Información de dosis en la notificación
- ✅ Acceso rápido desde la notificación a la aplicación

### 3. **Widget**
- ✅ Muestra el próximo medicamento
- ✅ Dosis del próximo medicamento
- ✅ Tiempo restante en minutos
- ✅ Se actualiza cada minuto
- ✅ Acceso rápido a la aplicación desde el widget

## Requisitos del Sistema

- **API mínima**: Android 7.0 (API 24)
- **API objetivo**: Android 15 (API 36)
- **Java**: JDK 11 o superior

## Instalación y Configuración

### 1. Compilar el proyecto
```bash
./gradlew build
```

### 2. Instalar en dispositivo
```bash
./gradlew installDebug
```

## Permisos Necesarios

La aplicación requiere los siguientes permisos:
- `SCHEDULE_EXACT_ALARM`: Para programar alarmas exactas
- `POST_NOTIFICATIONS`: Para mostrar notificaciones
- `VIBRATE`: Para vibración en las alarmas

## Estructura del Proyecto

```
com.booblitic.pharmawatch/
├── data/
│   ├── Medicamento.kt          # Entidad de datos
│   ├── MedicamentoDao.kt       # Operaciones en BD
│   ├── MedicamentoRepository.kt # Repositorio
│   └── PharmaDatabase.kt       # Base de datos Room
├── viewmodel/
│   └── MedicamentoViewModel.kt # ViewModel
├── ui/
│   ├── MainActivity.kt         # Pantalla principal
│   ├── AddEditMedicamentoActivity.kt # Agregar/Editar
│   └── MedicamentoAdapter.kt   # Adaptador RecyclerView
├── alarm/
│   └── AlarmReceiver.kt        # Sistema de alarmas
├── widget/
│   └── MedicamentoWidgetProvider.kt # Widget
└── PharmaApplication.kt        # Configuración de la app
```

## Uso

### Agregar Medicamento
1. Abre la aplicación
2. Presiona "Agregar Medicamento"
3. Completa los campos:
   - Nombre del medicamento (requerido)
   - Descripción (opcional)
   - Dosis (requerido)
   - Hora en formato HH:mm (requerido)
   - Notas adicionales (opcional)
4. Presiona "Guardar"
5. La alarma se programará automáticamente

### Editar Medicamento
1. Presiona el botón "Editar" en el medicamento
2. Modifica los campos deseados
3. Presiona "Guardar"
4. La alarma se reprogramará

### Eliminar Medicamento
1. Presiona el botón "Eliminar" en el medicamento, o
2. En la pantalla de edición, presiona "Eliminar"
3. Confirma la eliminación
4. La alarma se cancelará

### Agregar Widget
1. Mantén presionado la pantalla de inicio
2. Selecciona "Widgets"
3. Busca "Pharmawatch" o "Medicamento"
4. Arrastra el widget al tamaño deseado

## Funcionalidades Técnicas

### Base de Datos
- SQLite con Room ORM
- Migraciones automáticas
- Queries reactivas con LiveData

### MVVM Architecture
- ViewModel para preservar estado
- Repository pattern
- LiveData para actualizaciones en tiempo real

### Alarmas
- AlarmManager para alarmas exactas
- Broadcast Receiver para manejar eventos
- Notificaciones con canales (Android 8.0+)

### Widget
- AppWidgetProvider para actualización
- Corrutinas para operaciones BD
- Actualización cada 60 segundos

## Notas Importantes

1. **Permisos en Android 12+**: La aplicación solicita permisos en tiempo de ejecución
2. **Alarmas exactas**: Requiere API 31+ para `SCHEDULE_EXACT_ALARM`
3. **Notificaciones**: Requiere permiso explícito en Android 13+
4. **Hora de dosis**: Usa formato 24 horas (00:00 - 23:59)

## Solución de Problemas

### Las alarmas no suenan
- Verifica que el teléfono no esté en modo silencioso
- Comprueba que los permisos estén concedidos en Configuración
- Asegúrate de que la batería no esté demasiado baja
- En algunos dispositivos Xiaomi/Huawei, agrega la app a lista blanca de energía

### El widget no se actualiza
- Intenta agregar el widget nuevamente
- Reinicia el dispositivo
- Verifica que la aplicación tenga acceso a BD

### Errores de compilación
- Asegúrate de usar Gradle 8.13.2 o superior
- Verifica que tengas JDK 11 instalado
- Limpia el proyecto: `./gradlew clean`

## Licencia

Este proyecto es de código abierto y está disponible bajo licencia MIT.

## Autor

Desarrollado como solución para gestión de medicamentos en Android.

---

**Versión**: 1.0  
**API Mínima**: 24  
**API Objetivo**: 36  
**Última actualización**: 2026-01-17
