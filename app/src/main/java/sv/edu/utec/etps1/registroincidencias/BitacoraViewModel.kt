package sv.edu.utec.etps1.registroincidencias

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/**
 * Semana 16. ViewModel de la pantalla "Bitácora Técnica de Campo".
 * Guarda los datos del formulario fuera del composable y expone funciones (eventos)
 * para modificarlos. Sobrevive a la recreación de la Activity (rotación).
 */
class BitacoraViewModel : ViewModel() {

    // Estado del formulario: solo se puede leer desde la UI (private set)
    var clienteSitio by mutableStateOf("")
        private set
    var descripcionActividad by mutableStateOf("")
        private set
    var prioridadSeleccionada by mutableStateOf("")
        private set
    var inspeccionIniciada by mutableStateOf(false)
        private set

    // Estado derivado: el mensaje se calcula a partir de los datos actuales
    val estadoInspeccion: String
        get() = when {
            !inspeccionIniciada -> "Inspección no iniciada"
            clienteSitio.isBlank() || descripcionActividad.isBlank() ->
                "Completa ambos campos antes de iniciar"
            prioridadSeleccionada.isBlank() ->
                "Selecciona una prioridad antes de iniciar"
            else ->
                "Inspección en curso: $clienteSitio — $descripcionActividad (Prioridad: $prioridadSeleccionada)"
        }

    // Eventos de la UI
    fun actualizarCliente(valor: String) {
        clienteSitio = valor
    }

    fun actualizarDescripcion(valor: String) {
        descripcionActividad = valor
    }

    fun seleccionarPrioridad(nivel: String) {
        prioridadSeleccionada = nivel
    }

    fun iniciarInspeccion() {
        inspeccionIniciada = true
    }

    fun limpiarFormulario() {
        clienteSitio = ""
        descripcionActividad = ""
        prioridadSeleccionada = ""
        inspeccionIniciada = false
    }
}