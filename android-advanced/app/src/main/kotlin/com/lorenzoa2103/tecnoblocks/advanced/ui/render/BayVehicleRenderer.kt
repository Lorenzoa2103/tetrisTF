package com.lorenzoa2103.tecnoblocks.advanced.ui.render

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
import com.lorenzoa2103.tecnoblocks.advanced.engine.BayAnimation
import com.lorenzoa2103.tecnoblocks.advanced.engine.Grid
import com.lorenzoa2103.tecnoblocks.advanced.model.ArenaThemeId
import com.lorenzoa2103.tecnoblocks.advanced.model.BayVehicleType
import com.lorenzoa2103.tecnoblocks.advanced.model.BlockSkinId
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * Upgraded evolving bottom loading bay and transport vehicles with headlights, cab reflections,
 * exhaust details, fan-shaped AGV laser scanners, glowing conveyor rollers, and armored lava plow.
 */
fun DrawScope.drawArenaBottomBay(
    layout: ArenaLayoutMetrics,
    theme: ArenaThemeId,
    skin: BlockSkinId,
    bayAnimation: BayAnimation?,
    timeMs: Float,
    scratchPath: Path,
) {
    val colors = arenaColorsFor(theme)
    val bayY = layout.bayTop
    val totalH = (layout.height - bayY).coerceAtLeast(layout.bayContentHeight)
    val scale = (layout.bayContentHeight / 92f).coerceIn(0.65f, 1.32f)

    drawRect(colors.bayBg, Offset(0f, bayY), Size(layout.width, totalH))

    val stripeH = 7.5f * scale
    clipRect(0f, bayY, layout.width, bayY + stripeH) {
        drawRect(Color(0xFF15161B), Offset(0f, bayY), Size(layout.width, stripeH))
        val step = 18f * scale
        val band = 9f * scale
        var x = -stripeH
        while (x < layout.width + step) {
            scratchPath.rewind()
            scratchPath.moveTo(x, bayY + stripeH)
            scratchPath.lineTo(x + stripeH, bayY)
            scratchPath.lineTo(x + band + stripeH, bayY)
            scratchPath.lineTo(x + band, bayY + stripeH)
            scratchPath.close()
            drawPath(scratchPath, colors.hazardStripe)
            x += step
        }
    }

    val floorY = bayY + layout.bayContentHeight - 10f * scale
    drawRect(Color(0xFF424654), Offset(0f, floorY), Size(layout.width, max(1.5f, 2f * scale)))

    if (theme == ArenaThemeId.LAVA_THRONE) {
        val pulse = 0.5f + 0.5f * sin(timeMs * 0.005f)
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFF6D00).copy(alpha = 0.40f + 0.25f * pulse), Color(0xFF5D1200))),
            topLeft = Offset(0f, floorY),
            size = Size(layout.width, (totalH - (floorY - bayY)).coerceAtLeast(8f)),
        )
    }

    if (bayAnimation == null) return

    val t = bayAnimation.normalized
    val rows = bayAnimation.rows
    val cargoBlock = max(6f, layout.blockSize * 0.52f)
    val cargoW = Grid.COLS * cargoBlock
    val cargoRestX = layout.gridLeft + (layout.gridWidth - cargoW) / 2f
    val cargoRestBottom = floorY - 4f * scale
    val stopMastX = cargoRestX + cargoW + 3f * scale
    val enterStartX = layout.width + cargoW + 18f * scale
    val exitEndX = -104f * scale

    var showVehicle = true
    var alpha = 1f
    val cargoX: Float
    val cargoBottom: Float
    val vehicleX: Float
    val lift: Float

    when {
        t < 0.14f -> {
            val u = 1f - (1f - t / 0.14f) * (1f - t / 0.14f)
            cargoX = cargoRestX
            cargoBottom = (bayY + stripeH) + (cargoRestBottom - (bayY + stripeH)) * u
            vehicleX = enterStartX; lift = 0f; showVehicle = false
        }
        t < 0.42f -> {
            val u = (t - 0.14f) / 0.28f
            val eased = u * u * (3f - 2f * u)
            cargoX = cargoRestX; cargoBottom = cargoRestBottom
            vehicleX = enterStartX + (stopMastX - enterStartX) * eased; lift = 0f
        }
        t < 0.56f -> {
            val u = (t - 0.42f) / 0.14f
            lift = 13f * scale * u * u * (3f - 2f * u)
            cargoX = cargoRestX; cargoBottom = cargoRestBottom - lift; vehicleX = stopMastX
        }
        else -> {
            val u = (t - 0.56f) / 0.44f
            val eased = u * u
            vehicleX = stopMastX + (exitEndX - stopMastX) * eased
            lift = 13f * scale
            cargoX = cargoRestX + (vehicleX - stopMastX)
            cargoBottom = cargoRestBottom - lift
            alpha = (1f - max(0f, (u - 0.35f) / 0.65f)).coerceIn(0f, 1f)
        }
    }

    clipRect(0f, bayY, layout.width, bayY + layout.bayContentHeight + 6f * scale) {
        if (showVehicle) {
            drawVehicleForTheme(theme.vehicle, vehicleX, floorY, lift, cargoW, bayAnimation.progressMs, scale, alpha, scratchPath)
        }

        val cargoTop = cargoBottom - rows.size * cargoBlock
        for (i in rows.indices) {
            val row = rows[i]
            for (j in row.indices) {
                val sid = row[j]
                if (sid != Grid.EMPTY_BLOCK) {
                    drawSkinnedBlock(
                        color = shapeColorFor(sid),
                        x = cargoX + j * cargoBlock,
                        y = cargoTop + i * cargoBlock,
                        blockSize = cargoBlock,
                        skin = skin,
                        timeMs = timeMs,
                        alpha = alpha,
                        isGarbage = sid == Grid.GARBAGE_BLOCK,
                        scratchPath = scratchPath,
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawVehicleForTheme(
    type: BayVehicleType,
    mastX: Float,
    floorY: Float,
    lift: Float,
    cargoW: Float,
    progressMs: Float,
    scale: Float,
    alpha: Float,
    path: Path,
) {
    val bodyTop: Color
    val bodyBot: Color
    val rearColor: Color
    val beaconColor: Color
    when (type) {
        BayVehicleType.FORKLIFT_RED -> {
            bodyTop = Color(0xFFD81E4C); bodyBot = Color(0xFF8C0023); rearColor = Color(0xFF5C0017); beaconColor = Color(0xFFFF9800)
        }
        BayVehicleType.ROLLER_CONVEYOR -> {
            drawRollerShuttle(mastX, floorY, lift, cargoW, progressMs, scale, alpha)
            return
        }
        BayVehicleType.LASER_AGV -> {
            drawAgvShuttle(mastX, floorY, lift, cargoW, Color(0xFF2196F3), Color(0xFF0D47A1), Color(0xFF00E5FF), scale, alpha, path)
            return
        }
        BayVehicleType.HEAVY_AGV_YELLOW -> {
            drawAgvShuttle(mastX, floorY, lift, cargoW, Color(0xFFFFCA28), Color(0xFFE65100), Color(0xFFFFEA00), scale, alpha, path)
            return
        }
        BayVehicleType.KILN_RAIL_CAR -> {
            bodyTop = Color(0xFF8D6E63); bodyBot = Color(0xFF4E342E); rearColor = Color(0xFFBF360C); beaconColor = Color(0xFFFF6D00)
        }
        BayVehicleType.MAGMA_CRAWLER -> {
            drawMagmaCrawler(mastX, floorY, lift, cargoW, progressMs, scale, alpha, path)
            return
        }
    }

    val forkY = floorY - 4f * scale - lift
    // Headlight beam forward
    path.rewind()
    path.moveTo(mastX + 4f * scale, floorY - 21f * scale)
    path.lineTo(mastX - 38f * scale, floorY - 30f * scale)
    path.lineTo(mastX - 38f * scale, floorY - 4f * scale)
    path.close()
    drawPath(path, Color(0xFFFFF59D).copy(alpha = 0.14f * alpha))

    // Chrome forks + load backrest
    drawRect(Color(0xFFCFD8DC).copy(alpha = alpha), Offset(mastX - cargoW - 4f * scale, forkY), Size(cargoW + 4f * scale, 4f * scale))
    drawRect(Color(0xFFB0BEC5).copy(alpha = alpha), Offset(mastX - 4f * scale, forkY - 16f * scale), Size(4f * scale, 20f * scale))
    drawRect(Color(0xFF455A64).copy(alpha = alpha), Offset(mastX, floorY - 56f * scale), Size(5f * scale, 52f * scale))
    drawRect(Color(0xFFB0BEC5).copy(alpha = alpha), Offset(mastX + 1.5f * scale, floorY - 54f * scale), Size(2f * scale, 48f * scale))

    val fx = mastX + 5f * scale
    val bodyY = floorY - 27f * scale
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(bodyTop.copy(alpha = alpha), bodyBot.copy(alpha = alpha)), bodyY, bodyY + 20f * scale),
        topLeft = Offset(fx, bodyY), size = Size(54f * scale, 20f * scale), cornerRadius = CornerRadius(4f * scale),
    )
    drawRoundRect(rearColor.copy(alpha = alpha), Offset(fx + 38f * scale, bodyY + 2f * scale), Size(16f * scale, 16f * scale), CornerRadius(5f * scale))
    // Exhaust vents
    for (v in 0..2) {
        drawRect(Color(0xFF1F1F1F).copy(alpha = 0.7f * alpha), Offset(fx + 42f * scale, bodyY + (5f + v * 3.5f) * scale), Size(9f * scale, 1.8f * scale))
    }
    // Lower skirt
    drawRect(Color(0xFF212121).copy(alpha = alpha), Offset(fx + 2f * scale, bodyY + 13f * scale), Size(50f * scale, 5f * scale))
    // Glass cab windshield highlight
    val cabTop = floorY - 53f * scale
    path.rewind()
    path.moveTo(fx + 6f * scale, bodyY)
    path.lineTo(fx + 10f * scale, cabTop)
    path.lineTo(fx + 36f * scale, cabTop)
    path.lineTo(fx + 42f * scale, bodyY)
    drawPath(path, Color(0xFF81D4FA).copy(alpha = 0.16f * alpha))
    drawPath(path, Color(0xFF37474F).copy(alpha = alpha), style = Stroke(max(2f, 3f * scale), cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Glowing headlight
    drawCircle(Color(0xFFFFF59D).copy(alpha = alpha), 2.5f * scale, Offset(fx + 1f * scale, bodyY + 5f * scale))

    val pulse = 0.5f + 0.5f * sin(progressMs * 0.025f)
    val beacon = Offset(fx + 24f * scale, cabTop - 3f * scale)
    drawCircle(beaconColor.copy(alpha = (0.35f + 0.50f * pulse) * alpha), 10f * scale, beacon)
    drawCircle(beaconColor.copy(alpha = alpha), max(2f, 3.2f * scale), beacon)

    drawSpokedWheel(fx + 10f * scale, floorY, 9f * scale, mastX, scale, alpha)
    drawSpokedWheel(fx + 44f * scale, floorY, 8f * scale, mastX, scale, alpha)
}

private fun DrawScope.drawRollerShuttle(mastX: Float, floorY: Float, lift: Float, cargoW: Float, progressMs: Float, scale: Float, alpha: Float) {
    val bedY = floorY - 13f * scale - lift
    val left = mastX - cargoW - 8f * scale
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF455A64).copy(alpha = alpha), Color(0xFF1C2630).copy(alpha = alpha)), bedY, bedY + 11f * scale),
        topLeft = Offset(left, bedY), size = Size(cargoW + 50f * scale, 11f * scale), cornerRadius = CornerRadius(3f * scale),
    )
    drawRect(Color(0xFF00E5FF).copy(alpha = 0.85f * alpha), Offset(left + 6f * scale, bedY + 2f * scale), Size(cargoW + 38f * scale, 2.2f * scale))
    var rx = left + 8f * scale
    while (rx <= mastX + 36f * scale) {
        drawSpokedWheel(rx, floorY, 5.5f * scale, mastX + progressMs * 0.025f, scale, alpha)
        rx += 20f * scale
    }
}

private fun DrawScope.drawAgvShuttle(mastX: Float, floorY: Float, lift: Float, cargoW: Float, topCol: Color, botCol: Color, laserColor: Color, scale: Float, alpha: Float, path: Path) {
    val deckY = floorY - 17f * scale - lift
    val left = mastX - cargoW - 8f * scale
    // Fan-shaped forward lidar safety zone
    path.rewind()
    path.moveTo(left + 2f * scale, deckY + 6f * scale)
    path.lineTo(left - 34f * scale, deckY - 6f * scale)
    path.lineTo(left - 34f * scale, deckY + 18f * scale)
    path.close()
    drawPath(path, laserColor.copy(alpha = 0.22f * alpha))

    drawRoundRect(
        brush = Brush.verticalGradient(listOf(topCol.copy(alpha = alpha), botCol.copy(alpha = alpha)), deckY, deckY + 13f * scale),
        topLeft = Offset(left, deckY), size = Size(cargoW + 60f * scale, 13f * scale), cornerRadius = CornerRadius(6f * scale),
    )
    drawRect(Color(0xFF141820).copy(alpha = alpha), Offset(left + 8f * scale, deckY + 4f * scale), Size(cargoW + 44f * scale, 4f * scale))
    drawCircle(laserColor.copy(alpha = alpha), 3.6f * scale, Offset(left + 5f * scale, deckY + 6.5f * scale))
    drawSpokedWheel(left + 16f * scale, floorY, 6f * scale, mastX, scale, alpha)
    drawSpokedWheel(left + cargoW + 44f * scale, floorY, 6f * scale, mastX, scale, alpha)
}

private fun DrawScope.drawMagmaCrawler(mastX: Float, floorY: Float, lift: Float, cargoW: Float, progressMs: Float, scale: Float, alpha: Float, path: Path) {
    val deckY = floorY - 19f * scale - lift
    val left = mastX - cargoW - 10f * scale
    val glow = 0.6f + 0.4f * sin(progressMs * 0.02f)

    // Armored molten heat plow blade on front
    path.rewind()
    path.moveTo(left, deckY - 2f * scale)
    path.lineTo(left - 14f * scale, floorY - 3f * scale)
    path.lineTo(left + 6f * scale, floorY - 3f * scale)
    path.close()
    drawPath(path, Color(0xFFFF6D00).copy(alpha = (0.75f + 0.25f * glow) * alpha))

    // Heavy caterpillar tracks
    drawRoundRect(Color(0xFF191210).copy(alpha = alpha), Offset(left, floorY - 14f * scale), Size(cargoW + 66f * scale, 14f * scale), CornerRadius(7f * scale))
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF5D2D1E).copy(alpha = alpha), Color(0xFF28120B).copy(alpha = alpha)), deckY - 8f * scale, deckY + 8f * scale),
        topLeft = Offset(left + 6f * scale, deckY - 8f * scale), size = Size(cargoW + 52f * scale, 16f * scale), cornerRadius = CornerRadius(4f * scale),
    )
    drawRect(Color(0xFFFFB300).copy(alpha = glow * alpha), Offset(left + 10f * scale, deckY - 1f * scale), Size(cargoW + 44f * scale, 3f * scale))
    drawCircle(Color(0xFFFF5722).copy(alpha = alpha), 4.5f * scale, Offset(mastX + 28f * scale, deckY - 12f * scale))
    drawSpokedWheel(left + 14f * scale, floorY, 6.5f * scale, mastX, scale, alpha)
    drawSpokedWheel(left + cargoW * 0.5f + 22f * scale, floorY, 6.5f * scale, mastX, scale, alpha)
    drawSpokedWheel(left + cargoW + 50f * scale, floorY, 6.5f * scale, mastX, scale, alpha)
}

private fun DrawScope.drawSpokedWheel(cx: Float, floorY: Float, r: Float, mastX: Float, scale: Float, alpha: Float) {
    val center = Offset(cx, floorY - r)
    drawCircle(Color(0xFF141619).copy(alpha = alpha), r, center)
    drawCircle(Color(0xFFB0BEC5).copy(alpha = alpha), max(1.5f, r * 0.55f), center)
    val rot = -mastX / max(1f, r)
    val spokeR = r * 0.55f
    val col = Color(0xFF2D333B).copy(alpha = alpha)
    for (off in doubleArrayOf(0.0, PI / 2.0)) {
        val a = rot + off
        val dx = (cos(a) * spokeR).toFloat()
        val dy = (sin(a) * spokeR).toFloat()
        drawLine(col, Offset(center.x - dx, center.y - dy), Offset(center.x + dx, center.y + dy), max(1f, 1.8f * scale))
    }
}
