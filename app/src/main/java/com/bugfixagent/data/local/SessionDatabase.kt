package com.bugfixagent.data.local

import androidx.room.*
import com.bugfixagent.data.model.Session
import com.bugfixagent.data.model.SessionStatus
import kotlinx.coroutines.flow.Flow

// ── Type Converters ───────────────────────────────────────────────────────────

class Converters {
    @TypeConverter 
    fun fromStatus(status: SessionStatus): String {
        return status.name
    }

    @TypeConverter 
    fun toStatus(value: String): SessionStatus {
        return SessionStatus.valueOf(value)
    }
}

// ── DAO ───────────────────────────────────────────────────────────────────────

@Dao
interface SessionDao {

    @Query("SELECT * FROM sessions ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<Session>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(session: Session)

    @Delete
    suspend fun delete(session: Session)

    @Query("DELETE FROM sessions WHERE id = :id")
    suspend fun deleteById(id: String)
}

// ── Database ──────────────────────────────────────────────────────────────────

@Database(
    entities = [Session::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class SessionDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao
}
