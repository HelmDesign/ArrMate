package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.ui.viewmodel.ThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = ArrCyan,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF003640),
    onPrimaryContainer = Color(0xFF70F5FF),
    secondary = ArrOrange,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF4D2600),
    onSecondaryContainer = Color(0xFFFFCC80),
    tertiary = StatusInfo,
    onTertiary = Color.Black,
    background = ArrDarkBg,
    onBackground = ArrDarkTextPrimary,
    surface = ArrDarkSurface,
    onSurface = ArrDarkTextPrimary,
    surfaceVariant = ArrDarkSurfaceVariant,
    onSurfaceVariant = ArrDarkTextSecondary,
    outline = ArrDarkBorder
)

private val LightColorScheme = lightColorScheme(
    primary = ArrCyanDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFBCEEFF),
    onPrimaryContainer = Color(0xFF001F26),
    secondary = ArrOrangeDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDCC0),
    onSecondaryContainer = Color(0xFF2E1500),
    tertiary = StatusInfo,
    onTertiary = Color.White,
    background = ArrLightBg,
    onBackground = ArrLightTextPrimary,
    surface = ArrLightSurface,
    onSurface = ArrLightTextPrimary,
    surfaceVariant = ArrLightSurfaceVariant,
    onSurfaceVariant = ArrLightTextSecondary,
    outline = ArrLightBorder
)

@Composable
fun ArrMateTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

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
