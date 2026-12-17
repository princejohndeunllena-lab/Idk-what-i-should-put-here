package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val StormColorScheme = darkColorScheme(
    primary = VortexTeal,
    onPrimary = StormNight,
    primaryContainer = VortexTealDeep,
    onPrimaryContainer = MistWhite,
    secondary = WarningAmber,
    onSecondary = StormNight,
    secondaryContainer = StormSurfaceHigh,
    onSecondaryContainer = WarningGold,
    tertiary = DopplerCyan,
    onTertiary = StormNight,
    error = SevereCrimson,
    onError = MistWhite,
    background = StormNight,
    onBackground = MistWhite,
    surface = StormSlate,
    onSurface = MistWhite,
    surfaceVariant = StormSurfaceHigh,
    onSurfaceVariant = MistMuted,
    outline = StormGlassBorder
)

val TwisterShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun TwisterLabTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StormColorScheme,
        typography = TwisterTypography,
        shapes = TwisterShapes,
        content = content
    )
}
