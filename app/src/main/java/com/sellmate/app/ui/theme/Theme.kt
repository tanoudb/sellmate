package com.sellmate.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = SmPrimary,
    onPrimary = SmOnPrimary,
    background = SmBackground,
    onBackground = SmOnBackground,
    surface = SmSurface,
    secondary = SmSecondary
)

private val DarkColors = darkColorScheme(
    primary = SmPrimaryDark,
    onPrimary = SmOnPrimaryDark,
    background = SmBackgroundDark,
    onBackground = SmOnBackgroundDark,
    surface = SmSurfaceDark,
    secondary = SmSecondaryDark
)

private val SellmateShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun SellmateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        shapes = SellmateShapes,
        content = content
    )
}
