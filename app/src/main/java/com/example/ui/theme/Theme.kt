package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = NeonPurple,
    secondary = NeonCyan,
    tertiary = NeonPink,
    background = CyberDarkBg,
    surface = CyberCardBg,
    onPrimary = WhiteGhost,
    onSecondary = CyberDarkBg,
    onTertiary = WhiteGhost,
    onBackground = WhiteGhost,
    onSurface = WhiteGhost,
    primaryContainer = CyberCardBgElevated,
    onPrimaryContainer = WhiteGhost
)

private val LightColorScheme = lightColorScheme(
    primary = NeonPurple,
    secondary = NeonCyan,
    tertiary = NeonPink,
    background = CyberDarkBg,
    surface = CyberCardBg,
    onPrimary = Color.White,
    onSecondary = WhiteGhost,
    onBackground = WhiteGhost,
    onSurface = WhiteGhost
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Use the Bento Grid warm light theme by default
    dynamicColor: Boolean = false, // Set false to preserve our gorgeous M3 bento colors
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
