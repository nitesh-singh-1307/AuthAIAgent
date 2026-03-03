// app/src/main/java/com/bugfixagent/data/model/GitHubModels.kt
package com.bugfixagent.data.model

/** Lightweight GitHub repo descriptor entered by the user. */
data class RepoTarget(
    val owner: String,
    val repo: String,
    val filePath: String
) {
    fun isValid() = owner.isNotBlank() && repo.isNotBlank() && filePath.isNotBlank()
    override fun toString() = "$owner/$repo/$filePath"
}
