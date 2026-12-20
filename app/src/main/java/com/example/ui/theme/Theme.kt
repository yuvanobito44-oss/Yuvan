package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val VibeDarkColorScheme = darkColorScheme(
    primary = VibeMagenta,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF420A23),
    onPrimaryContainer = Color(0xFFFFD9E5),
    secondary = VibeViolet,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF281A52),
    onSecondaryContainer = Color(0xFFE6DDFF),
    tertiary = VibeCyan,
    onTertiary = Color(0xFF001F26),
    background = VoidBlack,
    onBackground = InkPrimary,
    surface = ObsidianSurface,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = VoidBlack,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = SurfaceElevated,
    surfaceContainerHigh = SurfaceHigh,
    surfaceContainerHighest = SurfaceHighest,
    outline = BorderHairline,
    outlineVariant = BorderSubtle,
    error = VibeError,
    onError = Color.White,
    errorContainer = VibeErrorContainer,
    onErrorContainer = Color(0xFFFFDADB)
)

val VibeShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun VibeTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = VibeDarkColorScheme,
        typography = VibeTypography,
        shapes = VibeShapes,
        content = content
    )
}
