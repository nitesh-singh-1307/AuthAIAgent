// app/src/main/java/com/bugfixagent/ui/components/SessionCard.kt
package com.bugfixagent.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bugfixagent.data.model.Session
import com.bugfixagent.data.model.SessionStatus
import com.bugfixagent.ui.theme.AppColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SessionCard(session: Session, onDelete: () -> Unit) {
    val fmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    val (statusEmoji, statusColor) = when (session.status) {
        SessionStatus.SUCCESS     -> "✅" to AppColors.success
        SessionStatus.FAILED      -> "❌" to AppColors.error
        SessionStatus.IN_PROGRESS -> "⏳" to AppColors.warning
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = AppColors.surface),
        shape  = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {

                // Repo name
                Text(
                    text       = "${session.repoOwner}/${session.repoName}",
                    color      = AppColors.info,
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )

                // File path
                Text(
                    text     = session.filePath,
                    color    = AppColors.muted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Spacer(Modifier.height(8.dp))

                // Status + score row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text("$statusEmoji ${session.status.name}", color = statusColor, fontSize = 12.sp)

                    if (session.score > 0) ScoreBadge(session.score)

                    if (session.issueCount > 0) {
                        Text(
                            "${session.issueCount} issue${if (session.issueCount != 1) "s" else ""}",
                            color    = AppColors.muted,
                            fontSize = 11.sp
                        )
                    }
                }

                // AI feedback summary
                if (session.aiFeedback.isNotBlank()) {
                    Text(
                        text     = session.aiFeedback,
                        color    = AppColors.text,
                        fontSize = 12.sp,
                        maxLines = 2,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                // PR link
                session.prUrl?.let {
                    Text(
                        text     = "PR #${session.prNumber}",
                        color    = AppColors.info,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                // Timestamp
                Text(
                    text     = fmt.format(Date(session.createdAt)),
                    color    = AppColors.subtle,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Delete", tint = AppColors.subtle)
            }
        }
    }
}

@Composable
fun ScoreBadge(score: Int) {
    val color = when {
        score >= 80 -> AppColors.success
        score >= 50 -> AppColors.warning
        else        -> AppColors.error
    }
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text("$score/100", color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
