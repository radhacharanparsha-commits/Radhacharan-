package com.example.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = ImmersiveSaffron,
    onPrimary = ImmersiveBgDark,
    primaryContainer = ImmersiveCardBg1,
    onPrimaryContainer = ImmersiveSaffron,
    secondary = ImmersiveGoldStart,
    onSecondary = ImmersiveBgDark,
    secondaryContainer = ImmersiveCardBg2,
    onSecondaryContainer = ImmersiveSaffron,
    tertiary = ImmersiveTeal,
    onTertiary = ImmersiveBgDark,
    background = ImmersiveBgDark,
    onBackground = ImmersiveTextCream,
    surface = ImmersiveCardBg1,
    onSurface = ImmersiveTextCream,
    surfaceVariant = ImmersiveCardBg2,
    onSurfaceVariant = ImmersiveSaffron,
    outline = ImmersiveMutedGrey
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF8C3E00), // Rich dark clay saffron for high contrast light mode
    onPrimary = ImmersiveBgLight,
    primaryContainer = ImmersiveBgLight,
    onPrimaryContainer = Color(0xFF8C3E00),
    secondary = ImmersiveSaffron,
    onSecondary = ImmersiveBgDark,
    secondaryContainer = Color(0xFFF7ECE1), // Light Sandalwood card backgrounds
    onSecondaryContainer = Color(0xFF8C3E00),
    tertiary = ImmersiveTeal,
    onTertiary = ImmersiveBgLight,
    background = ImmersiveBgLight,
    onBackground = Color(0xFF2E1C1A),
    surface = Color(0xFFFFFDFA),
    onSurface = Color(0xFF2E1C1A),
    surfaceVariant = Color(0xFFF7ECE1),
    onSurfaceVariant = Color(0xFF8C3E00),
    outline = ImmersiveMutedGrey
)

private fun Context.findActivity(): Activity? {
    var cur = this
    while (cur is ContextWrapper) {
        if (cur is Activity) return cur
        cur = cur.baseContext
    }
    return null
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // We force a high-fidelity spiritual dark theme or light theme based on user's system
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context.findActivity()
            if (activity != null) {
                val window = activity.window
                window.statusBarColor = colorScheme.background.toArgb()
                window.navigationBarColor = colorScheme.background.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
