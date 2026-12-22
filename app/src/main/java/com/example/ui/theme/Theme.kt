package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ArenaDarkColorScheme = darkColorScheme(
    primary = FireOrange,
    onPrimary = TextPrimary,
    primaryContainer = FireOrangeContainer,
    onPrimaryContainer = FireOrangeBright,
    secondary = GoldPrize,
    onSecondary = TextOnAccent,
    secondaryContainer = GoldPrizeContainer,
    onSecondaryContainer = GoldPrizeBright,
    tertiary = VerifiedEmerald,
    onTertiary = TextOnAccent,
    tertiaryContainer = VerifiedEmeraldContainer,
    onTertiaryContainer = VerifiedEmerald,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ArenaSurface,
    onSurface = TextPrimary,
    surfaceVariant = ArenaSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ArenaSurfaceLowest,
    surfaceContainerLow = ArenaSurface,
    surfaceContainer = ArenaSurfaceHigh,
    surfaceContainerHigh = ArenaSurfaceHighest,
    surfaceContainerHighest = ArenaSurfaceHighest,
    outline = ArenaBorder,
    outlineVariant = ArenaBorderSubtle,
    error = AlertCrimson,
    onError = TextPrimary,
    errorContainer = AlertCrimsonContainer,
    onErrorContainer = AlertCrimson
)

val GuiaFFShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun GuiaFFTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ArenaDarkColorScheme,
        typography = GuiaFFTypography,
        shapes = GuiaFFShapes,
        content = content
    )
}
