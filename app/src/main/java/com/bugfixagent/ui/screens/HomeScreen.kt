// app/src/main/java/com/bugfixagent/ui/screens/HomeScreen.kt
package com.bugfixagent.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bugfixagent.ui.components.SessionCard
import com.bugfixagent.ui.theme.AppColors
import com.bugfixagent.viewmodel.AuthUiState
import com.bugfixagent.viewmodel.SessionsUiState
import com.bugfixagent.viewmodel.SessionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    authState: AuthUiState,
    sessionsState: SessionsUiState,
    sessionViewModel: SessionViewModel,
    onStartAgent: () -> Unit,
    onPolicy: () -> Unit,
    onLogout: () -> Unit
) {
    Scaffold(
        containerColor = AppColors.bg,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("BugFix Agent", fontWeight = FontWeight.Bold, color = AppColors.text)
                        if (authState.userEmail.isNotBlank()) {
                            Text(authState.userEmail, color = AppColors.muted, fontSize = 11.sp)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColors.surface),
                actions = {
                    IconButton(onClick = onPolicy) {
                        Icon(Icons.Default.Policy, "Policy", tint = AppColors.muted)
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, "Logout", tint = AppColors.muted)
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick          = onStartAgent,
                containerColor   = AppColors.info,
                contentColor     = AppColors.bg
            ) {
                Text("🔧  Fix My Bug", fontWeight = FontWeight.Bold)
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            when {
                sessionsState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color    = AppColors.info
                    )
                }

                sessionsState.sessions.isEmpty() -> {
                    Column(
                        modifier            = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🔍", fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("No sessions yet", color = AppColors.text, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            "Tap 'Fix My Bug' to start the agent",
                            color    = AppColors.muted,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding      = PaddingValues(top = 12.dp, bottom = 88.dp)
                    ) {
                        item {
                            Text(
                                "Past Sessions",
                                color      = AppColors.text,
                                fontWeight = FontWeight.Bold,
                                fontSize   = 16.sp,
                                modifier   = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        items(
                            items = sessionsState.sessions,
                            key   = { it.id }  // stable keys → smooth animated reorder
                        ) { session ->
                            SessionCard(
                                session  = session,
                                onDelete = { sessionViewModel.delete(session) }
                            )
                        }
                    }
                }
            }
        }
    }
}
