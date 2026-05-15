package com.example.nammamela.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class NammaMelaColors(
    val background: Color = Background,
    val surface: Color = Surface,
    val surfaceSecondary: Color = SurfaceSecondary,
    val primary: Color = Primary,
    val secondary: Color = Secondary,
    val success: Color = Success,
    val warning: Color = Warning,
    val danger: Color = Danger,
    val onBackground: Color = OnBackground,
    val onSurface: Color = OnSurface,
    val textSecondary: Color = TextSecondary,
    val border: Color = Border,
)

val LocalNammaMelaColors = staticCompositionLocalOf { NammaMelaColors() }

private val AppColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    secondary = Secondary,
    onSecondary = Color.White,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    error = Danger,
    onError = Color.White,
    outline = Border,
    surfaceVariant = SurfaceSecondary,
    onSurfaceVariant = TextSecondary,
)

object NammaMelaTheme {
    val colors: NammaMelaColors
        @Composable
        get() = LocalNammaMelaColors.current
}

@Composable
fun NammaMelaTheme(
    content: @Composable () -> Unit
) {
    val nammaMelaColors = NammaMelaColors()

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Background.toArgb()
            window.navigationBarColor = Surface.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    CompositionLocalProvider(LocalNammaMelaColors provides nammaMelaColors) {
        MaterialTheme(
            colorScheme = AppColorScheme,
            typography = Typography,
            content = content
        )
    }
}