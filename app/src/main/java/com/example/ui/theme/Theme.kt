package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CineSutraColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianBlack,
    primaryContainer = DeepGoldContainer,
    onPrimaryContainer = SoftGold,
    secondary = MutedIvory,
    onSecondary = ObsidianBlack,
    secondaryContainer = ElevatedSlate,
    onSecondaryContainer = WarmIvory,
    tertiary = SlateInfo,
    onTertiary = ObsidianBlack,
    tertiaryContainer = SlateContainer,
    onTertiaryContainer = WarmIvory,
    background = ObsidianBlack,
    onBackground = WarmIvory,
    surface = MidnightCharcoal,
    onSurface = WarmIvory,
    surfaceVariant = VelvetSurface,
    onSurfaceVariant = StoneGray,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = MidnightCharcoal,
    surfaceContainer = VelvetSurface,
    surfaceContainerHigh = ElevatedSlate,
    surfaceContainerHighest = HighestSurface,
    outline = HairlineBorder,
    outlineVariant = SubtleGoldBorder,
    error = CrimsonRestricted,
    onError = WarmIvory,
    errorContainer = CrimsonContainer,
    onErrorContainer = WarmIvory,
)

val CineSutraShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CineSutraTheme(
    content: @Composable () -> Unit,
) {
    // CineSutra deliberately locks into its signature luxury midnight-and-champagne cinema identity
    MaterialTheme(
        colorScheme = CineSutraColorScheme,
        typography = CineSutraTypography,
        shapes = CineSutraShapes,
        content = content,
    )
}
