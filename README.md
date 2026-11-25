# RegistroIncidencias

## Propósito
Aplicación Android para el registro de incidencias y actividades de mantenimiento en campo, orientada a sistemas fotovoltaicos (PV). Permite generar una bitácora técnica con datos de inspección, mediciones y estado operativo de equipos durante actividades de operación y mantenimiento (O&M).

## Herramientas utilizadas
- Android Studio
- Kotlin
- Jetpack Compose
- Git / GitHub

## Estado actual
- Pantalla inicial funcional: "Bitácora Técnica de Campo — Sistemas FV"
- Estado de inspección con botón de inicio ("Iniciar bitácora de inspección")
- Prototipo inicial — Unidad 1
- Pendiente: implementar captura de datos ambientales, mediciones eléctricas AC/DC, geolocalización y evidencia fotográfica.

## Cómo abrir el proyecto
1. Clonar este repositorio.
2. Abrir Android Studio.
3. Seleccionar **Open** y elegir la carpeta del proyecto clonado.
4. Esperar a que Gradle sincronice las dependencias.
5. Ejecutar la app en un emulador o dispositivo físico.

## Autor
David Antonio Melgar Sosa
Carnet: 2945322013
Universidad Tecnológica de El Salvador — Técnicas de Producción Industrial de Software I (TPIS1)

## Semana 10 — Teclado y pantalla táctil
- Cliente/Sitio: KeyboardCapitalization.Words + ImeAction.Next (pasa al siguiente campo).
- Descripción: KeyboardCapitalization.Sentences + ImeAction.Done (cierra el teclado).
- Prioridad Baja/Media/Alta con Cards y Modifier.clickable; la tarjeta de estado se actualiza al tocar.
- Corrección: el mensaje de estado ahora se deriva del estado actual y no queda desactualizado.

## Semana 11 — Sensor acelerómetro
- Sensor probado: acelerómetro (Sensor.TYPE_ACCELEROMETER) mediante SensorManager y SensorEventListener.
- Uso en la app: inclinómetro para medir el ángulo de inclinación de módulos FV apoyando el teléfono sobre el panel.
- Muestra valores X, Y, Z, inclinación en grados y un mensaje de estabilidad de la lectura.
- Si el dispositivo no tiene acelerómetro, la app muestra "Sensor no disponible".
- Verificación: emulador Medium Phone API 37.1, rotando el dispositivo en Extended controls → Virtual sensors (0° de rotación = 90.0°; X-Rot -70° = 20.0°).

## Semana 12 — Diagnóstico del dispositivo
- Sección "Diagnóstico del dispositivo" que verifica disponibilidad de acelerómetro, luz, proximidad, magnetómetro y giroscopio.
- Lectura de luz ambiental (lx) y proximidad (cm) con interpretación para el técnico de campo.
- Botón Iniciar/Detener: los sensores solo se escuchan mientras el diagnóstico está activo; onDispose los libera.
-Verificación: emulador Medium Phone API 37.1 con Extended controls → Virtual sensors → Additional sensors.

## Semana 14 — Ciclo de vida de MainActivity
- Callbacks onCreate, onStart, onResume, onPause, onStop, onRestart y onDestroy instrumentados con Log.d (etiqueta TPIS1_LIFECYCLE).
- onCreate indica si la Activity fue recreada; onDestroy indica si fue por cambio de configuración o por cierre.
- Escenarios probados en emulador (Medium Phone API 37.1): apertura, Home y regreso, rotación con y sin Auto-rotate, y Back.

## Semana 15 — Conservación del estado
- Cliente/Sitio, prioridad y estado de la inspección usan rememberSaveable: se conservan al rotar.
- Descripción se mantiene con remember como control: se pierde cuando la Activity se recrea.
- Prueba en emulador Medium Phone API 37.1 con Auto-rotate activado.

## Semana 16 — Estado con ViewModel
- BitacoraViewModel guarda cliente/sitio, descripción, prioridad e inspección iniciada, y calcula el mensaje de estado.
- La pantalla lee el estado del ViewModel y envía eventos (escribir, seleccionar prioridad, iniciar, limpiar).
- Prueba de rotación: los datos se conservan porque el ViewModel sobrevive a la recreación de la Activity.

## Semana 18 — Persistencia local con Room
- Entity Incidencia (id, cliente/sitio, descripción, prioridad, fecha), IncidenciaDao (insertar, listar con Flow) y AppDatabase (instancia única).
- El ViewModel guarda con viewModelScope.launch y la pantalla muestra la lista con collectAsState.
- Prueba: se guardó una incidencia, se detuvo la app y al reabrirla desde el ícono el registro seguía disponible.