package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PavilionDarkColorScheme = darkColorScheme(
    primary = OutfieldEmerald,
    onPrimary = StadiumNightBg,
    primaryContainer = OutfieldEmeraldDark,
    onPrimaryContainer = OutfieldEmeraldBright,
    secondary = WillowGold,
    onSecondary = StadiumNightBg,
    secondaryContainer = WillowGoldContainer,
    onSecondaryContainer = WillowGold,
    tertiary = HawkeyeCyan,
    onTertiary = StadiumNightBg,
    tertiaryContainer = HawkeyeCyanContainer,
    onTertiaryContainer = HawkeyeCyan,
    background = StadiumNightBg,
    onBackground = TextPrimary,
    surface = BroadcastSlate,
    onSurface = TextPrimary,
    surfaceVariant = BroadcastSlateElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLow = BroadcastSlate,
    surfaceContainer = BroadcastSlateElevated,
    surfaceContainerHigh = BroadcastSlateHighest,
    outline = BorderSubtle,
    error = WicketRed,
    onError = TextPrimary,
    errorContainer = WicketRedContainer,
    onErrorContainer = WicketRed,
)

private val PavilionShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PavilionTheme(
    isHindi: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = PavilionDarkColorScheme,
        typography = pavilionTypography(isHindi = isHindi),
        shapes = PavilionShapes,
        content = content,
    )
}
