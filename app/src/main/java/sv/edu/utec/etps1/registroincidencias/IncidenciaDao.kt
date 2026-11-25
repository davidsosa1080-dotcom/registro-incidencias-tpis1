package sv.edu.utec.etps1.registroincidencias

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Semana 18. Operaciones de acceso a la tabla Incidencia.
 */
@Dao
interface IncidenciaDao {

    // suspend: se ejecuta en una corrutina, nunca en el hilo principal
    @Insert
    suspend fun insertar(incidencia: Incidencia)

    // Flow: la lista se actualiza sola cada vez que cambia la tabla
    @Query("SELECT * FROM Incidencia ORDER BY id DESC")
    fun listar(): Flow<List<Incidencia>>
}