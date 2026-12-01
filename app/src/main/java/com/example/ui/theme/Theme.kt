package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AgencyDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = DeepSpaceBg,
    primaryContainer = ColorTokens.CyanContainer,
    onPrimaryContainer = NeonCyan,
    secondary = IdolMagenta,
    onSecondary = TextPrimary,
    secondaryContainer = ColorTokens.MagentaContainer,
    onSecondaryContainer = IdolMagenta,
    tertiary = StarGold,
    onTertiary = DeepSpaceBg,
    tertiaryContainer = ColorTokens.GoldContainer,
    onTertiaryContainer = StarGold,
    background = DeepSpaceBg,
    onBackground = TextPrimary,
    surface = StudioSurface,
    onSurface = TextPrimary,
    surfaceVariant = StudioCardElevated,
    onSurfaceVariant = TextSecondary,
    outline = StudioCardBorder,
    error = RoseError,
    onError = DeepSpaceBg
)

private object ColorTokens {
    val CyanContainer = androidx.compose.ui.graphics.Color(0xFF0A3248)
    val MagentaContainer = androidx.compose.ui.graphics.Color(0xFF421235)
    val GoldContainer = androidx.compose.ui.graphics.Color(0xFF3E2F0A)
}

val AgencyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VStarAgencyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AgencyDarkColorScheme,
        typography = AgencyTypography,
        shapes = AgencyShapes,
        content = content
    )
}
