package com.sellmate.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Composable
fun FuturisticBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    listOf(
                        colors.background,
                        colors.surface.copy(alpha = 0.94f),
                        colors.background
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 42f
            var y = 0f
            while (y <= size.height) {
                var x = 0f
                while (x <= size.width) {
                    drawCircle(
                        color = colors.onBackground.copy(alpha = 0.055f),
                        radius = 1.2f,
                        center = Offset(x, y)
                    )
                    x += step
                }
                y += step
            }

            val topRadius = size.minDimension * 0.42f
            drawCircle(
                color = colors.primary.copy(alpha = 0.14f),
                radius = topRadius,
                center = Offset(size.width * 0.86f, size.height * 0.08f)
            )

            val middleRadius = size.minDimension * 0.35f
            drawCircle(
                color = colors.secondary.copy(alpha = 0.10f),
                radius = middleRadius,
                center = Offset(size.width * 0.16f, size.height * 0.42f)
            )

            drawCircle(
                color = Color(0xFFFF8A3D).copy(alpha = 0.08f),
                radius = size.minDimension * 0.24f,
                center = Offset(size.width * 0.78f, size.height * 0.92f)
            )
        }
        content()
    }
}
