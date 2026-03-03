// app/src/main/java/com/bugfixagent/ui/components/AgentLogItem.kt
package com.bugfixagent.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bugfixagent.data.model.AgentLogEntry
import com.bugfixagent.data.model.LogType
import com.bugfixagent.ui.theme.AppColors

@Composable
fun AgentLogItem(entry: AgentLogEntry) {
    val color: Color = when (entry.type) {
        LogType.SUCCESS -> AppColors.success
        LogType.ERROR   -> AppColors.error
        LogType.AI      -> AppColors.warning
        LogType.SYSTEM  -> AppColors.info
        LogType.INFO    -> AppColors.text
    }
    Text(
        text       = entry.message,
        color      = color,
        fontSize   = 12.sp,
        fontFamily = FontFamily.Monospace,
        lineHeight = 18.sp,
        modifier   = Modifier.padding(vertical = 2.dp)
    )
}
