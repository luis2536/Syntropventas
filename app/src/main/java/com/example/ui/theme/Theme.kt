package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val CyberDarkColorScheme = darkColorScheme(
    primary = NeonGreenPrimary,
    onPrimary = CyberBlack,
    primaryContainer = NeonGreenDark,
    onPrimaryContainer = NeonGreenSecondary,
    secondary = CyberCyan,
    onSecondary = CyberBlack,
    secondaryContainer = CyberCyanDark,
    onSecondaryContainer = CyberCyan,
    tertiary = CyberAmber,
    onTertiary = CyberBlack,
    background = CyberBackground,
    onBackground = TextPrimary,
    surface = CyberSurface,
    onSurface = TextPrimary,
    surfaceVariant = CyberSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = MetallicBorder,
    outlineVariant = CyberCardBorder,
    error = CyberRed,
    onError = CyberBlack
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Default to cyber dark
    dynamicColor: Boolean = false, // Keep cyber identity
    content: @Composable () -> Unit
) {
    val colorScheme = CyberDarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            window?.let {
                it.statusBarColor = CyberBackground.toArgb()
                it.navigationBarColor = CyberBackground.toArgb()
                WindowCompat.getInsetsController(it, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(it, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
