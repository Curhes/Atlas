package com.tuaatlas.travel.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TuaAtlasColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    secondary = LimeAccent,
    onSecondary = OnLimeDark,
    background = CreamBackground,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = SoftPillSurface,
    onSurfaceVariant = TextSecondary,
    outline = CardBorder
)

@Composable
fun TuaAtlasTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TuaAtlasColorScheme,
        typography = TuaAtlasTypography,
        content = content
    )
}
