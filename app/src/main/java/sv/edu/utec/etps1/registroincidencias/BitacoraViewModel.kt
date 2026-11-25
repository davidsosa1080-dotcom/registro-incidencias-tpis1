package sv.edu.utec.etps1.registroincidencias

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Semana 16: estado del formulario fuera del composable.
 * Semana 18: guarda y lee incidencias con Room. Es AndroidViewModel para
 * obtener el contexto de aplicación y abrir la única instancia de la base.
 */
class BitacoraViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.obtener(application).incidenciaDao()

    // Estado del formulario (solo lectura desde la UI)
    var clienteSitio by mutableStateOf("")
        private set
    var descripcionActividad by mutableStateOf("")
        private set
    var prioridadSeleccionada by mutableStateOf("")
        private set
    var mensajeEstado by mutableStateOf("Complete los datos y presione Guardar incidencia")
        private set

    // Semana 18: lista persistida, observada desde Room
    val incidencias: StateFlow<List<Incidencia>> = dao.listar()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Eventos de la UI
    fun actualizarCliente(valor: String) { clienteSitio = valor }
    fun actualizarDescripcion(valor: String) { descripcionActividad = valor }
    fun seleccionarPrioridad(nivel: String) { prioridadSeleccionada = nivel }

    fun guardarIncidencia() {
        // Validación antes de guardar
        if (clienteSitio.isBlank() || descripcionActividad.isBlank()) {
            mensajeEstado = "Completa cliente/sitio y descripción antes de guardar"
            return
        }
        if (prioridadSeleccionada.isBlank()) {
            mensajeEstado = "Selecciona una prioridad antes de guardar"
            return
        }
        val nueva = Incidencia(
            clienteSitio = clienteSitio.trim(),
            descripcion = descripcionActividad.trim(),
            prioridad = prioridadSeleccionada
        )
        // Inserción en una corrutina: Room no permite escribir en el hilo principal
        viewModelScope.launch {
            dao.insertar(nueva)
            mensajeEstado = "Incidencia guardada: ${nueva.clienteSitio} (${nueva.prioridad})"
            limpiarCampos()
        }
    }

    fun limpiarFormulario() {
        limpiarCampos()
        mensajeEstado = "Formulario limpio"
    }

    private fun limpiarCampos() {
        clienteSitio = ""
        descripcionActividad = ""
        prioridadSeleccionada = ""
    }
}
