// app/src/main/java/com/bugfixagent/viewmodel/AuthViewModel.kt
package com.bugfixagent.viewmodel

import androidx.activity.ComponentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bugfixagent.auth.Auth0Manager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoggedIn: Boolean = false,
    val isLoading: Boolean  = false,
    val userEmail: String   = "",
    val error: String?      = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth0Manager: Auth0Manager
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    init {
        // On cold start: check if CredentialsManager has a valid/refreshable token
        _state.value = _state.value.copy(isLoggedIn = auth0Manager.hasValidCredentials())
    }

    fun login(activity: ComponentActivity) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val credentials = auth0Manager.login(activity)
                val email = decodeEmailFromIdToken(credentials.idToken)
                _state.value = _state.value.copy(
                    isLoggedIn = true,
                    isLoading  = false,
                    userEmail  = email
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error     = e.message ?: "Login failed"
                )
            }
        }
    }

    fun logout(activity: ComponentActivity) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            auth0Manager.logout(activity)
            _state.value = AuthUiState(isLoggedIn = false)
        }
    }

    /**
     * JWT payload is base64url-encoded JSON.
     * Decodes without an external library — safe for MVP.
     */
    private fun decodeEmailFromIdToken(idToken: String?): String {
        if (idToken == null) return ""
        return try {
            val payload = idToken.split(".").getOrNull(1) ?: return ""
            val padded  = payload.padEnd((payload.length + 3) / 4 * 4, '=')
            val decoded = android.util.Base64.decode(padded,
                android.util.Base64.URL_SAFE or android.util.Base64.NO_PADDING)
            org.json.JSONObject(String(decoded)).optString("email", "")
        } catch (_: Exception) { "" }
    }
}
