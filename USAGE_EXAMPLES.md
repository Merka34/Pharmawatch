# 💊 EJEMPLOS DE USO - PHARMAWATCH

## Ejemplo 1: Usuario con Rutina Diaria

### Medicamentos a registrar:
1. **Vitaminas**
   - Nombre: Complejo Vitamínico
   - Dosis: 1 comprimido
   - Hora: 08:00
   - Notas: Tomar con desayuno

2. **Presión Arterial**
   - Nombre: Antihipertensivo
   - Dosis: 1 comprimido
   - Hora: 08:00
   - Notas: Misma hora que vitaminas

3. **Diabetes**
   - Nombre: Metformina
   - Dosis: 500mg
   - Hora: 12:30
   - Notas: Tomar con almuerzo

4. **Dormir**
   - Nombre: Melatonina
   - Dosis: 5mg
   - Hora: 22:00
   - Notas: 1 hora antes de dormir

### Resultado esperado:
- ✅ 4 alarmas diarias
- ✅ Widget muestra próximo (Vitaminas a las 08:00)
- ✅ A las 12:30 notificación de Metformina
- ✅ A las 22:00 recordatorio de Melatonina

---

## Ejemplo 2: Usuario con Medicamentos Puntuales

### Antibiótico para infección:
- Nombre: Amoxicilina
- Dosis: 500mg
- Hora: 08:00
- Notas: Cada 8 horas durante 7 días

*Nota: Actualmente se repite a la misma hora diaria. Para múltiples dosis al día, crear 3 medicamentos:*
- 08:00 (Amoxicilina 1)
- 16:00 (Amoxicilina 2)
- 00:00 (Amoxicilina 3)

### Analgésico ocasional:
- Nombre: Ibuprofeno
- Dosis: 400mg
- Hora: 19:00
- Notas: Usar solo si duele la cabeza

---

## Ejemplo 3: Plan de Medicamentos para Anciano

### Cardíaco
- Nombre: Losartán
- Dosis: 50mg
- Hora: 09:00
- Descripción: Para la presión
- Notas: Tomar con agua

### Colesterol
- Nombre: Atorvastatina
- Dosis: 20mg
- Hora: 21:00
- Descripción: Reductor de colesterol
- Notas: Preferentemente en la noche

### Huesos
- Nombre: Calcio + Vitamina D
- Dosis: 1200 IU
- Hora: 13:00
- Descripción: Fortalecedor óseo
- Notas: Tomar en almuerzo

### Tiroides
- Nombre: Levotiroxina
- Dosis: 75 mcg
- Hora: 07:30
- Descripción: Regulador hormonal
- Notas: En ayunas, 30 min antes de desayuno

---

## Ejemplo 4: Control de Enfermedad Crónica

### Asma
- Nombre: Salbutamol
- Dosis: 2 inhalaciones
- Hora: 07:00
- Notas: Recordatorio de usar inhalador

- Nombre: Fluticasona
- Dosis: 2 inhalaciones
- Hora: 21:00
- Notas: Enjuagarse la boca después

### Alergias
- Nombre: Cetirizina
- Dosis: 10mg
- Hora: 22:00
- Notas: Antihistamínico

---

## Ejemplo 5: Post-Operatorio

### Dolor
- Nombre: Metamizol
- Dosis: 500mg
- Hora: 06:00
- Notas: Primer analgésico

- Nombre: Paracetamol
- Dosis: 500mg
- Hora: 14:00
- Notas: Segundo analgésico

### Infección
- Nombre: Cefixima
- Dosis: 400mg
- Hora: 10:00
- Notas: Antibiótico post-op

### Inflamación
- Nombre: Ibuprofeno
- Dosis: 400mg
- Hora: 18:00
- Notas: Antiinflamatorio

---

## Escenarios de Uso del Widget

### Pantalla de Inicio Típica:

```
┌──────────────────────┐
│ Siguientes tareas... │
│ 
│  [  PHARMAWATCH ]    │
│  Próximo medicamento │
│  ─────────────────── │
│  Complejo Vitamínico │
│  Dosis: 1 comprimido │
│  ─────────────────── │
│  32 minutos          │
│                      │
└──────────────────────┘
```

### 10 minutos después:

```
┌──────────────────────┐
│ 
│  [  PHARMAWATCH ]    │
│  
│  Complejo Vitamínico │
│  Dosis: 1 comprimido │
│  
│  22 minutos          │
│                      │
└──────────────────────┘
```

### A la hora:

```
┌──────────────────────┐
│ 
│  [  PHARMAWATCH ]    │
│  
│  Complejo Vitamínico │
│  Dosis: 1 comprimido │
│  
│  ¡AHORA!             │
│                      │
└──────────────────────┘
```

Además: 🔔 Alarma sonando + 📳 Vibración + 💬 Notificación

### Después de la hora:

```
┌──────────────────────┐
│ 
│  [  PHARMAWATCH ]    │
│  
│  Metformina          │
│  Dosis: 500mg        │
│  
│  6 horas 23 minutos  │
│                      │
└──────────────────────┘
```

---

## Flujo Típico de Uso

### Lunes:
1. 🌅 Despierta a las 7:55 AM
2. 🔔 A las 8:00 AM: Notificación de Vitaminas
3. 💊 Toma Vitaminas
4. 📱 Abre notificación y ve hora
5. Cierra la app

### Martes:
1. Mira widget en pantalla de inicio
2. Ve que próximo medicamento es en 1 hora
3. Se prepara para tomarlo
4. 🔔 A la hora: Alarma automática
5. 💊 Toma medicamento

