package sv.edu.utec.etps1.registroincidencias

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import sv.edu.utec.etps1.registroincidencias.ui.theme.RegistroIncidenciasTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.sqrt

class MainActivity : ComponentActivity() {

    // Etiqueta para filtrar en Logcat (Semana 14)
    private val tag = "TPIS1_LIFECYCLE"

    // Semana 16: el ViewModel se obtiene con "by viewModels()".
    // Android lo conserva aunque la Activity se destruya y recree por una rotación.
    private val bitacoraViewModel: BitacoraViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Si savedInstanceState no es null, la Activity se está RECREANDO (p. ej. por rotación)
        Log.d(tag, "onCreate (recreada = ${savedInstanceState != null})")
        // Semana 16: confirma que tras la rotación se reutiliza la MISMA instancia del ViewModel
        Log.d(tag, "ViewModel en uso: ${System.identityHashCode(bitacoraViewModel)}")
        setContent {
            RegistroIncidenciasTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    BitacoraTecnicaPV(vm = bitacoraViewModel)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(tag, "onStart — Activity visible")
    }

    override fun onResume() {
        super.onResume()
        Log.d(tag, "onResume — Activity en primer plano, recibe interacción")
    }

    override fun onPause() {
        Log.d(tag, "onPause — pierde el foco")
        super.onPause()
    }

    override fun onStop() {
        Log.d(tag, "onStop — ya no es visible")
        super.onStop()
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(tag, "onRestart — vuelve desde segundo plano")
    }

    override fun onDestroy() {
        // isChangingConfigurations = true → se destruye para recrearse (rotación)
        // isFinishing = true → se cierra definitivamente (Back)
        Log.d(tag, "onDestroy (cambio de configuración = $isChangingConfigurations, finalizando = $isFinishing)")
        super.onDestroy()
    }
}

