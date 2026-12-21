package com.m3u.core.foundation.royal.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun RoyalCrownLogo(
    modifier: Modifier = Modifier,
    accentStart: Color = RoyalGoldColors.GoldBright,
    accentMid: Color = RoyalGoldColors.GoldPrimary,
    accentEnd: Color = RoyalGoldColors.GoldDeep,
    shieldBackground: Color = RoyalGoldColors.SurfaceCard,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val goldBrush = Brush.linearGradient(
            colors = listOf(accentStart, accentMid, accentEnd),
            start = Offset(0f, 0f),
            end = Offset(w, h),
        )
        val strokeWidth = minOf(w, h) * 0.045f

        drawRoundRect(
            color = shieldBackground,
            topLeft = Offset(strokeWidth, strokeWidth),
            size = Size(w - strokeWidth * 2f, h - strokeWidth * 2f),
            cornerRadius = CornerRadius(minOf(w, h) * 0.24f, minOf(w, h) * 0.24f),
        )
        drawRoundRect(
            brush = goldBrush,
            topLeft = Offset(strokeWidth, strokeWidth),
            size = Size(w - strokeWidth * 2f, h - strokeWidth * 2f),
            cornerRadius = CornerRadius(minOf(w, h) * 0.24f, minOf(w, h) * 0.24f),
            style = Stroke(width = strokeWidth),
        )

        val crownLeft = w * 0.22f
        val crownRight = w * 0.78f
        val crownBottom = h * 0.67f
        val crownMidY = h * 0.44f
        val crownPeakY = h * 0.26f
        val centerX = w * 0.50f

        val crownPath = Path().apply {
            moveTo(crownLeft, crownBottom)
            lineTo(w * 0.18f, crownMidY - h * 0.03f)
            lineTo(w * 0.36f, crownMidY + h * 0.05f)
            lineTo(centerX, crownPeakY)
            lineTo(w * 0.64f, crownMidY + h * 0.05f)
            lineTo(w * 0.82f, crownMidY - h * 0.03f)
            lineTo(crownRight, crownBottom)
            close()
        }
        drawPath(path = crownPath, brush = goldBrush)
        drawPath(
            path = crownPath,
            color = accentStart.copy(alpha = 0.7f),
            style = Stroke(
                width = strokeWidth * 0.45f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )

        drawRoundRect(
            brush = goldBrush,
            topLeft = Offset(crownLeft, h * 0.72f),
            size = Size(crownRight - crownLeft, h * 0.075f),
            cornerRadius = CornerRadius(h * 0.04f, h * 0.04f),
        )

        val orbRadius = minOf(w, h) * 0.04f
        drawCircle(
            color = accentStart,
            radius = orbRadius,
            center = Offset(w * 0.18f, crownMidY - h * 0.05f),
        )
        drawCircle(
            color = accentStart,
            radius = orbRadius * 1.15f,
            center = Offset(centerX, crownPeakY - h * 0.02f),
        )
        drawCircle(
            color = accentStart,
            radius = orbRadius,
            center = Offset(w * 0.82f, crownMidY - h * 0.05f),
        )
    }
}
