package com.justsmartauto.mobilevisionlab.app.ui

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

private val Ochre = Color(0xFFB07D2B)
private val OchreDeep = Color(0xFF96661F)
private val OchreLight = Color(0xFFE0B063)

private val LightColors = lightColorScheme(
    primary = Ochre,
    onPrimary = Color(0xFFFFFDF8),
    primaryContainer = Color(0xFFF1E2C6),
    onPrimaryContainer = OchreDeep,
    secondary = OchreDeep,
    onSecondary = Color(0xFFFFFDF8),
    secondaryContainer = Color(0xFFF7EEDD),
    onSecondaryContainer = OchreDeep,
    tertiary = Color(0xFF3F9B6E),
    background = Color(0xFFFAF6EE),
    onBackground = Color(0xFF3D3325),
    surface = Color(0xFFFFFDF8),
    onSurface = Color(0xFF3D3325),
    surfaceVariant = Color(0xFFF3EBDC),
    onSurfaceVariant = Color(0xFF6F6151),
    outline = Color(0xFFD8C9AE),
    outlineVariant = Color(0xFFE6DAC4),
    error = Color(0xFFB85C52)
)

private val DarkColors = darkColorScheme(
    primary = OchreLight,
    onPrimary = Color(0xFF1B1509),
    primaryContainer = Color(0xFF3B2E14),
    onPrimaryContainer = Color(0xFFF0D29A),
    secondary = OchreLight,
    onSecondary = Color(0xFF1B1509),
    secondaryContainer = Color(0xFF2C2416),
    onSecondaryContainer = Color(0xFFE9D8B4),
    tertiary = Color(0xFF6FBF95),
    background = Color(0xFF14110C),
    onBackground = Color(0xFFEDE4D4),
    surface = Color(0xFF1D1912),
    onSurface = Color(0xFFEDE4D4),
    surfaceVariant = Color(0xFF2A241A),
    onSurfaceVariant = Color(0xFFB9AB93),
    outline = Color(0xFF4C4232),
    outlineVariant = Color(0xFF342D22),
    error = Color(0xFFE08379)
)

private val AppTypography = Typography(
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        letterSpacing = 0.1.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 14.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 12.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 10.5.sp,
        letterSpacing = 0.3.sp
    )
)

@Composable
fun MobileVisionLabTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val colors = if (dark) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colors.background.toArgb()
            window.navigationBarColor = colors.background.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    MaterialTheme(colorScheme = colors, typography = AppTypography, content = content)
}
