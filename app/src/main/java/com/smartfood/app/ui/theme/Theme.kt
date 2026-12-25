package com.smartfood.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SmartFoodLightColorScheme = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = SurfaceLight,
    secondary = GreenDark,
    onSecondary = SurfaceLight,
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceLight,
    onSurface = TextPrimary,
    surfaceVariant = GreenSoft,
    onSurfaceVariant = TextSecondary
)

@Composable
fun SmartFoodTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SmartFoodLightColorScheme,
        typography = SmartFoodTypography,
        content = content
    )
}
