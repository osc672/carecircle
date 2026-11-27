package com.carecircle.app.ui.theme

import android.app.Activity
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

private val LightColorScheme = lightColorScheme(
    primary = RoyalPurple,
    onPrimary = Color.White,
    primaryContainer = LavenderContainer,
    onPrimaryContainer = RoyalPurpleDark,
    secondary = RoyalPurpleLight,
    onSecondary = Color.White,
    background = LavenderBackground,
    onBackground = CharcoalText,
    surface = Color.White,
    onSurface = CharcoalText,
    error = EmergencyRed,
    errorContainer = EmergencyRedContainer
)

@Composable
fun CareCircleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    seniorMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme
    val typography = if (seniorMode) SeniorTypography else Typography
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = RoyalPurple.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}
