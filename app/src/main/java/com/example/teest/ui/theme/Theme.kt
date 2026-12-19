package com.example.teest.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = BrandBlueContainer,
    onPrimaryContainer = Color(0xFF003C8F),
    secondary = BrandTeal,
    onSecondary = Color.White,
    secondaryContainer = BrandTealContainer,
    onSecondaryContainer = Color(0xFF00382F),
    tertiary = BrandOrange,
    background = NeutralBackground,
    onBackground = NeutralText,
    surface = NeutralSurface,
    onSurface = NeutralText,
    surfaceVariant = Color(0xFFEDF1F7),
    onSurfaceVariant = NeutralSecondary,
    outline = Color(0xFFCBD5E1)
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF003A8C),
    primaryContainer = Color(0xFF1D4F9E),
    onPrimaryContainer = Color(0xFFD6E4FF),
    secondary = BrandTeal,
    onSecondary = Color(0xFF00382F),
    secondaryContainer = Color(0xFF005144),
    onSecondaryContainer = Color(0xFFC8F5EC),
    tertiary = BrandOrange,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = Color(0xFF2A3A52),
    onSurfaceVariant = DarkSecondary,
    outline = Color(0xFF475569)
)

@Composable
fun TeestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // 关闭动态取色，使用统一的品牌配色，保证视觉风格一致
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) {
                androidx.compose.material3.dynamicDarkColorScheme(
                    androidx.compose.ui.platform.LocalContext.current
                )
            } else {
                androidx.compose.material3.dynamicLightColorScheme(
                    androidx.compose.ui.platform.LocalContext.current
                )
            }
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
