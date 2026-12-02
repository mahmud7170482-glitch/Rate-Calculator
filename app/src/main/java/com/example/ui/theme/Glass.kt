package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Shared blue "glass" palette used across every screen. */
object Glass {
    val Blue = Color(0xFF1565E8)
    val BlueBright = Color(0xFF2F7BFF)
    val BlueDark = Color(0xFF0A47C2)
    val BlueDeep = Color(0xFF0B3A8F)
    val BlueLight = Color(0xFFDCE8FF)
    val BlueSoft = Color(0xFFEEF4FF)
    val Ink = Color(0xFF0F1E3D)
    val Muted = Color(0xFF5B6B8C)
    val Surface = Color.White.copy(alpha = 0.82f)
    val Edge = Color.White.copy(alpha = 0.95f)

    /** Solid blue for primary buttons (AC, =, main actions). */
    val PrimaryBrush = Brush.verticalGradient(listOf(BlueBright, BlueDark))
    /** Soft light-blue for operator keys and chips. */
    val SoftBrush = Brush.verticalGradient(listOf(Color(0xFFEAF2FF), Color(0xFFC9DCFF)))
    /** Frosted white for normal keys and cards. */
    val FrostBrush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFE6EEFC)))
    /** Header banners on the other tabs. */
    val HeaderBrush = Brush.linearGradient(listOf(BlueBright, BlueDark))
}

/**
 * Glass surface: soft blue shadow, frosted fill and a bright white edge.
 */
fun Modifier.glass(
    shape: Shape,
    elevation: Dp = 6.dp,
    brush: Brush = Glass.FrostBrush
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        ambientColor = Glass.Blue.copy(alpha = 0.35f),
        spotColor = Glass.Blue.copy(alpha = 0.35f)
    )
    .clip(shape)
    .background(brush)
    .border(1.dp, Glass.Edge, shape)

/** Light-blue gradient background with flowing blue waves, drawn behind the whole app. */
@Composable
fun AppBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Base
        drawRect(
            Brush.verticalGradient(
                listOf(Color(0xFFE8F0FF), Color(0xFFF3F7FF), Color(0xFFE2ECFF))
            )
        )

        // Top-left waves (light layer, then deep layer)
        val topLight = Path().apply {
            moveTo(0f, 0f)
            lineTo(w * 0.80f, 0f)
            cubicTo(w * 0.62f, h * 0.07f, w * 0.40f, h * 0.06f, w * 0.22f, h * 0.15f)
            cubicTo(w * 0.12f, h * 0.20f, w * 0.05f, h * 0.20f, 0f, h * 0.22f)
            close()
        }
        drawPath(
            topLight,
            Brush.linearGradient(
                listOf(Color(0xFF6FA4FF).copy(alpha = 0.55f), Color(0xFFBFD6FF).copy(alpha = 0.25f)),
                start = Offset(0f, 0f), end = Offset(w, h * 0.2f)
            )
        )
        val topDeep = Path().apply {
            moveTo(0f, 0f)
            lineTo(w * 0.60f, 0f)
            cubicTo(w * 0.50f, h * 0.04f, w * 0.34f, h * 0.03f, w * 0.22f, h * 0.08f)
            cubicTo(w * 0.12f, h * 0.12f, w * 0.06f, h * 0.15f, 0f, h * 0.17f)
            close()
        }
        drawPath(
            topDeep,
            Brush.linearGradient(
                listOf(Glass.BlueDark, Glass.BlueBright),
                start = Offset(0f, 0f), end = Offset(w * 0.6f, h * 0.15f)
            )
        )

        // Bottom waves
        val bottomLight = Path().apply {
            moveTo(0f, h * 0.84f)
            cubicTo(w * 0.30f, h * 0.80f, w * 0.60f, h * 0.90f, w, h * 0.80f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            bottomLight,
            Brush.verticalGradient(
                listOf(Color(0xFFBFD6FF).copy(alpha = 0.45f), Color(0xFF8DB6FF).copy(alpha = 0.55f)),
                startY = h * 0.8f, endY = h
            )
        )
        val bottomDeep = Path().apply {
            moveTo(w * 0.35f, h)
            cubicTo(w * 0.60f, h * 0.93f, w * 0.80f, h * 0.90f, w, h * 0.86f)
            lineTo(w, h)
            close()
        }
        drawPath(
            bottomDeep,
            Brush.linearGradient(
                listOf(Color(0xFF5B95FF).copy(alpha = 0.55f), Glass.Blue.copy(alpha = 0.7f)),
                start = Offset(w * 0.4f, h), end = Offset(w, h * 0.86f)
            )
        )
    }
}

/** Small calculator icon (the core icon set has none). */
@Composable
fun CalculatorGlyph(color: Color, modifier: Modifier = Modifier.size(24.dp)) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.08f
        val w = size.width * 0.70f
        val h = size.height * 0.86f
        val left = (size.width - w) / 2
        val top = (size.height - h) / 2
        drawRoundRect(
            color = color,
            topLeft = Offset(left, top),
            size = Size(w, h),
            cornerRadius = CornerRadius(stroke * 1.8f),
            style = Stroke(width = stroke)
        )
        // Screen
        drawRoundRect(
            color = color,
            topLeft = Offset(left + w * 0.2f, top + h * 0.14f),
            size = Size(w * 0.6f, h * 0.16f),
            cornerRadius = CornerRadius(stroke)
        )
        // 3 x 3 buttons
        val dot = stroke * 0.95f
        for (r in 0..2) for (c in 0..2) {
            drawCircle(
                color = color,
                radius = dot,
                center = Offset(left + w * (0.27f + c * 0.23f), top + h * (0.48f + r * 0.17f))
            )
        }
    }
}
