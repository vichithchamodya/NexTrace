package com.example.nextrace.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary            = ElectricBlueLt,
    onPrimary          = NavyDark,
    primaryContainer   = Color(0xFF002080),
    onPrimaryContainer = SkyBlue,
    secondary          = TealAccent,
    onSecondary        = NavyDark,
    secondaryContainer = Color(0xFF004D3B),
    onSecondaryContainer = Color(0xFFB0FFE8),
    tertiary           = AmberAccent,
    onTertiary         = NavyDark,
    tertiaryContainer  = Color(0xFF4A3800),
    onTertiaryContainer= Color(0xFFFFDF99),
    error              = ErrorRed,
    onError            = Color.White,
    errorContainer     = Color(0xFF5C0000),
    onErrorContainer   = Color(0xFFFFB4AB),
    background         = NavyDark,
    onBackground       = OnSurfaceLight,
    surface            = SurfaceDark,
    onSurface          = OnSurfaceLight,
    surfaceVariant     = SurfaceCard,
    onSurfaceVariant   = SubtleGrey,
    outline            = Color(0xFF2E3D50),
    outlineVariant     = Color(0xFF1C2B3A),
    inversePrimary     = ElectricBlue,
    surfaceTint        = ElectricBlueLt
)

private val LightColorScheme = lightColorScheme(
    primary            = LightPrimary,
    onPrimary          = LightOnPrimary,
    primaryContainer   = LightPrimaryContainer,
    onPrimaryContainer = Color(0xFF001A6E),
    secondary          = LightSecondary,
    onSecondary        = Color.White,
    secondaryContainer = Color(0xFFB0F5E4),
    onSecondaryContainer = Color(0xFF003828),
    tertiary           = Color(0xFFE6A800),
    onTertiary         = Color.White,
    tertiaryContainer  = Color(0xFFFFEFBF),
    onTertiaryContainer= Color(0xFF3A2800),
    error              = ErrorRed,
    onError            = Color.White,
    errorContainer     = Color(0xFFFFDAD6),
    onErrorContainer   = Color(0xFF410002),
    background         = LightBackground,
    onBackground       = LightOnBackground,
    surface            = LightSurface,
    onSurface          = LightOnBackground,
    surfaceVariant     = Color(0xFFE4EBFF),
    onSurfaceVariant   = Color(0xFF44546A),
    outline            = Color(0xFFB0BEC5),
    outlineVariant     = Color(0xFFD6E0F0),
    inversePrimary     = ElectricBlueLt
)

@Composable
fun NexTraceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}