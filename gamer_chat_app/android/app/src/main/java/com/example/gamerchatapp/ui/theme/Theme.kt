package com.example.gamerchatapp.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = TronPink,
    secondary = TronPink,
    background = TronBlack,
    surface = TronSurface,
    onPrimary = TronBlack,
    onSecondary = TronBlack,
    onBackground = TronWhite,
    onSurface = TronWhite,
)

@Composable
fun GamerChatAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(), // We will force dark theme
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme // Forcing dark theme as requested
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false // Dark theme icons
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
