# 🧪 GUÍA DE PRUEBAS - PHARMAWATCH

## Pre-requisitos para Pruebas

- [ ] Dispositivo Android API 24+ o Emulador
- [ ] Depuración USB habilitada
- [ ] Aplicación compilada (`./gradlew build`)
- [ ] Aplicación instalada (`./gradlew installDebug`)
- [ ] Hora del dispositivo sincronizada

---

## Test 1: CRUD Básico

### Test 1.1: Crear medicamento
**Pasos**:
1. Abre la app
2. Presiona "Agregar Medicamento"
3. Ingresa:
   - Nombre: TestMed01
   - Dosis: 500mg
   - Hora: Hora actual + 2 minutos
4. Presiona "Guardar"

**Resultado esperado**:
- [ ] Medicamento aparece en lista
- [ ] Toast "Medicamento guardado exitosamente"
- [ ] Vuelve a MainActivity

### Test 1.2: Editar medicamento
**Pasos**:
1. Presiona "Editar" en TestMed01
2. Cambia nombre a TestMed01-Editado
3. Presiona "Guardar"

**Resultado esperado**:
- [ ] Medicamento actualizado en lista
- [ ] El nombre cambiado es visible

### Test 1.3: Eliminar medicamento
**Pasos**:
1. Presiona "Eliminar" en TestMed01-Editado
2. Presiona "Sí" en confirmación

**Resultado esperado**:
- [ ] Medicamento desaparece de la lista
- [ ] Toast "Medicamento eliminado"

---

## Test 2: Validación de Formulario

### Test 2.1: Campos vacíos
**Pasos**:
1. Presiona "Agregar Medicamento"
2. No completa ningún campo
3. Presiona "Guardar"

**Resultado esperado**:
- [ ] Toast "Por favor completa todos los campos requeridos"
- [ ] No se crea medicamento

### Test 2.2: Solo campos opcionales
**Pasos**:
1. Presiona "Agregar Medicamento"
2. Deja descripción y notas en blanco
3. Completa nombre, dosis, hora
4. Presiona "Guardar"

**Resultado esperado**:
- [ ] Medicamento se crea correctamente
- [ ] Campos opcionales aparecen vacíos en lista

---

## Test 3: Sistema de Alarmas

### Test 3.1: Alarma a hora específica
**Pasos**:
1. Crea medicamento con hora = ahora + 2 minutos
2. Presiona "Guardar"
3. Espera 2 minutos

**Resultado esperado**:
- [ ] 🔔 Sonido de alarma
- [ ] 📳 Vibración
- [ ] 💬 Notificación en pantalla
- [ ] Notificación muestra nombre, dosis, notas
- [ ] Presionar notificación abre MainActivity

### Test 3.2: Alarma con día siguiente
**Pasos**:
1. Crea medicamento con hora = 23:00 si es antes de 23:00
   O crea con hora = 01:00 si es después de 23:00
2. Presiona "Guardar"
3. Espera a que llegue la hora

**Resultado esperado**:
- [ ] Alarma se dispara al día siguiente a la hora especificada
- [ ] Notificación correcta

### Test 3.3: Reprogramación de alarma
**Pasos**:
1. Crea medicamento Alarm_Test a las 15:00
2. Presiona "Editar"
3. Cambia hora a 15:05
4. Presiona "Guardar"
5. Espera a las 15:05

**Resultado esperado**:
- [ ] Alarma anterior se cancela (no suena a 15:00)
- [ ] Alarma nueva se dispara a 15:05
- [ ] Notificación actualizada

### Test 3.4: Cancelación de alarma
**Pasos**:
1. Crea medicamento Alarm_Cancel
2. Presiona "Eliminar"
3. Presiona "Sí"
4. Espera a la hora programada

**Resultado esperado**:
- [ ] NO suena alarma
- [ ] NO aparece notificación
- [ ] Medicamento ya no existe en lista

---

## Test 4: Widget

### Test 4.1: Agregar widget
**Pasos**:
1. Presión larga en pantalla de inicio
2. Selecciona "Widgets"
3. Busca "Pharmawatch"
4. Arrastra widget a pantalla

**Resultado esperado**:
- [ ] Widget aparece en pantalla
- [ ] Muestra medicamento y hora
- [ ] Tiempo restante es visible

### Test 4.2: Widget actualiza con medicamentos
**Pasos**:
1. Widget debe mostrar medicamento más próximo
2. Crea nuevo medicamento con hora anterior
3. Observa widget

**Resultado esperado**:
- [ ] Widget actualiza automáticamente
- [ ] Muestra nuevo medicamento como próximo
- [ ] Tiempo recalculado correctamente

