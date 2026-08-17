package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ScannerLaserOverlay(
    modifier: Modifier = Modifier,
    laserColor: Color = Color(0xFF6366F1)
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanner_laser")
    val laserProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_y"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val currentY = height * laserProgress

        // Draw laser glow line
        val gradient = Brush.verticalGradient(
            colors = listOf(
                laserColor.copy(alpha = 0.0f),
                laserColor.copy(alpha = 0.4f),
                Color.White.copy(alpha = 0.9f),
                laserColor.copy(alpha = 0.4f),
                laserColor.copy(alpha = 0.0f)
            ),
            startY = currentY - 24.dp.toPx(),
            endY = currentY + 24.dp.toPx()
        )

        drawRect(
            brush = gradient,
            topLeft = Offset(0f, currentY - 24.dp.toPx()),
            size = androidx.compose.ui.geometry.Size(width, 48.dp.toPx())
        )

        // Bright laser beam in center
        drawLine(
            color = Color.White,
            start = Offset(0f, currentY),
            end = Offset(width, currentY),
            strokeWidth = 2.dp.toPx()
        )

        // Corner reticle brackets
        val bracketLength = 24.dp.toPx()
        val strokeWidth = 3.dp.toPx()
        val cornerColor = Color.White.copy(alpha = 0.85f)

        // Top-Left
        drawLine(cornerColor, Offset(0f, 0f), Offset(bracketLength, 0f), strokeWidth)
        drawLine(cornerColor, Offset(0f, 0f), Offset(0f, bracketLength), strokeWidth)

        // Top-Right
        drawLine(cornerColor, Offset(width, 0f), Offset(width - bracketLength, 0f), strokeWidth)
        drawLine(cornerColor, Offset(width, 0f), Offset(width, bracketLength), strokeWidth)

        // Bottom-Left
        drawLine(cornerColor, Offset(0f, height), Offset(bracketLength, height), strokeWidth)
        drawLine(cornerColor, Offset(0f, height), Offset(0f, height - bracketLength), strokeWidth)

        // Bottom-Right
        drawLine(cornerColor, Offset(width, height), Offset(width - bracketLength, height), strokeWidth)
        drawLine(cornerColor, Offset(width, height), Offset(width, height - bracketLength), strokeWidth)
    }
}