@Composable
fun BitacoraTecnicaPV(vm: BitacoraViewModel) {
    // Semana 16: los datos del formulario viven en el ViewModel.
    // En el composable solo queda estado propio de la UI (foco del teclado, lista fija de opciones).
    val focusManager = LocalFocusManager.current
    val prioridades = listOf("Baja", "Media", "Alta")

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Bitácora Técnica de Campo — Sistemas FV",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Bitácora para el levantamiento de datos técnicos en campo durante actividades de O&M e " +
                    "instalación de sistemas fotovoltaicos: parámetros ambientales (irradiancia, temperatura ambiente, " +
                    "geolocalización), mediciones eléctricas AC/DC, estado operativo de equipos, tendencias gráficas y evidencia fotográfica.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Lee vm.clienteSitio y envía el evento vm::actualizarCliente
        OutlinedTextField(
            value = vm.clienteSitio,
            onValueChange = vm::actualizarCliente,
            label = { Text("Cliente / Sitio") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Lee vm.descripcionActividad y envía el evento vm::actualizarDescripcion
        OutlinedTextField(
            value = vm.descripcionActividad,
            onValueChange = vm::actualizarDescripcion,
            label = { Text("Descripción de la actividad") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() }
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Prioridad de la actividad",
            style = MaterialTheme.typography.labelLarge
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            prioridades.forEach { nivel ->
                val seleccionada = vm.prioridadSeleccionada == nivel
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { vm.seleccionarPrioridad(nivel) },
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (seleccionada)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text(
                        text = nivel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        textAlign = TextAlign.Center,
                        fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Normal,
                        color = if (seleccionada)
                            MaterialTheme.colorScheme.onPrimary
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Estado:", style = MaterialTheme.typography.labelLarge)
                Text(text = vm.mensajeEstado, style = MaterialTheme.typography.titleMedium)
                if (vm.prioridadSeleccionada.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Prioridad seleccionada: ${vm.prioridadSeleccionada}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            focusManager.clearFocus()
            vm.guardarIncidencia()      // Semana 18: guarda en Room
        }) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "Guardar incidencia")
                Text(text = "Semana 18 — Persistencia local con Room", style = MaterialTheme.typography.labelSmall)
            }
        }
        // Semana 16: nuevo evento que modifica el estado del ViewModel
        TextButton(onClick = {
            focusManager.clearFocus()
            vm.limpiarFormulario()
        }) {
            Text(text = "Limpiar formulario")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Semana 18: lista de incidencias recuperadas desde Room
        IncidenciasGuardadas(vm)

        Spacer(modifier = Modifier.height(16.dp))

        // Semana 11: lectura del acelerómetro como inclinómetro de módulos FV
        InclinometroModuloFV()

        Spacer(modifier = Modifier.height(16.dp))

        // Semana 12: tablero de diagnóstico del dispositivo
        DiagnosticoDispositivo()
    }
}

/**
 * Semana 11. Lee el acelerómetro y lo interpreta como inclinómetro:
 * con el teléfono apoyado sobre el módulo FV, el ángulo entre el eje Z del
 * teléfono y la vertical corresponde a la inclinación del módulo.
 */
@Composable
fun InclinometroModuloFV() {
    if (LocalInspectionMode.current) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Inclinómetro: disponible solo en emulador o dispositivo",
                modifier = Modifier.padding(16.dp)
            )
        }
        return
    }

    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val acelerometro = remember {
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    var x by remember { mutableFloatStateOf(0f) }
    var y by remember { mutableFloatStateOf(0f) }
    var z by remember { mutableFloatStateOf(0f) }
    var hayLectura by remember { mutableStateOf(false) }

    // Registra el listener al entrar en pantalla y lo libera al salir (evita consumo de batería)
    DisposableEffect(acelerometro) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                x = event.values[0]
                y = event.values[1]
                z = event.values[2]
                hayLectura = true
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (acelerometro != null) {
            sensorManager.registerListener(listener, acelerometro, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose { sensorManager.unregisterListener(listener) }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Inclinómetro del módulo (acelerómetro)",
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(modifier = Modifier.height(4.dp))

            when {
                acelerometro == null -> {
                    Text(
                        text = "Sensor no disponible en este dispositivo. " +
                                "La inclinación del módulo debe medirse con un inclinómetro manual.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                !hayLectura -> {
                    Text(text = "Esperando lectura del sensor…", style = MaterialTheme.typography.bodyMedium)
                }

                else -> {
                    val magnitud = sqrt(x * x + y * y + z * z)
                    val inclinacion = if (magnitud > 0f)
                        Math.toDegrees(acos((z / magnitud).coerceIn(-1f, 1f).toDouble()))
                    else 0.0
                    // En reposo la magnitud es ~9.81 m/s² (gravedad); una diferencia grande indica movimiento
                    val enMovimiento = abs(magnitud - SensorManager.GRAVITY_EARTH) > 1.5f

                    Text(
                        text = "Inclinación: %.1f°".format(inclinacion),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "X: %.2f   Y: %.2f   Z: %.2f m/s²".format(x, y, z),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (enMovimiento)
                            "Movimiento detectado: mantenga el teléfono quieto sobre el módulo"
                        else
                            "Lectura estable: válida para registrar la inclinación",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Semana 12. Tablero de diagnóstico del dispositivo:
 * 1) Comprueba qué sensores existen (disponibilidad).
 * 2) Al iniciar el diagnóstico, escucha luz y proximidad y muestra una interpretación.
 * 3) Al detenerlo, el bloque de lecturas sale de la composición y onDispose libera los sensores.
 */
@Composable
fun DiagnosticoDispositivo() {
    if (LocalInspectionMode.current) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Diagnóstico del dispositivo: disponible solo en emulador o dispositivo",
                modifier = Modifier.padding(16.dp)
            )
        }
        return
    }

    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    var diagnosticoActivo by remember { mutableStateOf(false) }

    // Sensores que se revisan en el tablero (tipo de Android + nombre visible)
    val sensoresRevisados = listOf(
        Sensor.TYPE_ACCELEROMETER to "Acelerómetro",
        Sensor.TYPE_LIGHT to "Luz ambiental",
        Sensor.TYPE_PROXIMITY to "Proximidad",
        Sensor.TYPE_MAGNETIC_FIELD to "Magnetómetro",
        Sensor.TYPE_GYROSCOPE to "Giroscopio"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Diagnóstico del dispositivo",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            // 1) Disponibilidad: getDefaultSensor devuelve null si el sensor no existe
            sensoresRevisados.forEach { (tipo, nombre) ->
                val disponible = sensorManager.getDefaultSensor(tipo) != null
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = nombre, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = if (disponible) "✔ Disponible" else "✖ No disponible",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            // 2) Control del ciclo: el usuario decide cuándo se escuchan los sensores
            OutlinedButton(
                onClick = { diagnosticoActivo = !diagnosticoActivo },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (diagnosticoActivo) "Detener diagnóstico" else "Iniciar diagnóstico")
            }
            Text(
                text = if (diagnosticoActivo)
                    "Estado: escuchando sensores de luz y proximidad"
                else
                    "Estado: diagnóstico detenido — sensores liberados",
                style = MaterialTheme.typography.bodySmall
            )

            // 3) Solo mientras está activo existe el bloque que registra los listeners
            if (diagnosticoActivo) {
                Spacer(modifier = Modifier.height(8.dp))
                LecturasDiagnostico(sensorManager)
            }
        }
    }
}

