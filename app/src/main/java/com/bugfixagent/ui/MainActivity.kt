// app/src/main/java/com/bugfixagent/ui/MainActivity.kt
package com.bugfixagent.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.*
import com.bugfixagent.auth.TokenVaultClient
import com.bugfixagent.ui.screens.*
import com.bugfixagent.ui.theme.BugFixAgentTheme
import com.bugfixagent.viewmodel.AgentViewModel
import com.bugfixagent.viewmodel.AuthViewModel
import com.bugfixagent.viewmodel.SessionViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** Simple enum nav — no Navigation Compose dependency needed for MVP. */
private enum class Screen { HOME, AGENT, POLICY }

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Hilt injects these
    private val authViewModel:    AuthViewModel    by viewModels()
    private val agentViewModel:   AgentViewModel   by viewModels()
    private val sessionViewModel: SessionViewModel by viewModels()

    @Inject lateinit var tokenVaultClient: TokenVaultClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            BugFixAgentTheme {
                val authState    by authViewModel.state.collectAsState()
                val sessionState by sessionViewModel.state.collectAsState()
                var screen       by remember { mutableStateOf(Screen.HOME) }

                when {
                    // ── Not logged in → Login screen ──────────────────────────
                    !authState.isLoggedIn -> LoginScreen(
                        state   = authState,
                        onLogin = { authViewModel.login(this) }
                    )

                    // ── Agent screen ──────────────────────────────────────────
                    screen == Screen.AGENT -> AgentScreen(
                        viewModel = agentViewModel,
                        onBack    = {
                            agentViewModel.reset()
                            screen = Screen.HOME
                        }
                    )

                    // ── Policy screen ─────────────────────────────────────────
                    screen == Screen.POLICY -> PolicyScreen(
                        tokenVaultClient = tokenVaultClient,
                        onBack           = { screen = Screen.HOME }
                    )

                    // ── Home screen (default) ─────────────────────────────────
                    else -> HomeScreen(
                        authState     = authState,
                        sessionsState = sessionState,
                        sessionViewModel = sessionViewModel,
                        onStartAgent  = { screen = Screen.AGENT },
                        onPolicy      = { screen = Screen.POLICY },
                        onLogout      = { authViewModel.logout(this) }
                    )
                }
            }
        }
    }

    /**
     * CRITICAL: Auth0 WebAuthProvider sends the login callback as a new Intent
     * via the deep-link scheme. Without forwarding it here the login callback
     * is silently dropped.
     *
     * launchMode="singleTask" in the manifest ensures this method is called
     * instead of a new Activity instance being created.
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}
