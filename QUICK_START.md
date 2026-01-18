# 🚀 Guía Rápida de Inicio - Pharmawatch

## Paso 1: Compilar el Proyecto

Abre una terminal en la carpeta raíz del proyecto y ejecuta:

```bash
./gradlew build
```

O en Windows:
```bash
gradlew.bat build
```

Esto compilará el proyecto y descargará todas las dependencias.

---

## Paso 2: Ejecutar en un Dispositivo

### Opción A: Conectar dispositivo físico
1. Conecta tu dispositivo Android por USB
2. Habilita "Depuración por USB" en Configuración del dispositivo
3. En Android Studio, selecciona tu dispositivo en el selector de dispositivos
4. Presiona el botón "Run" (Ejecutar)

### Opción B: Usar emulador
1. En Android Studio, abre el AVD Manager (Tools → Device Manager)
2. Crea o inicia un emulador
3. Presiona el botón "Run" (Ejecutar)

---

## Paso 3: Instalar desde línea de comandos

```bash
./gradlew installDebug
```

Esto compilará e instalará automáticamente en el dispositivo/emulador conectado.

---

## Primeros Pasos en la App

### 1. Agregar tu primer medicamento
- Presiona "Agregar Medicamento"
- Ejemplo:
  - **Nombre**: Aspirina
  - **Descripción**: Para el dolor de cabeza
  - **Dosis**: 500mg
  - **Hora**: 08:30 (formato HH:mm)
  - **Notas**: Tomar con agua
- Presiona "Guardar"

### 2. Ver el medicamento en la lista
- Aparecerá en la pantalla principal
- Muestra hora, dosis y notas
- Botones para editar o eliminar

### 3. Agregar el widget
- Ve a pantalla de inicio
- Presión larga → Widgets
- Busca "Pharmawatch"
- Arrastra el widget al tamaño deseado
- Verás el próximo medicamento y tiempo restante

### 4. Esperar la alarma
- A la hora especificada, sonarán:
  - 🔔 Alarma de sonido
  - 📳 Vibración
  - 💬 Notificación con detalles
- Presiona la notificación para abrir la app

---

## 📝 Formato de Entrada Importante

### Hora (Mandatory)
- **Formato**: HH:mm (24 horas)
- **Ejemplos válidos**:
  - 08:30 (8:30 AM)
  - 14:00 (2:00 PM)
  - 23:45 (11:45 PM)
  - 00:15 (12:15 AM)

### Dosis (Mandatory)
- Puedes poner cualquier formato
- **Ejemplos**:
  - 500mg
  - 2 comprimidos
  - 1 cápsula
  - 5ml

---

## ✅ Verificación de Permisos

Después de instalar, la app solicitará:
- **Notificaciones**: Presiona "Permitir"
- **Alarma exacta**: Presiona "Permitir"

En Android 12+, estos permisos se solicitan la primera vez.

---

## 🔊 Prueba de Alarma

1. Agrega un medicamento con la hora actual + 2 minutos
2. Presiona "Guardar"
3. Espera a que llegue la hora
4. Deberías ver/escuchar la alarma con notificación

---

## 🐛 Si algo no funciona

### Problema: La app no compila
```bash
# Solución:
./gradlew clean build
```

### Problema: El widget no aparece
- Recarga el launcher (presión larga en pantalla)
- Reinicia el dispositivo

### Problema: Las alarmas no suenan
- Verifica que el teléfono no esté en silencio
- Abre Configuración → Apps → Pharmawatch → Permisos
- Activa "Alarma exacta" y "Notificaciones"

### Problema: Error "compileSdk"
- Abre `app/build.gradle.kts`
- Verifica que `compileSdk = release(36)` sea correcto

---

## 📁 Archivos Importantes

| Archivo | Descripción |
|---------|------------|
| `README.md` | Documentación completa |
| `IMPLEMENTATION_SUMMARY.md` | Resumen técnico detallado |
| `app/build.gradle.kts` | Dependencias y configuración |
| `app/src/main/AndroidManifest.xml` | Permisos y componentes |

---

## 🎯 Próximos Pasos

1. ✅ Compila el proyecto
2. ✅ Instala en dispositivo
3. ✅ Agrega medicamentos
4. ✅ Agrega el widget
5. ✅ Prueba una alarma
6. ✅ Enjoy! 🎉

---

## 💡 Tips

1. **Sincroniza hora del teléfono**: Las alarmas dependen de la hora del sistema
2. **Modo No Molestar**: Desactívalo si necesitas escuchar alarmas
3. **Widget actualizable**: Se actualiza cada 60 segundos automáticamente
4. **Múltiples dosis**: Puedes tener varios medicamentos a diferentes horas
5. **Notas personalizadas**: Usa notas para efectos secundarios o recordatorios

---

## ✨ Características de la App

- ✅ CRUD completo de medicamentos
- ✅ Alarmas exactas a la hora especificada
- ✅ Notificaciones con sonido y vibración
- ✅ Widget con tiempo restante
- ✅ Base de datos persistente
- ✅ Interface intuitiva con Material Design
- ✅ Múltiples medicamentos simultáneos
- ✅ Sincronización en tiempo real

---

## 🆘 Soporte

Si tienes problemas, revisa:
1. El archivo README.md
2. El IMPLEMENTATION_SUMMARY.md
3. Los comentarios en el código
4. Los logs del Android Studio (Logcat)

---

**¡Estás listo para empezar! 🚀**
