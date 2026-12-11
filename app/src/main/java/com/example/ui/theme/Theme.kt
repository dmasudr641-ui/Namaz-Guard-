package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalNamazColors = staticCompositionLocalOf { EmeraldTokens }

val NamazShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp)
)

object NamazTheme {
    val colors: NamazColorTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalNamazColors.current
}

@Composable
fun NamazGuardTheme(
    variation: AppThemeVariation = AppThemeVariation.DEFAULT_GREEN,
    content: @Composable () -> Unit
) {
    val tokens = tokensForVariation(variation)
    val colorScheme = darkColorScheme(
        primary = tokens.accentPrimary,
        onPrimary = Color(0xFF031A10),
        primaryContainer = tokens.accentSecondary,
        onPrimaryContainer = Color.White,
        secondary = tokens.goldAccent,
        onSecondary = Color(0xFF1F1602),
        background = tokens.bgDeep,
        onBackground = tokens.textPrimary,
        surface = tokens.cardSurface,
        onSurface = tokens.textPrimary,
        surfaceVariant = tokens.cardSurfaceElevated,
        onSurfaceVariant = tokens.textSecondary,
        outline = tokens.glassBorder,
        error = tokens.dangerRed,
        onError = Color.White
    )

    CompositionLocalProvider(LocalNamazColors provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NamazTypography,
            shapes = NamazShapes,
            content = content
        )
    }
}
