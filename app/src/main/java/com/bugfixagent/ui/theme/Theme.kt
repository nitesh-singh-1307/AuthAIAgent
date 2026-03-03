// app/src/main/java/com/bugfixagent/ui/theme/Theme.kt
package com.bugfixagent.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// GitHub-inspired dark palette
private val DarkColorScheme = darkColorScheme(
    primary          = Color(0xFF58A6FF),   // GitHub blue link
    onPrimary        = Color(0xFF0D1117),
    primaryContainer = Color(0xFF1F6FEB),
    background       = Color(0xFF0D1117),   // GitHub dark bg
    surface          = Color(0xFF161B22),   // GitHub card surface
    surfaceVariant   = Color(0xFF21262D),
    onBackground     = Color(0xFFE6EDF3),
    onSurface        = Color(0xFFE6EDF3),
    onSurfaceVariant = Color(0xFF8B949E),
    error            = Color(0xFFFF7B72),
    tertiary         = Color(0xFF3FB950),   // GitHub green
)

@Composable
fun BugFixAgentTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content     = content
    )
}

// Semantic colour aliases used across the UI
object AppColors {
    val success  = Color(0xFF3FB950)
    val warning  = Color(0xFFF0A82E)
    val error    = Color(0xFFFF7B72)
    val info     = Color(0xFF58A6FF)
    val surface  = Color(0xFF161B22)
    val bg       = Color(0xFF0D1117)
    val muted    = Color(0xFF8B949E)
    val subtle   = Color(0xFF484F58)
    val border   = Color(0xFF30363D)
    val text     = Color(0xFFE6EDF3)
}