### Test 4.3: Widget sin medicamentos
**Pasos**:
1. Elimina todos los medicamentos
2. Observa widget

**Resultado esperado**:
- [ ] Widget muestra "Sin próxima dosis"
- [ ] No hay errores

### Test 4.4: Actualización periódica
**Pasos**:
1. Crea medicamento para dentro de 5 minutos
2. Observa widget en diferentes momentos

**Resultado esperado**:
- [ ] Widget actualiza cada minuto
- [ ] Tiempo restante disminuye (5 min → 4 min → 3 min)
- [ ] A los 0 minutos muestra "¡Ahora!"

### Test 4.5: Click en widget
**Pasos**:
1. Presiona el widget

**Resultado esperado**:
- [ ] Abre MainActivity
- [ ] Muestra lista de medicamentos

---

## Test 5: Interfaz de Usuario

### Test 5.1: Pantalla principal vacía
**Pasos**:
1. Elimina todos los medicamentos
2. Observa MainActivity

**Resultado esperado**:
- [ ] RecyclerView no visible
- [ ] Mensaje "No hay medicamentos registrados" visible
- [ ] Botón "Agregar Medicamento" disponible

### Test 5.2: Pantalla principal con medicamentos
**Pasos**:
1. Crea 3 medicamentos
2. Observa MainActivity

**Resultado esperado**:
- [ ] RecyclerView visible con 3 items
- [ ] Mensaje vacío no visible
- [ ] Medicamentos ordenados por hora
- [ ] Información completa visible en cada item

### Test 5.3: Orientación de pantalla
**Pasos**:
1. Crea medicamentos
2. Abre en modo portrait
3. Rota a landscape
4. Rota nuevamente a portrait

**Resultado esperado**:
- [ ] Medicamentos persisten después de rotación
- [ ] ViewModel retiene datos
- [ ] No hay pérdida de información
- [ ] UI se adapta correctamente

### Test 5.4: Navegación entre pantallas
**Pasos**:
1. MainActivity → Presiona "Agregar"
2. AddEditActivity abierta
3. Presiona "Cancelar"
4. Vuelve a MainActivity

**Resultado esperado**:
- [ ] Navegación suave
- [ ] Datos de MainActivity intactos
- [ ] Sin crashes

---

## Test 6: Notificaciones

### Test 6.1: Contenido de notificación
**Pasos**:
1. Crea medicamento:
   - Nombre: TestNotif
   - Dosis: 750mg
   - Notas: Tomar con agua
2. Espera a la hora

**Resultado esperado**:
- [ ] Título: "Hora de tomar: TestNotif"
- [ ] Cuerpo: "Dosis: 750mg" + nueva línea + "Tomar con agua"
- [ ] Sonido predeterminado
- [ ] Vibración (patrón largo)

### Test 6.2: Notificación sin notas
**Pasos**:
1. Crea medicamento sin notas
2. Espera a la hora

**Resultado esperado**:
- [ ] Notificación muestra solo nombre y dosis
- [ ] Sin líneas en blanco extra

### Test 6.3: Descartar notificación
**Pasos**:
1. Notificación aparece
2. Presiona X o "Descartar"

**Resultado esperado**:
- [ ] Notificación desaparece
- [ ] Medicamento sigue en la lista
- [ ] Alarma no se repite

---

## Test 7: Permisos

### Test 7.1: Permisos en instalación
**Pasos**:
1. Desinstala la app: `./gradlew uninstallDebug`
2. Instala nuevamente: `./gradlew installDebug`
3. Abre la app por primera vez

**Resultado esperado**:
- [ ] Aparece diálogo de permisos
- [ ] Solicita: "Notificaciones" y "Alarma exacta"
- [ ] Permite continuar solo si da permisos

### Test 7.2: Revocar permisos
**Pasos**:
1. Settings → Apps → Pharmawatch → Permisos
2. Desactiva "Notificaciones"
3. Regresa a app
4. Crea un medicamento
5. Espera a la hora

**Resultado esperado**:
- [ ] No aparece notificación (permisos revocados)
- [ ] App no crashea
- [ ] Puedes volver a activar permisos

---

## Test 8: Comportamiento en Segundo Plano

### Test 8.1: App en background cuando suena alarma
**Pasos**:
1. Crea medicamento
2. Presiona botón Home
3. App va a background
4. Llega la hora

**Resultado esperado**:
- [ ] 🔔 Sonido sigue sonando
- [ ] 📳 Vibración sigue vibrando
- [ ] 💬 Notificación aparece (incluso en lock screen)

### Test 8.2: App cerrada cuando suena alarma
**Pasos**:
1. Crea medicamento
2. Cierra la app completamente
3. Llega la hora

