package dev.spen.diagnostic

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

internal const val MAX_NOTE_LENGTH = 16000

@Entity(tableName = "quick_notes")
data class QuickNote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val updatedAt: Long
)

@Dao
interface QuickNoteDao {
    @Query("SELECT * FROM quick_notes ORDER BY updatedAt DESC, id DESC")
    fun observe(): Flow<List<QuickNote>>

    @Upsert
    suspend fun save(note: QuickNote)

    @Delete
    suspend fun delete(note: QuickNote)
}

@Database(entities = [QuickNote::class], version = 1)
abstract class QuickNotesDatabase : RoomDatabase() {
    abstract fun notes(): QuickNoteDao

    companion object {
        @Volatile private var instance: QuickNotesDatabase? = null

        fun get(context: Context): QuickNotesDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, QuickNotesDatabase::class.java, "quick-notes.db"
            ).build().also { instance = it }
        }
    }
}
