// app/src/main/java/com/bugfixagent/data/model/AgentModels.kt
package com.bugfixagent.data.model

// ── Log entry shown in AgentScreen ───────────────────────────────────────────

enum class LogType { INFO, SUCCESS, ERROR, AI, SYSTEM }

data class AgentLogEntry(
    val message: String,
    val type: LogType = LogType.INFO,
    val timestamp: Long = System.currentTimeMillis()
)

// ── Backend API DTOs ──────────────────────────────────────────────────────────

data class ReadFileRequest(
    val owner: String,
    val repo: String,
    val path: String
)

data class ReadFileResponse(
    val content: String,
    val sha: String,
    val path: String
)

data class AnalyzeRequest(
    val code: String,
    val filePath: String,
    /** Optional: user's description of the bug */
    val bugDescription: String = ""
)

data class AnalyzeResponse(
    val fixedCode: String,
    val summary: String,
    val issues: List<String>,
    val score: Int,
    val issueCount: Int
)

data class CreatePrRequest(
    val owner: String,
    val repo: String,
    val filePath: String,
    val fixedCode: String,
    val originalSha: String,
    val branchName: String,
    val prTitle: String,
    val prBody: String
)

data class CreatePrResponse(
    val url: String,
    val number: Int,
    val branchName: String,
    /** true when backend simulated the PR (no real GitHub token) */
    val simulated: Boolean = false
)

data class ErrorResponse(
    val error: String,
    val details: String? = null
)
