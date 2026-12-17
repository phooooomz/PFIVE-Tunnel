package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun PowerLineIcon(
    color: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 2.2.dp,
) {
    val strokePx = with(LocalDensity.current) { strokeWidth.toPx() }
    Canvas(modifier = modifier) {
        val scale = size.minDimension / 24f
        val stroke = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        // M12 3v8
        drawLine(
            color = color,
            start = Offset(12f * scale, 3f * scale),
            end = Offset(12f * scale, 11f * scale),
            strokeWidth = strokePx,
            cap = StrokeCap.Round,
        )
        // M6.3 6.3a8 8 0 1 0 11.4 0 (open top arc: startAngle -45 deg, sweep +270 deg)
        val radius = 8f * scale
        val topLeft = Offset(12f * scale - radius, 12f * scale - radius)
        drawArc(
            color = color,
            startAngle = -45f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = topLeft,
            size = Size(radius * 2f, radius * 2f),
            style = stroke,
        )
    }
}

@Composable
fun HomeLineIcon(
    color: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 1.6.dp,
) {
    val strokePx = with(LocalDensity.current) { strokeWidth.toPx() }
    Canvas(modifier = modifier) {
        val s = size.minDimension / 24f
        val stroke = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val roof = Path().apply {
            moveTo(3f * s, 11f * s)
            lineTo(12f * s, 4f * s)
            lineTo(21f * s, 11f * s)
        }
        drawPath(roof, color = color, style = stroke)

        val walls = Path().apply {
            moveTo(5f * s, 10f * s)
            lineTo(5f * s, 20f * s)
            lineTo(19f * s, 20f * s)
            lineTo(19f * s, 10f * s)
        }
        drawPath(walls, color = color, style = stroke)
    }
}

@Composable
fun ServersLineIcon(
    color: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 1.6.dp,
) {
    val strokePx = with(LocalDensity.current) { strokeWidth.toPx() }
    Canvas(modifier = modifier) {
        val s = size.minDimension / 24f
        val stroke = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val r = CornerRadius(2f * s, 2f * s)
        drawRoundRect(
            color = color,
            topLeft = Offset(3f * s, 4f * s),
            size = Size(18f * s, 6f * s),
            cornerRadius = r,
            style = stroke,
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(3f * s, 14f * s),
            size = Size(18f * s, 6f * s),
            cornerRadius = r,
            style = stroke,
        )
    }
}

@Composable
fun RulesLineIcon(
    color: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 1.6.dp,
) {
    val strokePx = with(LocalDensity.current) { strokeWidth.toPx() }
    Canvas(modifier = modifier) {
        val s = size.minDimension / 24f
        // Row 1: M4 6h10 M18 6h2
        drawLine(color, Offset(4f * s, 6f * s), Offset(14f * s, 6f * s), strokePx, StrokeCap.Round)
        drawLine(color, Offset(18f * s, 6f * s), Offset(20f * s, 6f * s), strokePx, StrokeCap.Round)
        // Row 2: M4 12h4 M12 12h8
        drawLine(color, Offset(4f * s, 12f * s), Offset(8f * s, 12f * s), strokePx, StrokeCap.Round)
        drawLine(color, Offset(12f * s, 12f * s), Offset(20f * s, 12f * s), strokePx, StrokeCap.Round)
        // Row 3: M4 18h12 M20 18h0
        drawLine(color, Offset(4f * s, 18f * s), Offset(16f * s, 18f * s), strokePx, StrokeCap.Round)
        drawCircle(color, radius = strokePx * 0.65f, center = Offset(20f * s, 18f * s))
    }
}

@Composable
fun SettingsLineIcon(
    color: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 1.6.dp,
) {
    val strokePx = with(LocalDensity.current) { strokeWidth.toPx() }
    Canvas(modifier = modifier) {
        val s = size.minDimension / 24f
        val stroke = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(
            color = color,
            radius = 3.2f * s,
            center = Offset(12f * s, 12f * s),
            style = stroke,
        )
        drawLine(color, Offset(12f * s, 2f * s), Offset(12f * s, 5.2f * s), strokePx, StrokeCap.Round)
        drawLine(color, Offset(12f * s, 18.8f * s), Offset(12f * s, 22f * s), strokePx, StrokeCap.Round)
        drawLine(color, Offset(2f * s, 12f * s), Offset(5.2f * s, 12f * s), strokePx, StrokeCap.Round)
        drawLine(color, Offset(18.8f * s, 12f * s), Offset(22f * s, 12f * s), strokePx, StrokeCap.Round)
        drawLine(color, Offset(4.9f * s, 4.9f * s), Offset(7.2f * s, 7.2f * s), strokePx, StrokeCap.Round)
        drawLine(color, Offset(16.8f * s, 16.8f * s), Offset(19.1f * s, 19.1f * s), strokePx, StrokeCap.Round)
        drawLine(color, Offset(19.1f * s, 4.9f * s), Offset(16.8f * s, 7.2f * s), strokePx, StrokeCap.Round)
        drawLine(color, Offset(7.2f * s, 16.8f * s), Offset(4.9f * s, 19.1f * s), strokePx, StrokeCap.Round)
    }
}

@Composable
fun BackArrowLineIcon(
    color: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 1.8.dp,
) {
    val strokePx = with(LocalDensity.current) { strokeWidth.toPx() }
    Canvas(modifier = modifier) {
        val s = size.minDimension / 24f
        val path = Path().apply {
            moveTo(15f * s, 6f * s)
            lineTo(9f * s, 12f * s)
            lineTo(15f * s, 18f * s)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
fun SearchLineIcon(
    color: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 1.8.dp,
) {
    val strokePx = with(LocalDensity.current) { strokeWidth.toPx() }
    Canvas(modifier = modifier) {
        val s = size.minDimension / 24f
        val stroke = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(
            color = color,
            radius = 7f * s,
            center = Offset(11f * s, 11f * s),
            style = stroke,
        )
        drawLine(
            color = color,
            start = Offset(16f * s, 16f * s),
            end = Offset(20f * s, 20f * s),
            strokeWidth = strokePx,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun CloseLineIcon(
    color: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 1.8.dp,
) {
    val strokePx = with(LocalDensity.current) { strokeWidth.toPx() }
    Canvas(modifier = modifier) {
        val s = size.minDimension / 24f
        drawLine(color, Offset(6f * s, 6f * s), Offset(18f * s, 18f * s), strokePx, StrokeCap.Round)
        drawLine(color, Offset(18f * s, 6f * s), Offset(6f * s, 18f * s), strokePx, StrokeCap.Round)
    }
}

@Composable
fun ChevronRightLineIcon(
    color: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 1.8.dp,
) {
    val strokePx = with(LocalDensity.current) { strokeWidth.toPx() }
    Canvas(modifier = modifier) {
        val s = size.minDimension / 24f
        val path = Path().apply {
            moveTo(9f * s, 6f * s)
            lineTo(15f * s, 12f * s)
            lineTo(9f * s, 18f * s)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
