package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = DarkEmeraldPrimary,
    secondary = DarkEmeraldSecondary,
    tertiary = DarkEmeraldTertiary,
    background = DarkEmeraldBackground,
    surface = DarkEmeraldSurface,
    onPrimary = DarkEmeraldBackground,
    onSecondary = DarkEmeraldBackground,
    onTertiary = DarkEmeraldBackground,
    onBackground = TextWhite,
    onSurface = TextWhite,
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    secondary = EmeraldSecondary,
    tertiary = EmeraldTertiary,
    background = EmeraldBackground,
    surface = EmeraldSurface,
    onPrimary = EmeraldSurface,
    onSecondary = EmeraldSurface,
    onTertiary = EmeraldSurface,
    onBackground = EmeraldTextDark,
    onSurface = EmeraldTextDark,
    primaryContainer = androidx.compose.ui.graphics.Color(0xFFDCE8FF),
    onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFF0A47C2),
    secondaryContainer = androidx.compose.ui.graphics.Color(0xFFE3EDFF),
    onSecondaryContainer = androidx.compose.ui.graphics.Color(0xFF0A47C2),
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFFEEF4FF),
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF5B6B8C),
    outline = androidx.compose.ui.graphics.Color(0xFFB9CCEB),
    outlineVariant = androidx.compose.ui.graphics.Color(0xFFD6E2F7),
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Always the light blue glass theme
    dynamicColor: Boolean = false, // Set to false to ensure our premium emerald theme shines
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