@Composable
fun LecturasDiagnostico(sensorManager: SensorManager) {
    val sensorLuz = remember { sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT) }
    val sensorProximidad = remember { sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY) }

    var lux by remember { mutableFloatStateOf(-1f) }        // -1 = aún sin lectura
    var distancia by remember { mutableFloatStateOf(-1f) }  // -1 = aún sin lectura

    DisposableEffect(sensorLuz, sensorProximidad) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_LIGHT -> lux = event.values[0]
                    Sensor.TYPE_PROXIMITY -> distancia = event.values[0]
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        sensorLuz?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        sensorProximidad?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }

        // Al detener el diagnóstico (o salir de la pantalla) se liberan ambos sensores
        onDispose { sensorManager.unregisterListener(listener) }
    }

    // Luz ambiental con interpretación orientada a la inspección de campo
    val textoLuz = when {
        sensorLuz == null -> "Luz ambiental: sensor no disponible en este dispositivo"
        lux < 0f -> "Luz ambiental: esperando lectura…"
        else -> {
            val interpretacion = when {
                lux < 50f -> "ambiente oscuro, use linterna para la inspección"
                lux < 1000f -> "interior o poca luz"
                lux < 10000f -> "exterior nublado o en sombra"
                else -> "sol directo, condición adecuada para inspeccionar módulos FV"
            }
            "Luz ambiental: %.0f lx — %s".format(lux, interpretacion)
        }
    }

    // Proximidad: valor menor al rango máximo = objeto cerca (por ejemplo, teléfono en el bolsillo)
    val textoProximidad = when {
        sensorProximidad == null -> "Proximidad: sensor no disponible en este dispositivo"
        distancia < 0f -> "Proximidad: esperando lectura…"
        distancia < sensorProximidad.maximumRange ->
            "Proximidad: %.1f cm — objeto cercano, pantalla cubierta".format(distancia)
        else ->
            "Proximidad: %.1f cm — sin objetos cerca".format(distancia)
    }

    Text(text = textoLuz, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    Spacer(modifier = Modifier.height(4.dp))
    Text(text = textoProximidad, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
}

/**
 * Semana 18. Lista simple de las incidencias guardadas en la base local.
 * collectAsState observa el Flow de Room: al insertar, la lista se actualiza sola.
 */
@Composable
fun IncidenciasGuardadas(vm: BitacoraViewModel) {
    val incidencias by vm.incidencias.collectAsState()
    val formato = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Incidencias guardadas (${incidencias.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (incidencias.isEmpty()) {
                Text(text = "Aún no hay incidencias guardadas.", style = MaterialTheme.typography.bodyMedium)
            } else {
                incidencias.forEach { inc ->
                    Text(
                        text = "#${inc.id} · ${inc.clienteSitio} — ${inc.descripcion}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Prioridad: ${inc.prioridad} · ${formato.format(Date(inc.fechaRegistro))}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                }
            }
        }
    }
}
