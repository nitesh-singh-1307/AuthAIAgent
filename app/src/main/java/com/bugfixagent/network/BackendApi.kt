// app/src/main/java/com/bugfixagent/network/BackendApi.kt
package com.bugfixagent.network

import com.bugfixagent.data.model.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

/**
 * Retrofit interface for the Express backend.
 *
 * Every endpoint requires `Authorization: Bearer {auth0AccessToken}`.
 * The backend validates the JWT, extracts `sub`, then calls Token Vault
 * to retrieve the user's GitHub token before acting.
 */
interface BackendApi {

    /** Step 2 — Read a file from the user's GitHub repo. */
    @POST("api/github/read-file")
    suspend fun readFile(
        @Header("Authorization") auth: String,
        @Body body: ReadFileRequest
    ): Response<ReadFileResponse>

    /** Step 3 — Analyze code with Claude and return a fix. */
    @POST("api/ai/analyze")
    suspend fun analyzeCode(
        @Header("Authorization") auth: String,
        @Body body: AnalyzeRequest
    ): Response<AnalyzeResponse>

    /** Step 4 — Create a GitHub PR with the fixed code. */
    @POST("api/github/create-pr")
    suspend fun createPullRequest(
        @Header("Authorization") auth: String,
        @Body body: CreatePrRequest
    ): Response<CreatePrResponse>
}
