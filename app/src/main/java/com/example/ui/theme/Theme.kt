package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = MidnightGold,
    onPrimary = MidnightOnGold,
    primaryContainer = MidnightSurfaceVariant,
    onPrimaryContainer = MidnightGold,
    secondary = MidnightJade,
    onSecondary = MidnightBg,
    secondaryContainer = MidnightSurfaceVariant,
    onSecondaryContainer = MidnightIvory,
    tertiary = MidnightRose,
    onTertiary = MidnightBg,
    background = MidnightBg,
    onBackground = MidnightIvory,
    surface = MidnightSurface,
    onSurface = MidnightIvory,
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = MidnightMuted,
    outline = MidnightOutline
)

private val LightColorScheme = lightColorScheme(
    primary = MughalEmerald,
    onPrimary = MughalOnEmerald,
    primaryContainer = ParchmentSurfaceVariant,
    onPrimaryContainer = MughalEmerald,
    secondary = AntiqueGold,
    onSecondary = MughalOnEmerald,
    secondaryContainer = ParchmentSurfaceVariant,
    onSecondaryContainer = CharcoalInk,
    tertiary = DamaskCrimson,
    onTertiary = MughalOnEmerald,
    background = ParchmentBg,
    onBackground = CharcoalInk,
    surface = ParchmentSurface,
    onSurface = CharcoalInk,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = SlateMuted,
    outline = ParchmentOutline
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun UrduShayariTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
