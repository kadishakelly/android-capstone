package com.example.capstone.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFBFD8BD),
    secondary = Color(0xFFC2B280),
    tertiary = Color(0xFFB36A5E),
    background = Color(0xFF1E1E1E),
    surface = Color(0xFF2D3A2F),
    onPrimary = Color(0xFF2D3A2F),
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF2D3A2F),
    secondary = Color(0xFFFFE999),
    tertiary = Color(0xFFFAD9C3),
    background = Color(0xFFF5F1E8),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = Color(0xFF2D3A2F),
    onSurface = Color(0xFF2D3A2F)
)

@Composable
fun CapstoneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(), // gets overridden in MainActivity
    dynamicColor: Boolean = true,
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