### Miércoles:
1. Antes de dejar de ser activos, presiona Editar
2. Cambia hora de Vitaminas a 09:00
3. Presiona Guardar
4. Alarma se reprograma automáticamente
5. 🔔 A las 9:00 AM: Notificación con nueva hora

### Jueves:
1. Termina el antibiótico
2. Presiona Eliminar en Amoxicilina
3. Confirma eliminación
4. Alarma de Amoxicilina se cancela
5. Widget actualiza para mostrar próximo medicamento

---

## Casos de Error y Manejo

### Caso 1: Olvida tomar medicamento

**Situación**: No escuchó alarma a las 8:00
**Solución**: 
1. Abre app
2. Ve medicamento en lista
3. Nota que ya pasó la hora
4. Toma el medicamento de todas formas
5. Si quiere cambiar hora para mañana, presiona Editar

### Caso 2: Cambio de medicamento

**Situación**: Doctor cambia dosis
**Solución**:
1. Abre app
2. Presiona Editar en medicamento
3. Cambia dosis: "500mg" → "250mg"
4. Presiona Guardar
5. Cambio inmediato en lista y alarmas

### Caso 3: Múltiples dosis del mismo medicamento

**Situación**: Necesita tomar un medicamento cada 4 horas
**Actual**: Crear medicamentos separados:
- Medicamento X - 08:00
- Medicamento X - 12:00
- Medicamento X - 16:00
- Medicamento X - 20:00

*Mejora futura: Interface para repetición automática*

### Caso 4: Viaje a otro país

**Situación**: Cambio de zona horaria de UTC-6 a UTC+1 (7 horas adelante)
**Manejo**:
1. Cambia hora del teléfono a nueva zona
2. Abre app y edita medicamentos:
   - 08:00 → 15:00
   - 12:30 → 19:30
   - 21:00 → 04:00 (día siguiente)
3. Presiona Guardar en cada uno
4. Alarmas se reprograman automáticamente

---

## Notificaciones de Ejemplo

### Notificación de Vitaminas:
```
┌─────────────────────────────┐
│ 🔔 Hora de tomar: Vitaminas │
│                             │
│ Dosis: 1 comprimido         │
│ Notas: Tomar con desayuno   │
│                             │
│ [ABRIR]  [DESCARTAR]        │
└─────────────────────────────┘
```

### Notificación de Antibiótico:
```
┌──────────────────────────────┐
│ 🔔 Hora de tomar: Amoxicilina│
│                              │
│ Dosis: 500mg                 │
│ Notas: Cada 8 horas          │
│                              │
│ [ABRIR]  [DESCARTAR]         │
└──────────────────────────────┘
```

### Notificación sin Notas:
```
┌──────────────────────────────┐
│ 🔔 Hora de tomar: Melatonina │
│                              │
│ Dosis: 5mg                   │
│                              │
│ [ABRIR]  [DESCARTAR]         │
└──────────────────────────────┘
```

---

## Estadísticas de Uso Mensual (Ejemplo)

Para un usuario promedio con 4 medicamentos:
- **Medicamentos**: 4
- **Alarmas al día**: 4
- **Notificaciones al mes**: 120+
- **Tiempo de configuración**: 10 minutos
- **Actualizaciones al mes**: 2-3 (cambios de dosis)
- **Eliminaciones al mes**: 0-1 (si termina medicamento)

---

## Tips de Productividad

### 1. Establecer Rutina
- Vitaminas: 08:00 (con desayuno)
- Medicinas principales: 13:00 (con almuerzo)
- Suplementos: 20:00 (con cena)

### 2. Usar Notas Efectivamente
```
✅ BIEN:  "Tomar con comida y mucha agua"
❌ MAL:   "Importante"

✅ BIEN:  "Efecto secundario: mareos ocasionales"
❌ MAL:   "Cuidado"

✅ BIEN:  "Retirar en junio cuando se cumpla receta"
❌ MAL:   "Revisar"
```

### 3. Widget Positioning
- Coloca widget en página 1 para fácil acceso
- Ajusta tamaño para ver información completa
- Actualiza cada 60s automáticamente

### 4. Synchronization
- Revisa app después de cada cambio de medicamento
- Verifica que alarma se programó (no error silencioso)
- Prueba alarma con medicamento de prueba

---

## Seguridad de Datos

### Lo que la app HACE:
- ✅ Guarda medicamentos en BD local (segura)
- ✅ Usa Kotlin secure practices
- ✅ Maneja permisos correctamente
- ✅ No solicita datos innecesarios

### Lo que la app NO hace:
- ❌ NO transmite datos a internet
- ❌ NO requiere login
- ❌ NO accede a ubicación
- ❌ NO accede a cámara/micrófono
- ❌ NO guarda historial en nube

---

## Resolución de Dudas Comunes

**P: ¿Funciona sin internet?**
R: Sí, completamente offline. Todo se guarda localmente.

**P: ¿Se sincroniza entre dispositivos?**
R: No, es individual por dispositivo. Posible mejora futura.

**P: ¿Puedo compartir medicamentos con familia?**
R: No actualmente. Cada persona necesita registrarlos en su teléfono.

**P: ¿Qué pasa si no tomo el medicamento?**
R: La alarma se repite al día siguiente a la misma hora.

**P: ¿Puedo cambiar medicamentos después de creados?**
R: Sí, presiona Editar. La alarma se reprogramará.

**P: ¿Desaparece el medicamento si elimino la notificación?**
R: No, la notificación solo desaparece. El medicamento sigue programado.

---

**¡Esperamos que disfrutes usando Pharmawatch! 💊**
