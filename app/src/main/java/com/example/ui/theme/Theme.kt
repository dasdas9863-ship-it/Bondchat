package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BondDarkColorScheme = darkColorScheme(
    primary = Color.White,
    onPrimary = Color(0xFF09090B),
    primaryContainer = MidnightCardElevated,
    onPrimaryContainer = Color.White,
    secondary = EmeraldOnline,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF0A241A),
    onSecondaryContainer = Color(0xFF6EE7B7),
    tertiary = RoseAccent,
    onTertiary = Color.White,
    background = MidnightBg,
    onBackground = MidnightTextPrimary,
    surface = MidnightSurface,
    onSurface = MidnightTextPrimary,
    surfaceVariant = MidnightCard,
    onSurfaceVariant = MidnightTextSecondary,
    surfaceContainerLowest = MidnightBg,
    surfaceContainerLow = MidnightBgMid,
    surfaceContainer = MidnightCard,
    surfaceContainerHigh = MidnightCardElevated,
    outline = MidnightOutline,
    outlineVariant = Color(0xFF1F1F24),
    error = CoralDanger,
    onError = Color.White
)

private val BondLightColorScheme = lightColorScheme(
    primary = InkNavy,
    onPrimary = Color.White,
    primaryContainer = LavenderCardElevated,
    onPrimaryContainer = InkNavy,
    secondary = EmeraldOnline,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFECFDF5),
    onSecondaryContainer = Color(0xFF065F46),
    tertiary = RoseAccent,
    onTertiary = Color.White,
    background = Color.White,
    onBackground = LavenderTextPrimary,
    surface = Color.White,
    onSurface = LavenderTextPrimary,
    surfaceVariant = LavenderBg,
    onSurfaceVariant = LavenderTextSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = LavenderBg,
    surfaceContainer = Color.White,
    surfaceContainerHigh = LavenderCardElevated,
    outline = LavenderOutline,
    outlineVariant = Color(0xFFF0F0F2),
    error = CoralDanger,
    onError = Color.White
)

val BondChatShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

fun accentColorForKey(key: String): Color = when (key.uppercase()) {
    "ROSE" -> RoseAccent
    "CYAN" -> CyanVerified
    "INDIGO" -> InkNavy
    "EMERALD" -> EmeraldOnline
    "AMBER" -> AmberGold
    else -> InkNavy
}

@Composable
fun BondChatTheme(
    darkTheme: Boolean = false,
    accentColorKey: String = "MONO",
    content: @Composable () -> Unit
) {
    // Keep strictly cohesive Monochrome Black & White look across every screen
    val scheme = if (darkTheme) BondDarkColorScheme else BondLightColorScheme
    MaterialTheme(
        colorScheme = scheme,
        typography = BondChatTypography,
        shapes = BondChatShapes,
        content = content
    )
}
