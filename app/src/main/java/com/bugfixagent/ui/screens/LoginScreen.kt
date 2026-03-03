// app/src/main/java/com/bugfixagent/ui/screens/LoginScreen.kt
package com.bugfixagent.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bugfixagent.ui.theme.AppColors
import com.bugfixagent.viewmodel.AuthUiState

@Composable
fun LoginScreen(state: AuthUiState, onLogin: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(AppColors.bg, AppColors.surface))
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier            = Modifier.padding(32.dp).fillMaxWidth()
        ) {
            Text("🤖", fontSize = 72.sp)
            Spacer(Modifier.height(20.dp))

            Text(
                "BugFix AI Agent",
                color      = AppColors.text,
                fontSize   = 30.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))

            Text(
                "Log in with Auth0 → Agent securely reads your GitHub\ncode via Token Vault → Claude suggests a fix → PR created.",
                color       = AppColors.muted,
                fontSize    = 14.sp,
                textAlign   = TextAlign.Center,
                lineHeight  = 21.sp
            )
            Spacer(Modifier.height(40.dp))

            Button(
                onClick  = onLogin,
                enabled  = !state.isLoading,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(13.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = AppColors.success)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        color    = AppColors.text,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Login with Auth0", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            state.error?.let {
                Spacer(Modifier.height(18.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = AppColors.error.copy(alpha = 0.15f)),
                    shape  = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        "⚠️ $it",
                        color    = AppColors.error,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Spacer(Modifier.height(36.dp))
            Text(
                "🔒 GitHub token stored in Auth0 Token Vault\nNever touches your device",
                color      = AppColors.subtle,
                fontSize   = 11.sp,
                textAlign  = TextAlign.Center,
                lineHeight = 16.sp
            )
        }
    }
}
