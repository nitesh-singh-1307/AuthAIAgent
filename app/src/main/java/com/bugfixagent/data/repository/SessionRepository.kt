// app/src/main/java/com/bugfixagent/data/repository/SessionRepository.kt
package com.bugfixagent.data.repository

import com.bugfixagent.data.local.SessionDao
import com.bugfixagent.data.model.Session
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepository @Inject constructor(private val dao: SessionDao) {

    /** Hot Flow from Room — emits new list on every DB change. */
    fun observeSessions(): Flow<List<Session>> = dao.observeAll()

    suspend fun upsert(session: Session) = dao.upsert(session)

    suspend fun delete(session: Session) = dao.delete(session)
}
