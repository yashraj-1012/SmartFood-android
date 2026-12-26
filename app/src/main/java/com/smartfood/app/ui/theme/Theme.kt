package com.smartfood.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SmartFoodLightColorScheme = lightColorScheme(
    primary = GreenPrimary, onPrimary = SurfaceLight,
    secondary = GreenDark, onSecondary = SurfaceLight,
    background = BackgroundLight, onBackground = TextPrimary,
    surface = SurfaceLight, onSurface = TextPrimary,
    surfaceVariant = GreenSoft, onSurfaceVariant = TextSecondary
)

private val SmartFoodDarkColorScheme = darkColorScheme(
    primary = Color(0xFFA8E063), onPrimary = Color(0xFF183326),
    secondary = Color(0xFF8FC9A5), onSecondary = Color(0xFF173326),
    background = Color(0xFF101713), onBackground = Color(0xFFE8F0E9),
    surface = Color(0xFF19231D), onSurface = Color(0xFFE8F0E9),
    surfaceVariant = Color(0xFF26362C), onSurfaceVariant = Color(0xFFB6C6BA),
    outline = Color(0xFF52665A)
)

/** mode values: system, light, dark */
@Composable
fun SmartFoodTheme(mode: String = "system", content: @Composable () -> Unit) {
    val useDarkTheme = when (mode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (useDarkTheme) SmartFoodDarkColorScheme else SmartFoodLightColorScheme,
        typography = SmartFoodTypography,
        content = content
    )
}
