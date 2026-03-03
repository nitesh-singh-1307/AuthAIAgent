// app/src/main/java/com/bugfixagent/viewmodel/SessionViewModel.kt
package com.bugfixagent.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bugfixagent.data.model.Session
import com.bugfixagent.data.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SessionsUiState(
    val sessions: List<Session> = emptyList(),
    val isLoading: Boolean      = true
)

@HiltViewModel
class SessionViewModel @Inject constructor(
    private val repo: SessionRepository
) : ViewModel() {

    val state: StateFlow<SessionsUiState> = repo.observeSessions()
        .map { SessionsUiState(sessions = it, isLoading = false) }
        .stateIn(
            scope         = viewModelScope,
            started       = SharingStarted.WhileSubscribed(5_000),
            initialValue  = SessionsUiState(isLoading = true)
        )

    fun delete(session: Session) {
        viewModelScope.launch { repo.delete(session) }
    }
}
