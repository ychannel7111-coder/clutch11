package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val ClutchDarkColorScheme = darkColorScheme(
    primary = BrandOrange,
    onPrimary = Color.White,
    primaryContainer = BrandOrangeDim,
    onPrimaryContainer = BrandOrangeLight,
    secondary = Amber400,
    onSecondary = Color.Black,
    secondaryContainer = Color(0x26FBBF24),
    onSecondaryContainer = Amber300,
    tertiary = Emerald400,
    onTertiary = Color.Black,
    background = Surface950,
    onBackground = Zinc100,
    surface = Surface900,
    onSurface = Zinc100,
    surfaceVariant = Surface850,
    onSurfaceVariant = Zinc400,
    surfaceContainerLowest = Surface950,
    surfaceContainerLow = Surface900,
    surfaceContainer = Surface850,
    surfaceContainerHigh = Surface800,
    surfaceContainerHighest = Surface700,
    outline = Zinc700,
    outlineVariant = Zinc800,
    error = Red500,
    onError = Color.White,
    errorContainer = Red950,
    onErrorContainer = Red400
)

private val ClutchShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun Clutch11Theme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = ClutchDarkColorScheme,
        typography = ClutchTypography,
        shapes = ClutchShapes,
        content = content
    )
}
