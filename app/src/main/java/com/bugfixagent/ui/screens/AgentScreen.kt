// app/src/main/java/com/bugfixagent/ui/screens/AgentScreen.kt
package com.bugfixagent.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bugfixagent.ui.components.AgentLogItem
import com.bugfixagent.ui.components.ScoreBadge
import com.bugfixagent.ui.theme.AppColors
import com.bugfixagent.viewmodel.AgentPhase
import com.bugfixagent.viewmodel.AgentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgentScreen(viewModel: AgentViewModel, onBack: () -> Unit) {

    val state by viewModel.state.collectAsState()
    val uriHandler = LocalUriHandler.current
    val logState = rememberLazyListState()

    // Auto-scroll log to newest entry
    LaunchedEffect(state.log.size) {
        if (state.log.isNotEmpty()) logState.animateScrollToItem(state.log.lastIndex)
    }

    // Input fields (only needed before run)
    var owner by remember { mutableStateOf("") }
    var repo by remember { mutableStateOf("") }
    var filePath by remember { mutableStateOf("") }
    var bugDescription by remember { mutableStateOf("") }

    Scaffold(
        containerColor = AppColors.bg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (state.phase) {
                            AgentPhase.IDLE -> "Configure Agent"
                            AgentPhase.RUNNING -> "Agent Running…"
                            AgentPhase.SUCCESS -> "Fix Complete ✅"
                            AgentPhase.ERROR -> "Agent Error ❌"
                        },
                        color = AppColors.text,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.reset()
                        onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = AppColors.text)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColors.surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // ── Input panel (hidden while running/done) ───────────────────────
            if (state.phase == AgentPhase.IDLE) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "GitHub Target",
                            color = AppColors.muted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        GhField(value = owner, onChange = { owner = it }, label = "owner")
                        GhField(value = repo, onChange = { repo = it }, label = "repo")
                        GhField(
                            value = filePath,
                            onChange = { filePath = it },
                            label = "src/main/Foo.kt"
                        )

                        OutlinedTextField(
                            value = bugDescription,
                            onValueChange = { bugDescription = it },
                            placeholder = {
                                Text(
                                    "Optional: describe the bug…",
                                    color = AppColors.subtle
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3,
                            colors = ghFieldColors(),
                            shape = RoundedCornerShape(8.dp),
                            label = {
                                Text(
                                    "Bug description",
                                    color = AppColors.muted,
                                    fontSize = 11.sp
                                )
                            }
                        )

                        Spacer(Modifier.height(4.dp))

                        Button(
                            onClick = {
                                viewModel.runAgent(
                                    owner = owner.trim(),
                                    repo = repo.trim(),
                                    filePath = filePath.trim(),
                                    bugDescription = bugDescription.trim()
                                )
                            },
                            enabled = owner.isNotBlank() && repo.isNotBlank() && filePath.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.info)
                        ) {
                            Text("🔧  Run Agent", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
            }

            // ── Live log ──────────────────────────────────────────────────────
            if (state.log.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Agent Log", color = AppColors.muted, fontSize = 12.sp)
                            if (state.phase == AgentPhase.RUNNING) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(12.dp),
                                        strokeWidth = 2.dp,
                                        color = AppColors.info
                                    )
                                    Text("Running…", color = AppColors.info, fontSize = 11.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        LazyColumn(state = logState) {
                            items(state.log) { entry -> AgentLogItem(entry) }
                        }
                    }
                }
            }

            // ── AI Score card ─────────────────────────────────────────────────
            if (state.score > 0) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ScoreBadge(state.score)
                        Column {
                            Text("Claude Analysis", color = AppColors.muted, fontSize = 11.sp)
                            Text(
                                state.summary,
                                color = AppColors.text,
                                fontSize = 13.sp,
                                maxLines = 3
                            )
                        }
                    }
                }
            }

            // ── PR success ────────────────────────────────────────────────────
            state.prUrl?.let { url ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = AppColors.success.copy(alpha = 0.10f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        val label =
                            if (state.prSimulated) "Simulated PR (MVP mode)" else "Pull Request Created"
                        Text("✅ $label", color = AppColors.success, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { if (!state.prSimulated) uriHandler.openUri(url) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AppColors.info)
                        ) {
                            Text(if (state.prSimulated) "PR #${state.prNumber} (simulated)" else "Open PR #${state.prNumber} on GitHub")
                        }
                    }
                }
            }

            // ── Error ─────────────────────────────────────────────────────────
            state.error?.let { err ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = AppColors.error.copy(alpha = 0.12f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "❌ $err",
                        color = AppColors.error,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            // ── Run again ─────────────────────────────────────────────────────
            if (state.phase == AgentPhase.SUCCESS || state.phase == AgentPhase.ERROR) {
                Button(
                    onClick = { viewModel.reset() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.border)
                ) {
                    Text("Run Again", color = AppColors.text)
                }
            }
        }
    }
}

// ── Shared text-field helpers ─────────────────────────────────────────────────

@Composable
private fun GhField(value: String, onChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(label, color = AppColors.subtle) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        colors = ghFieldColors(),
        shape = RoundedCornerShape(8.dp)
    )
}

@Composable
private fun ghFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = AppColors.text,
    unfocusedTextColor = AppColors.text,
    focusedBorderColor = AppColors.info,
    unfocusedBorderColor = AppColors.border,
    focusedContainerColor = AppColors.bg,
    unfocusedContainerColor = AppColors.bg
)
