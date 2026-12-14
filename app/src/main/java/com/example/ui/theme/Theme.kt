package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val TaxiDarkColorScheme = darkColorScheme(
    primary = TaxiYellow,
    onPrimary = CarbonBlack,
    primaryContainer = TaxiAmberMuted,
    onPrimaryContainer = TaxiYellowBright,
    secondary = CrispWhite,
    onSecondary = CarbonBlack,
    secondaryContainer = CarbonSurfaceElevated,
    onSecondaryContainer = CrispWhite,
    tertiary = MeterActiveGreen,
    onTertiary = CarbonBlack,
    background = CarbonBlack,
    onBackground = CrispWhite,
    surface = CarbonSurface,
    onSurface = CrispWhite,
    surfaceVariant = CarbonSurfaceElevated,
    onSurfaceVariant = DarkTextMuted,
    outline = CarbonBorder,
    outlineVariant = Color(0xFF252830),
    error = MeterStopRed,
    onError = CrispWhite
)

private val TaxiLightColorScheme = lightColorScheme(
    primary = TaxiYellow,
    onPrimary = CarbonBlack,
    primaryContainer = Color(0xFFFFF3C4),
    onPrimaryContainer = CarbonBlack,
    secondary = CarbonBlack,
    onSecondary = CrispWhite,
    secondaryContainer = LightSurfaceVariant,
    onSecondaryContainer = CarbonBlack,
    tertiary = MeterActiveGreen,
    onTertiary = CrispWhite,
    background = SoftWhite,
    onBackground = CarbonBlack,
    surface = LightCardSurface,
    onSurface = CarbonBlack,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = SlateMuted,
    outline = LightBorder,
    outlineVariant = Color(0xFFE5E7EB),
    error = MeterStopRed,
    onError = CrispWhite
)

val TaxiShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ADrovingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) TaxiDarkColorScheme else TaxiLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = TaxiShapes,
        content = content
    )
}
