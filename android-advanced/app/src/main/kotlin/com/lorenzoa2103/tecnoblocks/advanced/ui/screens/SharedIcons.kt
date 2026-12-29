package com.lorenzoa2103.tecnoblocks.advanced.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lorenzoa2103.tecnoblocks.advanced.ui.theme.ArenaPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Glazed digital ceramic tile currency icon ("Piastrella Digitale TF").
 */
@Composable
fun DigitalTileIcon(
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val pad = w * 0.08f
        val side = w - pad * 2f
        val cr = CornerRadius(w * 0.18f)

        drawRoundRect(
            brush = Brush.linearGradient(
                listOf(Color(0xFF00E5FF), Color(0xFF00838F), Color(0xFF1A237E)),
                Offset(pad, pad), Offset(w - pad, h - pad),
            ),
            topLeft = Offset(pad, pad),
            size = Size(side, side),
            cornerRadius = cr,
        )
        // Diagonal porcelain gloss sheen
        val sheen = Path().apply {
            moveTo(pad + side * 0.15f, pad + side * 0.14f)
            lineTo(pad + side * 0.65f, pad + side * 0.14f)
            lineTo(pad + side * 0.15f, pad + side * 0.64f)
            close()
        }
        drawPath(sheen, Color.White.copy(alpha = 0.50f))
        // Inner golden digital pixel accent
        drawRoundRect(
            color = ArenaPalette.GoldLight,
            topLeft = Offset(w * 0.52f, h * 0.52f),
            size = Size(w * 0.22f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.06f),
        )
        drawRoundRect(
            color = Color(0xFFE0F7FA),
            topLeft = Offset(pad, pad),
            size = Size(side, side),
            cornerRadius = cr,
            style = Stroke(width = w * 0.08f),
        )
    }
}

@Composable
fun CrownIcon(
    color: Color = ArenaPalette.Gold,
    size: Dp = 20.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.12f, h * 0.78f)
            lineTo(w * 0.18f, h * 0.28f)
            lineTo(w * 0.37f, h * 0.52f)
            lineTo(w * 0.50f, h * 0.18f)
            lineTo(w * 0.63f, h * 0.52f)
            lineTo(w * 0.82f, h * 0.28f)
            lineTo(w * 0.88f, h * 0.78f)
            close()
        }
        drawPath(path, color)
        drawRect(ArenaPalette.CrimsonBright, Offset(w * 0.14f, h * 0.74f), Size(w * 0.72f, h * 0.12f))
    }
}

@Composable
fun StarGlyph(
    filled: Boolean,
    size: Dp = 16.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val outer = this.size.minDimension * 0.46f
        val inner = outer * 0.44f
        val path = Path()
        for (i in 0 until 10) {
            val angle = -PI / 2.0 + i * PI / 5.0
            val r = if (i % 2 == 0) outer else inner
            val x = cx + (cos(angle) * r).toFloat()
            val y = cy + (sin(angle) * r).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        if (filled) {
            drawPath(path, ArenaPalette.Gold)
            drawPath(path, ArenaPalette.GoldLight, style = Stroke(width = 1f))
        } else {
            drawPath(path, Color(0xFF333642))
            drawPath(path, Color(0xFF565B6E), style = Stroke(width = 1.2f))
        }
    }
}

@Composable
fun GearIcon(
    color: Color = ArenaPalette.TextPrimary,
    size: Dp = 20.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        val r = this.size.minDimension * 0.30f
        for (i in 0 until 8) {
            val a = i * (PI / 4.0)
            val dx = cos(a).toFloat()
            val dy = sin(a).toFloat()
            drawLine(
                color = color,
                start = Offset(c.x + dx * r * 0.85f, c.y + dy * r * 0.85f),
                end = Offset(c.x + dx * r * 1.48f, c.y + dy * r * 1.48f),
                strokeWidth = this.size.minDimension * 0.14f,
                cap = StrokeCap.Round,
            )
        }
        drawCircle(color, r, c)
        drawCircle(ArenaPalette.CardBg, r * 0.48f, c)
    }
}

@Composable
fun NavIconShop(color: Color, size: Dp = 22.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val roof = Path().apply {
            moveTo(w * 0.12f, h * 0.42f); lineTo(w * 0.22f, h * 0.16f)
            lineTo(w * 0.78f, h * 0.16f); lineTo(w * 0.88f, h * 0.42f); close()
        }
        drawPath(roof, color)
        drawRect(color, Offset(w * 0.18f, h * 0.48f), Size(w * 0.64f, h * 0.36f))
        drawRect(ArenaPalette.Obsidian, Offset(w * 0.40f, h * 0.58f), Size(w * 0.20f, h * 0.26f))
    }
}

@Composable
fun NavIconPlay(color: Color, size: Dp = 24.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.24f, h * 0.16f)
            lineTo(w * 0.84f, h * 0.50f)
            lineTo(w * 0.24f, h * 0.84f)
            close()
        }
        drawPath(path, color, style = Stroke(width = 2.2f, join = StrokeJoin.Round))
        drawPath(path, color)
    }
}

@Composable
fun NavIconClimb(color: Color, size: Dp = 22.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.16f, h * 0.82f)
            lineTo(w * 0.38f, h * 0.54f)
            lineTo(w * 0.54f, h * 0.64f)
            lineTo(w * 0.78f, h * 0.22f)
        }
        drawPath(path, color, style = Stroke(width = w * 0.13f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(ArenaPalette.Gold, w * 0.13f, Offset(w * 0.78f, h * 0.22f))
    }
}
