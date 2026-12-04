package com.kuputok.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = KupuTokPurple,
    secondary = KupuTokBlue,
    tertiary = KupuTokGreen,
    background = BackgroundLight,
    surface = SurfaceLight,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = TextPrimaryLight,
    onSurface = TextPrimaryLight,
    error = KupuTokRed
)

private val DarkColorScheme = darkColorScheme(
    primary = KupuTokPurple,
    secondary = KupuTokBlue,
    tertiary = KupuTokGreen,
    background = BackgroundDark,
    surface = SurfaceDark,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = TextPrimaryDark,
    onSurface = TextPrimaryDark,
    error = KupuTokRed
)

private val AmoledColorScheme = darkColorScheme(
    primary = KupuTokPurple,
    secondary = KupuTokBlue,
    tertiary = KupuTokGreen,
    background = AmoledBlack,
    surface = Color(0xFF1A1A1A),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = TextPrimaryDark,
    onSurface = TextPrimaryDark,
    error = KupuTokRed
)

private fun lightWithAccent(accent: Color) = LightColorScheme.copy(
    primary = accent,
    primaryContainer = accent.copy(alpha = 0.15f),
    onPrimaryContainer = accent
)

private fun darkWithAccent(accent: Color) = DarkColorScheme.copy(
    primary = accent,
    primaryContainer = accent.copy(alpha = 0.25f),
    onPrimaryContainer = accent
)

private fun amoledWithAccent(accent: Color) = AmoledColorScheme.copy(
    primary = accent,
    primaryContainer = accent.copy(alpha = 0.25f),
    onPrimaryContainer = accent
)

/**
 * Главная тема KupuTok.
 *
 * @param accentColor применять ли пользовательский акцентный цвет (null = палитра по умолчанию/Material You)
 */
@Composable
fun KupuTokTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    amoledTheme: Boolean = false,
    accentColor: Color? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        accentColor != null -> {
            if (darkTheme) {
                if (amoledTheme) amoledWithAccent(accentColor) else darkWithAccent(accentColor)
            } else {
                lightWithAccent(accentColor)
            }
        }

        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && darkTheme -> {
            try {
                dynamicDarkColorScheme(context)
            } catch (_: Exception) {
                if (amoledTheme) AmoledColorScheme else DarkColorScheme
            }
        }

        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !darkTheme -> {
            try {
                dynamicLightColorScheme(context)
            } catch (_: Exception) {
                LightColorScheme
            }
        }

        darkTheme -> {
            if (amoledTheme) AmoledColorScheme else DarkColorScheme
        }

        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = KupuTokTypography,
        content = content
    )
}
