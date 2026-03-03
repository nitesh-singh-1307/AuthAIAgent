// app/src/main/java/com/bugfixagent/data/repository/AgentRepository.kt
package com.bugfixagent.data.repository

import com.bugfixagent.auth.TokenVaultClient
import com.bugfixagent.data.model.*
import com.bugfixagent.network.ApiResult
import com.bugfixagent.network.BackendApi
import com.bugfixagent.network.safeCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/** Events emitted by [AgentRepository.runAgentPipeline] */
sealed class AgentEvent {
    data class Log(val message: String, val type: LogType = LogType.INFO) : AgentEvent()
    data class AiResultReady(
        val summary: String,
        val issues: List<String>,
        val score: Int,
        val issueCount: Int
    ) : AgentEvent()
    data class PrReady(
        val url: String,
        val number: Int,
        val simulated: Boolean,
        val summary: String,
        val score: Int,
        val issueCount: Int
    ) : AgentEvent()
    data class Failure(val message: String) : AgentEvent()
}

@Singleton
class AgentRepository @Inject constructor(
    private val api: BackendApi,
    private val tokenVaultClient: TokenVaultClient,
    private val sessionRepository: SessionRepository
) {

    /**
     * Runs the full bug-fix pipeline as a cold Flow<AgentEvent>.
     *
     * Steps:
     *   1. Refresh Auth0 token (TokenVaultClient)
     *   2. Read code from GitHub (via backend → Token Vault → GitHub API)
     *   3. Analyze with Claude (via backend → Anthropic API)
     *   4. Create PR on GitHub (via backend → Token Vault → GitHub API)
     *
     * Callers collect this Flow in a ViewModel; each emission updates the UI log.
     */
    fun runAgentPipeline(
        owner: String,
        repo: String,
        filePath: String,
        bugDescription: String = ""
    ): Flow<AgentEvent> = flow {

        // ── Step 1: Auth token ────────────────────────────────────────────────
        emit(AgentEvent.Log("🔐 Validating Auth0 token…"))
        val authHeader = try {
            tokenVaultClient.getAuthorizationHeader()
        } catch (e: Exception) {
            emit(AgentEvent.Failure("Auth failed: ${e.message}"))
            return@flow
        }
        emit(AgentEvent.Log("✅ Token valid — Token Vault ready", LogType.SUCCESS))

        // ── Step 2: Read file ─────────────────────────────────────────────────
        emit(AgentEvent.Log("📖 Reading $owner/$repo/$filePath…"))
        val fileResult = safeCall {
            api.readFile(authHeader, ReadFileRequest(owner, repo, filePath))
        }
        val fileData = when (fileResult) {
            is ApiResult.Success -> {
                emit(AgentEvent.Log("✅ ${fileResult.data.content.length} chars fetched", LogType.SUCCESS))
                fileResult.data
            }
            is ApiResult.Error -> {
                emit(AgentEvent.Failure("GitHub read failed [${fileResult.code}]: ${fileResult.message}"))
                return@flow
            }
        }

        // ── Step 3: Claude analysis ───────────────────────────────────────────
        emit(AgentEvent.Log("🤖 Sending to Claude for analysis…", LogType.AI))
        val aiResult = safeCall {
            api.analyzeCode(
                authHeader,
                AnalyzeRequest(
                    code           = fileData.content,
                    filePath       = filePath,
                    bugDescription = bugDescription
                )
            )
        }
        val aiData = when (aiResult) {
            is ApiResult.Success -> {
                val d = aiResult.data
                emit(AgentEvent.Log("✅ Claude found ${d.issueCount} issue(s) — score ${d.score}/100", LogType.AI))
                emit(AgentEvent.Log("💡 ${d.summary}", LogType.AI))
                emit(AgentEvent.AiResultReady(d.summary, d.issues, d.score, d.issueCount))
                d
            }
            is ApiResult.Error -> {
                emit(AgentEvent.Failure("AI analysis failed [${aiResult.code}]: ${aiResult.message}"))
                return@flow
            }
        }

        // ── Step 4: Create PR ─────────────────────────────────────────────────
        val branchName = "ai-fix-${System.currentTimeMillis()}"
        emit(AgentEvent.Log("🚀 Creating PR on branch $branchName…"))

        val prResult = safeCall {
            api.createPullRequest(
                authHeader,
                CreatePrRequest(
                    owner       = owner,
                    repo        = repo,
                    filePath    = filePath,
                    fixedCode   = aiData.fixedCode,
                    originalSha = fileData.sha,
                    branchName  = branchName,
                    prTitle     = "🤖 AI Bug Fix: $filePath",
                    prBody      = buildPrBody(aiData)
                )
            )
        }
        when (prResult) {
            is ApiResult.Success -> {
                val pr = prResult.data
                val label = if (pr.simulated) "simulated PR" else "PR #${pr.number}"
                emit(AgentEvent.Log("✅ $label created: ${pr.url}", LogType.SUCCESS))
                emit(AgentEvent.PrReady(
                    url       = pr.url,
                    number    = pr.number,
                    simulated = pr.simulated,
                    summary   = aiData.summary,
                    score     = aiData.score,
                    issueCount = aiData.issueCount
                ))
            }
            is ApiResult.Error -> {
                emit(AgentEvent.Failure("PR creation failed [${prResult.code}]: ${prResult.message}"))
            }
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun buildPrBody(ai: AnalyzeResponse): String = buildString {
        appendLine("## 🤖 BugFix AI Agent Report")
        appendLine()
        appendLine("**Confidence score:** ${ai.score}/100")
        appendLine()
        appendLine("**Summary:** ${ai.summary}")
        if (ai.issues.isNotEmpty()) {
            appendLine()
            appendLine("**Issues fixed:**")
            ai.issues.forEach { appendLine("- $it") }
        }
        appendLine()
        appendLine("---")
        appendLine("*Generated via Auth0 Token Vault — GitHub token never left Auth0 infrastructure.*")
    }
}
