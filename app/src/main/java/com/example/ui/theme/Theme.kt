package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PartyStayColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = DeepNavyBg,
    primaryContainer = RoyalVelvet,
    onPrimaryContainer = GoldBright,
    secondary = RoyalPurple,
    onSecondary = TextPrimary,
    secondaryContainer = GlassSurface,
    onSecondaryContainer = TextPrimary,
    tertiary = MagentaGlow,
    onTertiary = TextPrimary,
    background = DeepNavyBg,
    onBackground = TextPrimary,
    surface = MidnightPlum,
    onSurface = TextPrimary,
    surfaceVariant = GlassSurface,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    error = CoralAlert,
    onError = TextPrimary
)

private val PartyStayShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun PartyStayTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PartyStayColorScheme,
        typography = PartyStayTypography,
        shapes = PartyStayShapes,
        content = content
    )
}
