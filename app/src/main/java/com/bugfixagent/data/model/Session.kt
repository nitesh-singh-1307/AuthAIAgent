package com.bugfixagent.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class SessionStatus { SUCCESS, FAILED, IN_PROGRESS }

@Entity(tableName = "sessions")
data class Session(
    @PrimaryKey
    val id: String          = UUID.randomUUID().toString(),
    val repoOwner: String   = "",
    val repoName: String    = "",
    val filePath: String    = "",
    val prUrl: String?      = null,
    val prNumber: Int?      = null,
    val status: SessionStatus = SessionStatus.IN_PROGRESS,
    val aiFeedback: String  = "",
    val issueCount: Int     = 0,
    val score: Int          = 0,
    val createdAt: Long     = System.currentTimeMillis()
)
