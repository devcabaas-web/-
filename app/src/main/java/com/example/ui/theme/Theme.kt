package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MrcabaasDarkColorScheme = darkColorScheme(
    primary = Emerald400,
    onPrimary = ObsidianBlack,
    primaryContainer = Emerald950,
    onPrimaryContainer = MintTint,
    secondary = PureWhite,
    onSecondary = ObsidianBlack,
    secondaryContainer = CarbonElevated,
    onSecondaryContainer = PureWhite,
    tertiary = Emerald300,
    onTertiary = ObsidianBlack,
    tertiaryContainer = Emerald900,
    onTertiaryContainer = MintMist,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = CarbonSurface,
    onSurface = PureWhite,
    surfaceVariant = CarbonElevated,
    onSurfaceVariant = TextLightSecondary,
    surfaceContainerLow = CarbonSurface,
    surfaceContainer = CarbonElevated,
    surfaceContainerHigh = ColorTokens.CarbonCardHigh,
    outline = CarbonBorder,
    outlineVariant = ColorTokens.CarbonOutlineSubtle,
    error = CrimsonErrorDark,
    onError = ObsidianBlack,
    errorContainer = CrimsonContainerDark,
    onErrorContainer = ColorTokens.CrimsonTextDark
)

private val MrcabaasLightColorScheme = lightColorScheme(
    primary = Emerald500,
    onPrimary = PureWhite,
    primaryContainer = MintTint,
    onPrimaryContainer = Emerald900,
    secondary = ObsidianBlack,
    onSecondary = PureWhite,
    secondaryContainer = AlabasterSurface,
    onSecondaryContainer = InkBlack,
    tertiary = Emerald700,
    onTertiary = PureWhite,
    tertiaryContainer = MintMist,
    onTertiaryContainer = Emerald900,
    background = AlabasterBg,
    onBackground = InkBlack,
    surface = PureWhite,
    onSurface = InkBlack,
    surfaceVariant = AlabasterSurface,
    onSurfaceVariant = InkMuted,
    surfaceContainerLow = PureWhite,
    surfaceContainer = AlabasterSurface,
    surfaceContainerHigh = ColorTokens.AlabasterCardHigh,
    outline = AlabasterBorder,
    outlineVariant = ColorTokens.AlabasterOutlineSubtle,
    error = CrimsonError,
    onError = PureWhite,
    errorContainer = CrimsonContainerLight,
    onErrorContainer = ColorTokens.CrimsonTextLight
)

private object ColorTokens {
    val CarbonCardHigh = androidx.compose.ui.graphics.Color(0xFF1E2824)
    val CarbonOutlineSubtle = androidx.compose.ui.graphics.Color(0xFF1E2622)
    val AlabasterCardHigh = androidx.compose.ui.graphics.Color(0xFFE3ECE7)
    val AlabasterOutlineSubtle = androidx.compose.ui.graphics.Color(0xFFE0EAE4)
    val CrimsonTextDark = androidx.compose.ui.graphics.Color(0xFFFECACA)
    val CrimsonTextLight = androidx.compose.ui.graphics.Color(0xFF7F1D1D)
}

val MrcabaasShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MrcabaasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MrcabaasDarkColorScheme else MrcabaasLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MrcabaasTypography,
        shapes = MrcabaasShapes,
        content = content
    )
}
