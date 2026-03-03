// app/src/main/java/com/bugfixagent/viewmodel/AgentViewModel.kt
package com.bugfixagent.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bugfixagent.data.model.*
import com.bugfixagent.data.repository.AgentEvent
import com.bugfixagent.data.repository.AgentRepository
import com.bugfixagent.data.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── UI State ──────────────────────────────────────────────────────────────────

enum class AgentPhase { IDLE, RUNNING, SUCCESS, ERROR }

data class AgentUiState(
    val phase: AgentPhase        = AgentPhase.IDLE,
    val log: List<AgentLogEntry> = emptyList(),
    val score: Int               = 0,
    val issueCount: Int          = 0,
    val summary: String          = "",
    val prUrl: String?           = null,
    val prNumber: Int?           = null,
    val prSimulated: Boolean     = false,
    val error: String?           = null
)

// ── ViewModel ─────────────────────────────────────────────────────────────────

@HiltViewModel
class AgentViewModel @Inject constructor(
    private val agentRepository: AgentRepository,
    private val sessionRepository: SessionRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AgentUiState())
    val state: StateFlow<AgentUiState> = _state.asStateFlow()

    /**
     * Kicks off the 4-step agent pipeline.
     * Collects [AgentEvent]s and maps them to [AgentUiState] mutations.
     * Also persists the result as a [Session] to Room.
     */
    fun runAgent(
        owner: String,
        repo: String,
        filePath: String,
        bugDescription: String = ""
    ) {
        if (_state.value.phase == AgentPhase.RUNNING) return // guard double-tap

        // Reset to running state
        _state.value = AgentUiState(phase = AgentPhase.RUNNING)

        viewModelScope.launch {
            agentRepository.runAgentPipeline(owner, repo, filePath, bugDescription)
                .collect { event ->
                    when (event) {
                        is AgentEvent.Log -> appendLog(event.message, event.type)

                        is AgentEvent.AiResultReady -> {
                            _state.update {
                                it.copy(
                                    score      = event.score,
                                    issueCount = event.issueCount,
                                    summary    = event.summary
                                )
                            }
                        }

                        is AgentEvent.PrReady -> {
                            _state.update {
                                it.copy(
                                    phase       = AgentPhase.SUCCESS,
                                    prUrl       = event.url,
                                    prNumber    = event.number,
                                    prSimulated = event.simulated
                                )
                            }
                            // Persist to Room
                            sessionRepository.upsert(
                                Session(
                                    repoOwner  = owner,
                                    repoName   = repo,
                                    filePath   = filePath,
                                    prUrl      = event.url,
                                    prNumber   = event.number,
                                    status     = SessionStatus.SUCCESS,
                                    aiFeedback = event.summary,
                                    score      = event.score,
                                    issueCount = event.issueCount
                                )
                            )
                        }

                        is AgentEvent.Failure -> {
                            appendLog(event.message, LogType.ERROR)
                            _state.update { it.copy(phase = AgentPhase.ERROR, error = event.message) }
                            // Persist failed session
                            sessionRepository.upsert(
                                Session(
                                    repoOwner  = owner,
                                    repoName   = repo,
                                    filePath   = filePath,
                                    status     = SessionStatus.FAILED,
                                    aiFeedback = event.message
                                )
                            )
                        }
                    }
                }
        }
    }

    fun reset() {
        _state.value = AgentUiState()
    }

    private fun appendLog(message: String, type: LogType = LogType.INFO) {
        _state.update { s ->
            s.copy(log = s.log + AgentLogEntry(message = message, type = type))
        }
    }
}
