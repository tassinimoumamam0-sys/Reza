package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = SavannahGold,
    onPrimary = DarkEmerald,
    secondary = ForestGreen,
    onSecondary = Color.White,
    tertiary = AmberAccent,
    background = CharcoalBg,
    onBackground = Color(0xFFE3E3E3),
    surface = SlateCardDark,
    onSurface = Color(0xFFECECEC),
    surfaceVariant = Color(0xFF2C3531),
    onSurfaceVariant = Color(0xFFDFDFDF)
)

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    secondary = SavannahGold,
    onSecondary = DarkEmerald,
    tertiary = AmberAccent,
    background = SoftGreyBg,
    onBackground = Color(0xFF1C1B1F),
    surface = WhiteSurface,
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFE8ECE9),
    onSurfaceVariant = Color(0xFF434944)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Disable dynamic colors to enforce the beautiful African brand theme
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
