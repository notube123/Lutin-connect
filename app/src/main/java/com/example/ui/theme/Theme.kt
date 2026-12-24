package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LutinDarkColorScheme = darkColorScheme(
    primary = LanternGold,
    onPrimary = InkDark,
    primaryContainer = LanternGoldDark,
    onPrimaryContainer = FrostCream,
    secondary = HollyEmerald,
    onSecondary = FrostWhite,
    secondaryContainer = HollyEmeraldSoft,
    onSecondaryContainer = FrostWhite,
    tertiary = CranberryLight,
    onTertiary = FrostWhite,
    tertiaryContainer = CranberryDeep,
    onTertiaryContainer = FrostCream,
    background = MidnightPine,
    onBackground = FrostWhite,
    surface = PineSurface,
    onSurface = FrostWhite,
    surfaceVariant = PineSurfaceElevated,
    onSurfaceVariant = SnowMist,
    surfaceContainerLowest = MidnightPine,
    surfaceContainerLow = PineSurface,
    surfaceContainer = PineSurfaceElevated,
    surfaceContainerHigh = PineSurfaceHigh,
    surfaceContainerHighest = PineBorderSoft,
    outline = PineBorder,
    outlineVariant = PineBorderSoft,
    error = CranberryLight,
    onError = FrostWhite,
    errorContainer = CranberryDeep,
    onErrorContainer = FrostCream
)

val LutinShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun LutinConnectTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LutinDarkColorScheme,
        typography = AppTypography,
        shapes = LutinShapes,
        content = content
    )
}
