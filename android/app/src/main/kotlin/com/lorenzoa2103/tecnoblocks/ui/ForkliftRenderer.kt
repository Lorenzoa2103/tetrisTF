package com.lorenzoa2103.tecnoblocks.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import com.lorenzoa2103.tecnoblocks.engine.ForkliftAnimation
import com.lorenzoa2103.tecnoblocks.engine.Grid
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * Renders the bottom industrial loading bay with diagonal yellow/black safety stripes
 * and the animated 4-phase TecnoFerrari forklift hauling away cleared rows.
 */
fun DrawScope.drawBottomBay(
    layout: GameLayoutMetrics,
    forkliftAnimation: ForkliftAnimation?,
) {
    val bayY = layout.bayTop
    val totalBayHeight = (layout.height - bayY).coerceAtLeast(layout.bayContentHeight)
    val scale = (layout.bayContentHeight / 94f).coerceIn(0.65f, 1.35f)

    // Bay background
    drawRect(
        color = TecnoPalette.BayBg,
        topLeft = Offset(0f, bayY),
        size = Size(layout.width, totalBayHeight),
    )

    // Diagonal hazard stripe strip along top of bay
    val stripeH = 8f * scale
    clipRect(left = 0f, top = bayY, right = layout.width, bottom = bayY + stripeH) {
        drawRect(
            color = TecnoPalette.HazardBlack,
            topLeft = Offset(0f, bayY),
            size = Size(layout.width, stripeH),
        )
        val step = 18f * scale
        val band = 9f * scale
        var x = -stripeH
        while (x < layout.width + step) {
            val path = Path().apply {
                moveTo(x, bayY + stripeH)
                lineTo(x + stripeH, bayY)
                lineTo(x + band + stripeH, bayY)
                lineTo(x + band, bayY + stripeH)
                close()
            }
            drawPath(path, color = TecnoPalette.HazardYellow)
            x += step
        }
    }

    // Floor line
    val floorOffsetY = layout.bayContentHeight - 10f * scale
    val floorY = bayY + floorOffsetY
    drawRect(
        color = TecnoPalette.FloorLine,
        topLeft = Offset(0f, floorY),
        size = Size(layout.width, max(1.5f, 2f * scale)),
    )

    if (forkliftAnimation == null) return

    val t = forkliftAnimation.normalized
    val rows = forkliftAnimation.rows
    val cargoBlock = max(6f, layout.blockSize * 0.54f)
    val cargoW = Grid.COLS * cargoBlock
    val cargoRestX = layout.gridLeft + (layout.gridWidth - cargoW) / 2f
    val cargoRestBottom = floorY - 4f * scale
    val stopMastX = cargoRestX + cargoW + 3f * scale
    val enterStartX = layout.width + cargoW + 18f * scale
    val exitEndX = -88f * scale

    var showForklift = true
    var alpha = 1f
    val cargoX: Float
    val cargoBottom: Float
    val mastX: Float
    val lift: Float

    when {
        t < 0.14f -> {
            val u = 1f - (1f - t / 0.14f) * (1f - t / 0.14f)
            cargoX = cargoRestX
            cargoBottom = (bayY + stripeH) + (cargoRestBottom - (bayY + stripeH)) * u
            mastX = enterStartX
            lift = 0f
            showForklift = false
        }
        t < 0.42f -> {
            val u = (t - 0.14f) / 0.28f
            val eased = u * u * (3f - 2f * u)
            cargoX = cargoRestX
            cargoBottom = cargoRestBottom
            mastX = enterStartX + (stopMastX - enterStartX) * eased
            lift = 0f
        }
        t < 0.56f -> {
            val u = (t - 0.42f) / 0.14f
            lift = 14f * scale * u * u * (3f - 2f * u)
            cargoX = cargoRestX
            cargoBottom = cargoRestBottom - lift
            mastX = stopMastX
        }
        else -> {
            val u = (t - 0.56f) / 0.44f
            val eased = u * u
            mastX = stopMastX + (exitEndX - stopMastX) * eased
            lift = 14f * scale
            cargoX = cargoRestX + (mastX - stopMastX)
            cargoBottom = cargoRestBottom - lift
            alpha = (1f - max(0f, (u - 0.35f) / 0.65f)).coerceIn(0f, 1f)
        }
    }

    clipRect(left = 0f, top = bayY, right = layout.width, bottom = bayY + layout.bayContentHeight + 6f * scale) {
        if (showForklift) {
            drawForkliftVehicle(
                mastX = mastX,
                floorY = floorY,
                lift = lift,
                cargoW = cargoW,
                progressMs = forkliftAnimation.progressMs,
                scale = scale,
                alpha = alpha,
            )
        }

        // Cargo blocks (the actual cleared rows in their original colors)
        val cargoTop = cargoBottom - rows.size * cargoBlock
        for (i in rows.indices) {
            val row = rows[i]
            for (j in row.indices) {
                val shapeId = row[j]
                if (shapeId != Grid.EMPTY_BLOCK) {
                    drawBeveledBlock(
                        color = TecnoPalette.shapeColor(shapeId),
                        x = cargoX + j * cargoBlock,
                        y = cargoTop + i * cargoBlock,
                        blockSize = cargoBlock,
                        alpha = alpha,
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawForkliftVehicle(
    mastX: Float,
    floorY: Float,
    lift: Float,
    cargoW: Float,
    progressMs: Float,
    scale: Float,
    alpha: Float,
) {
    val forkY = floorY - 4f * scale - lift
    // Horizontal forks + backrest
    drawRect(
        color = Color(0xFFC8C8C8).copy(alpha = alpha),
        topLeft = Offset(mastX - cargoW - 4f * scale, forkY),
        size = Size(cargoW + 4f * scale, 4f * scale),
    )
    drawRect(
        color = Color(0xFFB0B0B0).copy(alpha = alpha),
        topLeft = Offset(mastX - 4f * scale, forkY - 16f * scale),
        size = Size(4f * scale, 20f * scale),
    )

    // Mast rails
    drawRect(
        color = Color(0xFF6E6E6E).copy(alpha = alpha),
        topLeft = Offset(mastX, floorY - 58f * scale),
        size = Size(4f * scale, 54f * scale),
    )
    drawRect(
        color = Color(0xFFA4A4A4).copy(alpha = alpha),
        topLeft = Offset(mastX + 1f * scale, floorY - 56f * scale),
        size = Size(2f * scale, 50f * scale),
    )

    // Main TecnoFerrari crimson chassis + counterweight + trim
    val fx = mastX + 4f * scale
    val bodyY = floorY - 27f * scale
    drawRoundRect(
        color = TecnoPalette.Accent.copy(alpha = alpha),
        topLeft = Offset(fx, bodyY),
        size = Size(54f * scale, 20f * scale),
        cornerRadius = CornerRadius(4f * scale, 4f * scale),
    )
    drawRoundRect(
        color = TecnoPalette.AccentDark.copy(alpha = alpha),
        topLeft = Offset(fx + 38f * scale, bodyY + 2f * scale),
        size = Size(16f * scale, 16f * scale),
        cornerRadius = CornerRadius(5f * scale, 5f * scale),
    )
    drawRect(
        color = Color(0xFF262626).copy(alpha = alpha),
        topLeft = Offset(fx + 2f * scale, bodyY + 13f * scale),
        size = Size(50f * scale, 5f * scale),
    )

    // Safety cab roll-cage + operator seat
    val cabTop = floorY - 54f * scale
    val cabPath = Path().apply {
        moveTo(fx + 6f * scale, bodyY)
        lineTo(fx + 10f * scale, cabTop)
        lineTo(fx + 36f * scale, cabTop)
        lineTo(fx + 42f * scale, bodyY)
    }
    drawPath(
        path = cabPath,
        color = Color(0xFF4A4A4A).copy(alpha = alpha),
        style = Stroke(width = max(2f, 3f * scale), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawRoundRect(
        color = Color(0xFF222222).copy(alpha = alpha),
        topLeft = Offset(fx + 18f * scale, bodyY - 6f * scale),
        size = Size(12f * scale, 6f * scale),
        cornerRadius = CornerRadius(2f * scale, 2f * scale),
    )

    // Pulsing amber warning beacon
    val pulse = 0.5f + 0.5f * sin(progressMs * 0.025f)
    val beacon = Offset(fx + 24f * scale, cabTop - 3f * scale)
    val glowRadius = 11f * scale
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFD54F).copy(alpha = (0.35f + 0.5f * pulse) * alpha),
                Color.Transparent,
            ),
            center = beacon,
            radius = glowRadius,
        ),
        radius = glowRadius,
        center = beacon,
    )
    drawCircle(
        color = Color(0xFFFF9800).copy(alpha = alpha),
        radius = max(2f, 3f * scale),
        center = beacon,
    )

    // Rotating wheels with spokes
    drawWheel(fx + 10f * scale, floorY, 9f * scale, mastX, scale, alpha)
    drawWheel(fx + 44f * scale, floorY, 8f * scale, mastX, scale, alpha)
}

private fun DrawScope.drawWheel(
    cx: Float,
    floorY: Float,
    radius: Float,
    mastX: Float,
    scale: Float,
    alpha: Float,
) {
    val center = Offset(cx, floorY - radius)
    drawCircle(Color(0xFF181818).copy(alpha = alpha), radius = radius, center = center)
    drawCircle(Color(0xFF9E9E9E).copy(alpha = alpha), radius = max(2f, radius * 0.55f), center = center)

    val rot = -mastX / max(1f, radius)
    val spokeR = radius * 0.55f
    val spokeW = max(1f, 2f * scale)
    val spokeColor = Color(0xFF333333).copy(alpha = alpha)
    for (offset in doubleArrayOf(0.0, PI / 2.0)) {
        val a = rot + offset
        val dx = (cos(a) * spokeR).toFloat()
        val dy = (sin(a) * spokeR).toFloat()
        drawLine(
            color = spokeColor,
            start = Offset(center.x - dx, center.y - dy),
            end = Offset(center.x + dx, center.y + dy),
            strokeWidth = spokeW,
        )
    }
}
