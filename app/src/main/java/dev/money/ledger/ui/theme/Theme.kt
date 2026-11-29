package dev.money.ledger.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF0F766E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD4F2ED),
    onPrimaryContainer = Color(0xFF073B37),
    secondary = Color(0xFFB4653C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDCCB),
    onSecondaryContainer = Color(0xFF3E1C0B),
    background = Color(0xFFF8F6F1),
    onBackground = Color(0xFF1E2422),
    surface = Color(0xFFFFFDF8),
    onSurface = Color(0xFF1E2422),
    surfaceVariant = Color(0xFFE9EEEB),
    onSurfaceVariant = Color(0xFF46534F),
    outline = Color(0xFF75827E),
    outlineVariant = Color(0xFFC9D2CE),
    error = Color(0xFFBA1A1A),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF83D5CA),
    onPrimary = Color(0xFF003732),
    primaryContainer = Color(0xFF005048),
    onPrimaryContainer = Color(0xFF9DF2E6),
    secondary = Color(0xFFFFB693),
    onSecondary = Color(0xFF592D16),
    secondaryContainer = Color(0xFF75432A),
    onSecondaryContainer = Color(0xFFFFDCCB),
    background = Color(0xFF111614),
    onBackground = Color(0xFFE1E9E5),
    surface = Color(0xFF171D1B),
    onSurface = Color(0xFFE1E9E5),
    surfaceVariant = Color(0xFF3F4946),
    onSurfaceVariant = Color(0xFFBEC9C5),
    outline = Color(0xFF89938F),
    outlineVariant = Color(0xFF3F4946),
)

@Composable
fun MoneyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}

