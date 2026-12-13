package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = ForestGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = ChessGreenSoft,
    onPrimaryContainer = ForestGreenDark,
    secondary = ChessGreenAccent,
    onSecondary = Color.White,
    secondaryContainer = WarmCreamContainer,
    onSecondaryContainer = CharcoalInk,
    tertiary = GoldHighlight,
    onTertiary = Color.White,
    tertiaryContainer = GoldContainer,
    onTertiaryContainer = CharcoalInk,
    background = WarmCreamSurface,
    onBackground = CharcoalInk,
    surface = WarmCreamCard,
    onSurface = CharcoalInk,
    surfaceVariant = WarmCreamContainer,
    onSurfaceVariant = MutedSlateText,
    outline = SubtleGrayBorder,
    error = AlertRed,
    onError = Color.White,
    errorContainer = AlertRedSoft,
    onErrorContainer = AlertRed
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkGreenPrimary,
    onPrimary = Color(0xFF102409),
    primaryContainer = ForestGreenDark,
    onPrimaryContainer = Color(0xFFD2ECC3),
    secondary = ChessGreenAccent,
    onSecondary = Color.White,
    secondaryContainer = DarkSurfaceElevated,
    onSecondaryContainer = DarkCreamText,
    tertiary = GoldHighlight,
    onTertiary = CharcoalInk,
    tertiaryContainer = Color(0xFF423210),
    onTertiaryContainer = GoldContainer,
    background = DarkCanvas,
    onBackground = DarkCreamText,
    surface = DarkSurfaceCard,
    onSurface = DarkCreamText,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkMutedText,
    outline = Color(0xFF403F38),
    error = Color(0xFFEF6C6C),
    onError = CharcoalInk,
    errorContainer = Color(0xFF4B1E1E),
    onErrorContainer = Color(0xFFFFDAD6)
)

val ChessAcademyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ChessAcademyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isPersian: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = buildAppTypography(isPersian = isPersian),
        shapes = ChessAcademyShapes,
        content = content
    )
}
