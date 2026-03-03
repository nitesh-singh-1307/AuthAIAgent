// app/src/main/java/com/bugfixagent/ui/screens/PolicyScreen.kt
package com.bugfixagent.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bugfixagent.auth.TokenVaultClient
import com.bugfixagent.ui.theme.AppColors

private data class PolicyItem(val emoji: String, val text: String, val allowed: Boolean)

private val POLICIES = listOf(
    PolicyItem("✅", "Read any file in repos you authorized",              true),
    PolicyItem("✅", "Create branches in authorized repos",                 true),
    PolicyItem("✅", "Open Pull Requests (not merge)",                      true),
    PolicyItem("✅", "Analyze code with Claude AI",                         true),
    PolicyItem("❌", "Merge or close PRs",                                  false),
    PolicyItem("❌", "Access repos you did not authorize",                  false),
    PolicyItem("❌", "Store or transmit your GitHub token to the app",      false),
    PolicyItem("❌", "Push directly to main / master",                      false),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PolicyScreen(tokenVaultClient: TokenVaultClient, onBack: () -> Unit) {
    Scaffold(
        containerColor = AppColors.bg,
        topBar = {
            TopAppBar(
                title = { Text("Agent Policy", color = AppColors.text, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = AppColors.text)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColors.surface)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier       = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    "What this agent is authorized to do on your behalf via Auth0 Token Vault",
                    color    = AppColors.muted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            items(POLICIES.size) { i ->
                val p = POLICIES[i]
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (p.allowed)
                            AppColors.success.copy(alpha = 0.08f)
                        else
                            AppColors.error.copy(alpha = 0.08f)
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(p.emoji, fontSize = 18.sp)
                        Text(
                            p.text,
                            color    = if (p.allowed) AppColors.success else AppColors.error,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // Token Vault status
            item {
                Spacer(Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                    shape  = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("🔐 Token Vault Status", color = AppColors.text, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            tokenVaultClient.vaultStatus(),
                            color    = AppColors.muted,
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Auth0 Token Vault stores your GitHub OAuth token with only the " +
                            "scopes you granted (repo + pull_request). Your backend retrieves " +
                            "it via the Management API — the token never travels to this app.",
                            color      = AppColors.subtle,
                            fontSize   = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}
