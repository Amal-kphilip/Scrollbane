package com.amalkphilip.scrollbane.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

private val LightMaterialScheme =
    lightColorScheme(
        primary = LightScrollbaneColors.primary,
        onPrimary = Color.White,
        primaryContainer = LightScrollbaneColors.primaryContainer,
        onPrimaryContainer = LightScrollbaneColors.primary,
        background = LightScrollbaneColors.surface,
        onBackground = LightScrollbaneColors.textPrimary,
        surface = LightScrollbaneColors.card,
        onSurface = LightScrollbaneColors.textPrimary,
        surfaceVariant = LightScrollbaneColors.innerCard,
        onSurfaceVariant = LightScrollbaneColors.textSecondary,
        outline = LightScrollbaneColors.border,
        error = LightScrollbaneColors.danger,
        onError = Color.White,
    )

private val DarkMaterialScheme =
    darkColorScheme(
        primary = DarkScrollbaneColors.primary,
        onPrimary = Color.White,
        primaryContainer = DarkScrollbaneColors.primaryContainer,
        onPrimaryContainer = Color.White,
        background = DarkScrollbaneColors.surface,
        onBackground = DarkScrollbaneColors.textPrimary,
        surface = DarkScrollbaneColors.card,
        onSurface = DarkScrollbaneColors.textPrimary,
        surfaceVariant = DarkScrollbaneColors.innerCard,
        onSurfaceVariant = DarkScrollbaneColors.textSecondary,
        outline = DarkScrollbaneColors.border,
        error = DarkScrollbaneColors.danger,
        onError = Color.White,
    )

object ScrollbaneTheme {
    val colors: ScrollbaneColors
        @Composable
        @ReadOnlyComposable
        get() = LocalScrollbaneColors.current
}

@Composable
fun ScrollbaneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val customColors = if (darkTheme) DarkScrollbaneColors else LightScrollbaneColors
    val materialScheme = if (darkTheme) DarkMaterialScheme else LightMaterialScheme

    CompositionLocalProvider(LocalScrollbaneColors provides customColors) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = ScrollbaneTypography,
            shapes = ScrollbaneShapes,
            content = content,
        )
    }
}
