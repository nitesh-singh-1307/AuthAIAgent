// app/src/main/java/com/bugfixagent/auth/TokenVaultClient.kt
package com.bugfixagent.auth

import javax.inject.Inject
import javax.inject.Singleton

/**
 * TokenVaultClient — Android-side representation of Auth0 Token Vault.
 *
 * ┌─────────────────────────────────────────────────────────────────┐
 * │  What Token Vault actually is:                                   │
 * │                                                                   │
 * │  When a user logs in via Auth0 with GitHub social connection,    │
 * │  Auth0 stores the user's GitHub OAuth token server-side under    │
 * │  their profile (identities[].access_token in the Management API).│
 * │                                                                   │
 * │  The Android app NEVER touches the GitHub token.                 │
 * │  It sends its Auth0 JWT → your backend validates it              │
 * │  → backend calls Auth0 Management API → gets GitHub token        │
 * │  → backend calls GitHub API on behalf of user.                   │
 * └─────────────────────────────────────────────────────────────────┘
 *
 * For this MVP: the client just signals readiness; actual Token Vault
 * retrieval happens in backend/services/tokenVault.js.
 */
@Singleton
class TokenVaultClient @Inject constructor(
    private val auth0Manager: Auth0Manager
) {
    /**
     * Verifies the user is authenticated (has a valid Auth0 token).
     * The backend will use that token's `sub` claim to fetch the GitHub
     * token from Token Vault — no GitHub token ever comes to the device.
     *
     * @return The Auth0 access token to attach as `Authorization: Bearer`
     */
    suspend fun getAuthorizationHeader(): String {
        val token = auth0Manager.getAccessToken()
        return "Bearer $token"
    }

    /**
     * Returns a human-readable status for display in PolicyScreen.
     */
    fun vaultStatus(): String = if (auth0Manager.hasValidCredentials()) {
        "✅ Auth0 Token Vault active — GitHub token stored server-side"
    } else {
        "⚠️ Not authenticated — login required"
    }
}
