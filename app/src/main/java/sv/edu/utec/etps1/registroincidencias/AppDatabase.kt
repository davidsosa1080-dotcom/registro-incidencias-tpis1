package sv.edu.utec.etps1.registroincidencias

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Semana 18. Base de datos local de la app (archivo "registro_incidencias.db").
 * Se crea UNA sola instancia con el contexto de aplicación.
 */
@Database(entities = [Incidencia::class], version = 1)
abstract class AppDatabase : RoomDatabase() {

    abstract fun incidenciaDao(): IncidenciaDao

    companion object {
        @Volatile
        private var instancia: AppDatabase? = null

        fun obtener(context: Context): AppDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "registro_incidencias.db"
                ).build().also { instancia = it }
            }
    }
}