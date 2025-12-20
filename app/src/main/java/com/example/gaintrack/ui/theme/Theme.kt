package com.example.gaintrack.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = GreenPrimary,         // Brightest green for highlights
    secondary = GreenSurface,       // Mid-tone green for accents
    tertiary = GreenDark,           // Deep green for extra contrast
    onPrimary = PureWhite,
    onSecondary = PureWhite,
    onTertiary = PureWhite,
    error = DarkRed,                // Dark red (hex for DarkRed)
    onError = PureWhite
    )

private val LightColorScheme = lightColorScheme(
    primary = GreenPrimary,         // Brightest green for highlights
    secondary = GreenSurface,       // Mid-tone green for accents
    tertiary = GreenDark,           // Deep green for extra contrast
    onPrimary = PureBlack,
    onSecondary = PureBlack,
    onTertiary = PureBlack,
    onError = PureBlack,
    surface = SoftGreen,
    background = SoftHintGreen

)

@Composable
fun GaintrackTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}