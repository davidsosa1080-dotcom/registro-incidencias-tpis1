package sv.edu.utec.etps1.registroincidencias

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Semana 18. Entidad que Room guarda como tabla "Incidencia".
 */
@Entity
data class Incidencia(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clienteSitio: String,
    val descripcion: String,
    val prioridad: String,
    val fechaRegistro: Long = System.currentTimeMillis()
)