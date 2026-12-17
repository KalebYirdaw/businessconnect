package com.example.businessconnect.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkScheme = darkColorScheme(
    primary = SkyBluePrimary,
    onPrimary = Color(0xFF00325B),
    primaryContainer = SkyBlueDeep,
    onPrimaryContainer = SkyBlueTint,

    secondary = MintGreen,
    onSecondary = Color(0xFF002114),
    secondaryContainer = Color(0xFF064E3B),
    onSecondaryContainer = Color(0xFFD1FAE5),

    tertiary = WarmAmber,
    onTertiary = Color(0xFF271900),
    tertiaryContainer = Color(0xFF78350F),
    onTertiaryContainer = Color(0xFFFEF3C7),

    background = MidnightBg,
    onBackground = TextPrimaryDark,
    surface = MidnightSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = MidnightCard,
    onSurfaceVariant = TextSecondaryDark,

    surfaceContainerLowest = MidnightLowest,
    surfaceContainerLow = MidnightBg,
    surfaceContainer = MidnightCard,
    surfaceContainerHigh = MidnightElevated,
    surfaceContainerHighest = Color(0xFF3B4863),

    outline = MidnightBorder,
    outlineVariant = Color(0xFF1E293B),
    error = ErrorDark,
    onError = Color(0xFF3F0000)
)

private val LightScheme = lightColorScheme(
    primary = SkyBlueDeep,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = SkyBlueTint,
    onPrimaryContainer = Color(0xFF00325B),

    secondary = Color(0xFF059669),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF022C22),

    tertiary = Color(0xFFD97706),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF451A03),

    background = LightBg,
    onBackground = TextPrimaryLight,
    surface = LightCard,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightElevated,
    onSurfaceVariant = TextSecondaryLight,

    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = LightBg,
    surfaceContainer = LightCard,
    surfaceContainerHigh = LightElevated,
    surfaceContainerHighest = Color(0xFFE2E8F0),

    outline = LightBorder,
    outlineVariant = Color(0xFFE2E8F0),
    error = ErrorLight,
    onError = Color(0xFFFFFFFF)
)

@Composable
fun BusinessConnectTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    AppColors.setDark(darkTheme)

    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = Typography,
        content = content
    )
}
