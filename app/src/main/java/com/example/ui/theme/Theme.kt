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

private val SamajLightColorScheme = lightColorScheme(
    primary = DeepMaroon,
    onPrimary = Color.White,
    primaryContainer = DeepMaroonContainer,
    onPrimaryContainer = OnDeepMaroonContainer,
    secondary = SacredSaffronGold,
    onSecondary = InkCharcoal,
    secondaryContainer = SacredGoldContainer,
    onSecondaryContainer = OnSacredGoldContainer,
    tertiary = SacredSaffronDeep,
    onTertiary = Color.White,
    tertiaryContainer = WarmParchment,
    onTertiaryContainer = InkCharcoal,
    background = WarmIvory,
    onBackground = InkCharcoal,
    surface = WarmIvoryCard,
    onSurface = InkCharcoal,
    surfaceVariant = WarmSandSurface,
    onSurfaceVariant = InkMuted,
    outline = WarmBorder,
    outlineVariant = WarmParchment,
    error = RejectedRed,
    onError = Color.White,
    errorContainer = RejectedRedBg,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val SamajDarkColorScheme = darkColorScheme(
    primary = DarkMaroonPrimary,
    onPrimary = Color(0xFF450A0A),
    primaryContainer = DeepMaroon,
    onPrimaryContainer = DeepMaroonContainer,
    secondary = DarkSaffronAccent,
    onSecondary = Color(0xFF3E1C00),
    secondaryContainer = Color(0xFF5A3706),
    onSecondaryContainer = SacredGoldContainer,
    tertiary = SacredSaffronGold,
    onTertiary = InkCharcoal,
    background = DarkHeritageBg,
    onBackground = DarkIvoryText,
    surface = DarkHeritageSurface,
    onSurface = DarkIvoryText,
    surfaceVariant = DarkHeritageSurfaceVariant,
    onSurfaceVariant = DarkMutedText,
    outline = Color(0xFF5B433B),
    outlineVariant = Color(0xFF3E2B25),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF450A0A)
)

val SamajShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun ByasakshetraSamajTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SamajDarkColorScheme else SamajLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SamajTypography,
        shapes = SamajShapes,
        content = content
    )
}