**Resultado esperado**:
- [ ] 🔔 Alarma suena
- [ ] 💬 Notificación aparece
- [ ] Presionar notificación abre app

### Test 8.3: Dispositivo en modo silencio
**Pasos**:
1. Activa modo silencio en dispositivo
2. Crea medicamento
3. Llega la hora

**Resultado esperado**:
- [ ] NO hay sonido
- [ ] Vibración sigue funcionando
- [ ] 💬 Notificación visible

---

## Test 9: Base de Datos

### Test 9.1: Persistencia de datos
**Pasos**:
1. Crea medicamentos (5+)
2. Cierra la app
3. Reabre la app

**Resultado esperado**:
- [ ] Todos los medicamentos persisten
- [ ] Información íntegra
- [ ] Sin datos corruptos

### Test 9.2: Orden alfabético
**Pasos**:
1. Crea medicamentos en orden aleatorio
2. Observa lista

**Resultado esperado**:
- [ ] Medicamentos ordenados por hora
- [ ] Si dos tienen la misma hora, ordenados alfabéticamente

---

## Test 10: Casos de Error

### Test 10.1: Hora inválida
**Pasos**:
1. Intenta crear medicamento con hora inválida:
   - "25:00"
   - "12:60"
   - "abc:def"
2. Presiona "Guardar"

**Resultado esperado**:
- [ ] Toast "Por favor completa todos los campos requeridos"
- [ ] O valida en EditText automáticamente

### Test 10.2: Crash recovery
**Pasos**:
1. Crea medicamentos
2. Abre Android Studio Debugger
3. Simula crash: Selecciona proceso → mata aplicación
4. Reabre app

**Resultado esperado**:
- [ ] App se abre sin problemas
- [ ] Todos los medicamentos persisten
- [ ] Estado guardado correctamente

---

## Test 11: Rendimiento

### Test 11.1: Múltiples medicamentos
**Pasos**:
1. Crea 50+ medicamentos
2. Observa rendimiento

**Resultado esperado**:
- [ ] Lista sigue fluida
- [ ] Sin lag en scroll
- [ ] RecyclerView eficiente

### Test 11.2: Múltiples alarmas
**Pasos**:
1. Crea 20+ medicamentos en diferentes horas
2. Deja app abierta
3. Observa batería y rendimiento

**Resultado esperado**:
- [ ] App no consume excesiva batería
- [ ] Alarmas se disparan correctamente
- [ ] Sin memory leaks

---

## Test 12: Integración Completa

### Test Completo
**Escenario**: Usuario nuevo desde cero

1. [ ] Instala app
2. [ ] Lee instrucciones
3. [ ] Crea 4 medicamentos con diferentes horas
4. [ ] Agrega widget a pantalla
5. [ ] Observa widget actualizar
6. [ ] Espera a que suene primera alarma
7. [ ] Presiona notificación
8. [ ] Edita medicamento desde app
9. [ ] Elimina medicamento
10. [ ] Widget actualiza automáticamente
11. [ ] Cierra app
12. [ ] Llega hora de siguiente medicamento
13. [ ] Alarma suena sin app abierta
14. [ ] Presiona notificación
15. [ ] Abre app correctamente

**Resultado esperado**:
- [ ] Todos los pasos funcionan
- [ ] Experiencia fluida
- [ ] Sin errores

---

## Reporte de Bugs

Si encuentras problemas:

```markdown
## Bug Report
- **Descripción**: [Qué pasó]
- **Pasos para reproducir**: [Cómo hacerlo]
- **Resultado esperado**: [Qué debería pasar]
- **Resultado actual**: [Qué pasó realmente]
- **Device**: [Modelo y API]
- **Versión de app**: 1.0
```

---

## Checklist Final

Antes de dar por completadas las pruebas:

- [ ] Test 1: CRUD ✅
- [ ] Test 2: Validación ✅
- [ ] Test 3: Alarmas ✅
- [ ] Test 4: Widget ✅
- [ ] Test 5: UI ✅
- [ ] Test 6: Notificaciones ✅
- [ ] Test 7: Permisos ✅
- [ ] Test 8: Background ✅
- [ ] Test 9: Base de datos ✅
- [ ] Test 10: Errores ✅
- [ ] Test 11: Rendimiento ✅
- [ ] Test 12: Integración ✅

---

## Dispositivos Testeados

| Device | API | Android | Estado |
|--------|-----|---------|--------|
| Emulator | 24 | 7.0 | ✅/❌ |
| Emulator | 30 | 11.0 | ✅/❌ |
| Emulator | 35 | 14.0 | ✅/❌ |
| Real Device 1 | - | - | ✅/❌ |
| Real Device 2 | - | - | ✅/❌ |

---

**¡Gracias por probar Pharmawatch! 🧪**
