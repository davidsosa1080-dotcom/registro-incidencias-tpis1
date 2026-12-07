# RegistroIncidencias — Bitácora Técnica de Campo (Sistemas FV)

Aplicación Android desarrollada en **Kotlin con Jetpack Compose** para la asignatura *Técnicas de Producción Industrial de Software I* (UTEC, ciclo 02-2026).

## ¿Qué hace la app?

Permite a un técnico de operación y mantenimiento (O&M) de sistemas fotovoltaicos **registrar incidencias durante una visita de campo**: cliente o sitio, descripción de la actividad y prioridad. Las incidencias se **guardan en una base de datos local (Room/SQLite)** y siguen disponibles aunque la aplicación se cierre y se vuelva a abrir.

Además incluye herramientas de apoyo para el trabajo en campo:
- **Inclinómetro del módulo** con el acelerómetro del teléfono.
- **Diagnóstico del dispositivo**: disponibilidad de sensores y lectura de luz ambiental y proximidad.

## Funcionalidades principales

| Funcionalidad | Descripción |
|---|---|
| Formulario de incidencia | Campos *Cliente / Sitio* y *Descripción* con teclado contextual (mayúsculas automáticas, acciones *Siguiente* y *Listo*). |
| Selección de prioridad | Baja, Media o Alta mediante tarjetas táctiles. |
| Validación | No permite guardar si faltan campos o la prioridad; muestra un mensaje claro. |
| Persistencia local | Guarda cada incidencia en Room y la muestra en la lista *Incidencias guardadas*. |
| Conservación de estado | Los datos del formulario se mantienen al rotar el dispositivo (ViewModel). |
| Inclinómetro | Ángulo de inclinación del módulo a partir del acelerómetro. |
| Diagnóstico | Disponibilidad de sensores y lecturas de luz/proximidad con control Iniciar/Detener. |

## Arquitectura

```
UI (Jetpack Compose)  →  BitacoraViewModel  →  IncidenciaDao  →  AppDatabase (Room / SQLite)
        ↑                                                              │
        └──────────── Flow<List<Incidencia>> (collectAsState) ─────────┘
```

- **MainActivity / BitacoraTecnicaPV**: muestra el estado y envía eventos (escribir, seleccionar prioridad, guardar, limpiar).
- **BitacoraViewModel** (`AndroidViewModel`): guarda el estado del formulario, valida y llama al DAO con `viewModelScope.launch`.
- **IncidenciaDao**: `insertar()` (suspend) y `listar()` (Flow ordenado por id).
- **AppDatabase**: instancia única creada con `Room.databaseBuilder` y el contexto de aplicación.
- **Incidencia** (Entity): `id`, `clienteSitio`, `descripcion`, `prioridad`, `fechaRegistro`.

## Cómo ejecutar el proyecto

1. Clonar el repositorio:
   ```
   git clone https://github.com/davidsosa1080-dotcom/registro-incidencias-tpis1.git
   ```
2. Abrir la carpeta en **Android Studio** (versión reciente compatible con AGP 9).
3. Esperar la sincronización de Gradle.
4. Ejecutar la configuración **app** en un emulador o dispositivo con **Android 7.0 (API 24) o superior**.

> **Nota:** el archivo `build.gradle.kts` del proyecto redirige la carpeta de compilación a `C:/AndroidBuild/...` para evitar bloqueos de OneDrive. Si se abre en otro equipo o sistema operativo, puede eliminarse el bloque `allprojects { layout.buildDirectory... }`.

## Tecnologías

- Kotlin 2.2 · Jetpack Compose (Material 3)
- AndroidX Lifecycle ViewModel
- Room 2.8.5 con KSP
- SensorManager (acelerómetro, luz, proximidad)

## Estructura principal

```
app/src/main/java/sv/edu/utec/etps1/registroincidencias/
├── MainActivity.kt          # Pantalla, inclinómetro, diagnóstico y lista
├── BitacoraViewModel.kt     # Estado, validación y guardado
├── Incidencia.kt            # Entity de Room
├── IncidenciaDao.kt         # Acceso a datos
└── AppDatabase.kt           # Base de datos local
```

## Limitaciones y mejoras posibles

- Las incidencias aún no se pueden editar ni eliminar desde la app.
- No hay pantalla de detalle por incidencia.
- Las pruebas se realizaron en emulador; los sensores se simularon con *Virtual sensors*.
- Mejoras previstas: editar y eliminar registros, pantalla de detalle, adjuntar fotografías y exportar un reporte PDF para el cliente.

## Historial de avances

| Semana | Avance |
|---|---|
| 10 | Teclado contextual y selección táctil de prioridad |
| 11 | Inclinómetro con acelerómetro |
| 12 | Tablero de diagnóstico del dispositivo |
| 14 | Instrumentación del ciclo de vida (Logcat, etiqueta `TPIS1_LIFECYCLE`) |
| 15 | Conservación de estado con `rememberSaveable` |
| 16 | Estado de pantalla con ViewModel |
| 18 | Persistencia local de incidencias con Room |

---
Autor: David Antonio Melgar Sosa · UTEC · 2026