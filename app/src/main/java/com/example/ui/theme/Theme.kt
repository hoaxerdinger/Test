package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CrystalDarkColorScheme = darkColorScheme(
    primary = CrystalCyan,
    onPrimary = CrystalVoid,
    primaryContainer = CrystalCyanDim,
    onPrimaryContainer = TextIvory,
    secondary = RoyalGold,
    onSecondary = CrystalVoid,
    secondaryContainer = WindowBlueTop,
    onSecondaryContainer = TextIvory,
    tertiary = ArcaneViolet,
    onTertiary = CrystalVoid,
    tertiaryContainer = ArcaneVioletDim,
    onTertiaryContainer = TextIvory,
    background = CrystalVoid,
    onBackground = TextIvory,
    surface = CrystalAbyss,
    onSurface = TextIvory,
    surfaceVariant = WindowBlueBottom,
    onSurfaceVariant = TextMutedBlue,
    outline = OutlineSteel,
    error = CrimsonDamage,
    onError = CrystalVoid
)

private val RetroShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(10.dp)
)

@Composable
fun CrystalSagaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CrystalDarkColorScheme,
        typography = CrystalTypography,
        shapes = RetroShapes,
        content = content
    )
}
