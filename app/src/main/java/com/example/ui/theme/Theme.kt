package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = AutoRed,
    onPrimary = Color.White,
    secondary = AutoTextGrey,
    onSecondary = Color.White,
    tertiary = AutoRedDark,
    background = AutoBlack,
    onBackground = AutoWhite,
    surface = AutoDarkGrey,
    onSurface = AutoWhite,
    surfaceVariant = AutoCardGrey,
    onSurfaceVariant = AutoTextGrey,
    outline = AutoBorderGrey
)

private val LightColorScheme = lightColorScheme(
    primary = AutoRed,
    onPrimary = Color.White,
    secondary = AutoDarkGrey,
    onSecondary = Color.White,
    tertiary = AutoRedDark,
    background = AutoLightGrey,
    onBackground = AutoTextDark,
    surface = AutoSurfaceLight,
    onSurface = AutoTextDark,
    surfaceVariant = Color(0xFFE8E8E8),
    onSurfaceVariant = Color(0xFF555555),
    outline = Color(0xFFCCCCCC)
)

@Composable
fun AmitCarSalesTheme(
    darkTheme: Boolean = true, // Default to sleek automotive dark theme by default, or support system
    dynamicColor: Boolean = false, // Keep automotive theme consistent
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
