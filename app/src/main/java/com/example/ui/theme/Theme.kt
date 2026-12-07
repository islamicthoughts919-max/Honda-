package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val UnicornDarkColorScheme = darkColorScheme(
    primary = UnicornImperialRed,
    onPrimary = Color.White,
    primaryContainer = UnicornImperialRedDark,
    onPrimaryContainer = Color(0xFFFFE5E5),
    secondary = CharminarGold,
    onSecondary = Color(0xFF2B1900),
    secondaryContainer = Color(0xFF543800),
    onSecondaryContainer = CharminarGoldContainer,
    tertiary = HussainSagarTeal,
    onTertiary = Color(0xFF00242C),
    tertiaryContainer = HussainSagarTealDark,
    onTertiaryContainer = HussainSagarContainer,
    background = DeccanNightSurface,
    onBackground = Color(0xFFF4F6FF),
    surface = DeccanRoyalIndigo,
    onSurface = Color(0xFFF4F6FF),
    surfaceVariant = DeccanCardSurface,
    onSurfaceVariant = Color(0xFFC5CCE8),
    outline = DeccanCardBorder
)

private val UnicornLightColorScheme = lightColorScheme(
    primary = UnicornImperialRed,
    onPrimary = Color.White,
    primaryContainer = UnicornRedContainer,
    onPrimaryContainer = UnicornOnRedContainer,
    secondary = CharminarGoldDeep,
    onSecondary = Color.White,
    secondaryContainer = CharminarGoldContainer,
    onSecondaryContainer = CharminarOnGoldContainer,
    tertiary = HussainSagarTeal,
    onTertiary = Color.White,
    tertiaryContainer = HussainSagarContainer,
    onTertiaryContainer = HussainSagarOnContainer,
    background = WarmSandBackground,
    onBackground = WarmInk,
    surface = WarmSandSurface,
    onSurface = WarmInk,
    surfaceVariant = WarmSandSurfaceVariant,
    onSurfaceVariant = WarmInkMuted,
    outline = Color(0xFFE0D1B8)
)

val UnicornShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun UnicornRideTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    // Console-style vibrant deep indigo showcase theme looks rich and makes Hyderabad colors pop
    val colorScheme = if (darkTheme) UnicornDarkColorScheme else UnicornLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = UnicornTypography,
        shapes = UnicornShapes,
        content = content
    )
}
