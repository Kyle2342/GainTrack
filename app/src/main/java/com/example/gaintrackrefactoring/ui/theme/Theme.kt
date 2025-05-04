package com.example.gaintrackrefactoring.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = GreenPrimary,         // Brightest green for highlights
    secondary = GreenSurface,       // Mid-tone green for accents
    tertiary = GreenDark,           // Deep green for extra contrast
    onPrimary = PureWhite,
    onSecondary = PureWhite,
    onTertiary = PureWhite,
    error = DarkRed,             // Dark red (hex for DarkRed)
    onError = PureWhite
    )

private val LightColorScheme = lightColorScheme(
    //primary = GreenPrimary,         // Brightest green for highlights
    primary = GreenSurface,
    //secondary = GreenSurface,       // Mid-tone green for accents
    secondary = GreenPrimary,
    tertiary = GreenDark,           // Deep green for extra contrast
    onPrimary = PureBlack,
    onSecondary = PureBlack,
    onTertiary = PureBlack,
    onError = PureBlack,
    surface = SoftGreen,
    background = SoftHintGreen

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun GaintrackrefactoringTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}