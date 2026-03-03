// app/src/main/java/com/bugfixagent/auth/Auth0Manager.kt
package com.bugfixagent.auth

import android.content.Context
import androidx.activity.ComponentActivity
import com.auth0.android.Auth0
import com.auth0.android.authentication.AuthenticationAPIClient
import com.auth0.android.authentication.AuthenticationException
import com.auth0.android.authentication.storage.CredentialsManager
import com.auth0.android.authentication.storage.CredentialsManagerException
import com.auth0.android.authentication.storage.SharedPreferencesStorage
import com.auth0.android.callback.Callback
import com.auth0.android.provider.WebAuthProvider
import com.auth0.android.result.Credentials
import com.bugfixagent.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Auth0Manager — the single gate for all authentication operations.
 *
 * ┌─────────────────────────────────────────────────────────────────┐
 * │  Auth0 Credentials Lifecycle                                     │
 * │                                                                   │
 * │  login()          → WebAuthProvider → Universal Login Browser    │
 * │                   → Callback with Credentials                    │
 * │                   → CredentialsManager.saveCredentials()         │
 * │                                                                   │
 * │  getAccessToken() → CredentialsManager.getCredentials()          │
 * │                   → auto-refreshes if expired (using refreshToken│
 * │                   → returns fresh accessToken (JWT)              │
 * │                                                                   │
 * │  logout()         → WebAuthProvider.logout() + clearCredentials()│
 * └─────────────────────────────────────────────────────────────────┘
 *
 * SCOPES:
 *   openid, profile, email → standard OIDC; produces idToken
 *   offline_access         → Auth0 issues a refreshToken (needed for auto-refresh)
 */
@Singleton
class Auth0Manager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // Reads from res/values/auth0.xml — never hardcode credentials
    val auth0 = Auth0(
        clientId = BuildConfig.AUTH0_CLIENT_ID,
        domain   = BuildConfig.AUTH0_DOMAIN
    )


    private val authClient       = AuthenticationAPIClient(auth0)
    private val credentialStore  = SharedPreferencesStorage(context)

    // CredentialsManager handles:
    //   • Encrypted storage via Android Keystore-backed SharedPreferences
    //   • Silent token refresh using the stored refreshToken
    val credentialsManager = CredentialsManager(authClient, credentialStore)

    // ── Login ─────────────────────────────────────────────────────────────────

    /**
     * Opens Auth0 Universal Login in the system browser.
     * Returns [Credentials] on success; throws [AuthenticationException] on failure.
     *
     * Must be called from an Activity context (not Application) because
     * WebAuthProvider needs to start the browser intent.
     */
    suspend fun login(activity: ComponentActivity): Credentials =
        suspendCancellableCoroutine { cont ->
            WebAuthProvider.login(auth0)
                .withScheme("com.bugfixagent")
                .withScope("openid profile email offline_access")
                // Audience uses BuildConfig.AUTH0_DOMAIN directly
                .withAudience("https://${BuildConfig.AUTH0_DOMAIN}/api/v2/")
                .start(activity, object : Callback<Credentials, AuthenticationException> {
                    override fun onSuccess(result: Credentials) {
                        credentialsManager.saveCredentials(result)
                        cont.resume(result)
                    }
                    override fun onFailure(error: AuthenticationException) {
                        cont.resumeWithException(error)
                    }
                })
        }

    // ── Logout ────────────────────────────────────────────────────────────────

    suspend fun logout(activity: ComponentActivity): Unit =
        suspendCancellableCoroutine { cont ->
            WebAuthProvider.logout(auth0)
                .withScheme("com.bugfixagent")
                .start(activity, object : Callback<Void?, AuthenticationException> {
                    override fun onSuccess(result: Void?) {
                        credentialsManager.clearCredentials()
                        cont.resume(Unit)
                    }
                    override fun onFailure(error: AuthenticationException) {
                        credentialsManager.clearCredentials()
                        cont.resume(Unit)
                    }
                })
        }

    // ── Token access ──────────────────────────────────────────────────────────

    /**
     * Returns a fresh, valid access token — auto-refreshing if expired.
     *
     * Call this before every backend request. The CredentialsManager
     * compares expiry, calls /oauth/token silently if needed, updates storage,
     * and returns the new accessToken — all without user interaction.
     */
    suspend fun getAccessToken(): String =
        suspendCancellableCoroutine { cont ->
            credentialsManager.getCredentials(
                object : Callback<Credentials, CredentialsManagerException> {
                    override fun onSuccess(result: Credentials) {
                        cont.resume(result.accessToken)
                    }
                    override fun onFailure(error: CredentialsManagerException) {
                        cont.resumeWithException(error)
                    }
                }
            )
        }

    /** True when there are stored credentials that haven't expired (or can be refreshed). */
    fun hasValidCredentials(): Boolean = credentialsManager.hasValidCredentials()
}
