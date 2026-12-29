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
 * Renders the evolving bottom loading bay and the arena's matching transport vehicle
 * hauling cleared ceramic rows out of the playfield.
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

    // Diagonal hazard stripe along bay edge
    val stripeH = 7.5f * scale
    clipRect(0f, bayY, layout.width, bayY + stripeH) {
        drawRect(Color(0xFF1A1A1E), Offset(0f, bayY), Size(layout.width, stripeH))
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
    drawRect(Color(0xFF3E404A), Offset(0f, floorY), Size(layout.width, max(1.5f, 2f * scale)))

    // Extra molten lava sheen on the Lava Throne floor
    if (theme == ArenaThemeId.LAVA_THRONE) {
        val pulse = 0.5f + 0.5f * sin(timeMs * 0.005f)
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFF6D00).copy(alpha = 0.35f + 0.25f * pulse), Color(0xFF5D1200))),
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
    val exitEndX = -96f * scale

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
    val bodyColor: Color
    val rearColor: Color
    val beaconColor: Color
    when (type) {
        BayVehicleType.FORKLIFT_RED -> {
            bodyColor = Color(0xFFA4002A); rearColor = Color(0xFF73001D); beaconColor = Color(0xFFFF9800)
        }
        BayVehicleType.ROLLER_CONVEYOR -> {
            drawRollerShuttle(mastX, floorY, lift, cargoW, progressMs, scale, alpha)
            return
        }
        BayVehicleType.LASER_AGV -> {
            drawAgvShuttle(mastX, floorY, lift, cargoW, Color(0xFF1565C0), Color(0xFF00E5FF), scale, alpha)
            return
        }
        BayVehicleType.HEAVY_AGV_YELLOW -> {
            drawAgvShuttle(mastX, floorY, lift, cargoW, Color(0xFFF9A825), Color(0xFFFFE57F), scale, alpha)
            return
        }
        BayVehicleType.KILN_RAIL_CAR -> {
            bodyColor = Color(0xFF5D4037); rearColor = Color(0xFFBF360C); beaconColor = Color(0xFFFF6D00)
        }
        BayVehicleType.MAGMA_CRAWLER -> {
            drawMagmaCrawler(mastX, floorY, lift, cargoW, progressMs, scale, alpha)
            return
        }
    }

    // Standard Forklift / Kiln Car chassis
    val forkY = floorY - 4f * scale - lift
    drawRect(Color(0xFFC8C8C8).copy(alpha = alpha), Offset(mastX - cargoW - 4f * scale, forkY), Size(cargoW + 4f * scale, 4f * scale))
    drawRect(Color(0xFFB0B0B0).copy(alpha = alpha), Offset(mastX - 4f * scale, forkY - 15f * scale), Size(4f * scale, 19f * scale))
    drawRect(Color(0xFF6E6E6E).copy(alpha = alpha), Offset(mastX, floorY - 56f * scale), Size(4f * scale, 52f * scale))

    val fx = mastX + 4f * scale
    val bodyY = floorY - 26f * scale
    drawRoundRect(bodyColor.copy(alpha = alpha), Offset(fx, bodyY), Size(54f * scale, 19f * scale), CornerRadius(4f * scale))
    drawRoundRect(rearColor.copy(alpha = alpha), Offset(fx + 38f * scale, bodyY + 2f * scale), Size(16f * scale, 15f * scale), CornerRadius(5f * scale))
    drawRect(Color(0xFF262626).copy(alpha = alpha), Offset(fx + 2f * scale, bodyY + 12f * scale), Size(50f * scale, 5f * scale))

    val cabTop = floorY - 52f * scale
    path.rewind()
    path.moveTo(fx + 6f * scale, bodyY)
    path.lineTo(fx + 10f * scale, cabTop)
    path.lineTo(fx + 36f * scale, cabTop)
    path.lineTo(fx + 42f * scale, bodyY)
    drawPath(path, Color(0xFF4A4A4A).copy(alpha = alpha), style = Stroke(max(2f, 3f * scale), cap = StrokeCap.Round, join = StrokeJoin.Round))

    val pulse = 0.5f + 0.5f * sin(progressMs * 0.025f)
    val beacon = Offset(fx + 24f * scale, cabTop - 3f * scale)
    drawCircle(beaconColor.copy(alpha = (0.35f + 0.45f * pulse) * alpha), 9f * scale, beacon)
    drawCircle(beaconColor.copy(alpha = alpha), max(2f, 3f * scale), beacon)

    drawSpokedWheel(fx + 10f * scale, floorY, 9f * scale, mastX, scale, alpha)
    drawSpokedWheel(fx + 44f * scale, floorY, 8f * scale, mastX, scale, alpha)
}

private fun DrawScope.drawRollerShuttle(mastX: Float, floorY: Float, lift: Float, cargoW: Float, progressMs: Float, scale: Float, alpha: Float) {
    val bedY = floorY - 12f * scale - lift
    drawRoundRect(Color(0xFF263238).copy(alpha = alpha), Offset(mastX - cargoW - 6f * scale, bedY), Size(cargoW + 46f * scale, 10f * scale), CornerRadius(3f * scale))
    drawRect(Color(0xFF00E5FF).copy(alpha = 0.8f * alpha), Offset(mastX - cargoW, bedY + 2f * scale), Size(cargoW + 34f * scale, 2f * scale))
    var rx = mastX - cargoW
    while (rx <= mastX + 34f * scale) {
        drawSpokedWheel(rx, floorY, 5.5f * scale, mastX + progressMs * 0.02f, scale, alpha)
        rx += 22f * scale
    }
}

private fun DrawScope.drawAgvShuttle(mastX: Float, floorY: Float, lift: Float, cargoW: Float, hullColor: Color, laserColor: Color, scale: Float, alpha: Float) {
    val deckY = floorY - 16f * scale - lift
    val left = mastX - cargoW - 8f * scale
    drawRoundRect(hullColor.copy(alpha = alpha), Offset(left, deckY), Size(cargoW + 58f * scale, 12f * scale), CornerRadius(5f * scale))
    drawRect(Color(0xFF1A1D26).copy(alpha = alpha), Offset(left + 6f * scale, deckY + 4f * scale), Size(cargoW + 46f * scale, 4f * scale))
    // Forward laser scanner cone
    drawLine(laserColor.copy(alpha = 0.65f * alpha), Offset(left, deckY + 6f * scale), Offset(left - 24f * scale, deckY + 6f * scale), 2.5f * scale)
    drawCircle(laserColor.copy(alpha = alpha), 3.5f * scale, Offset(left + 4f * scale, deckY + 6f * scale))
    drawSpokedWheel(left + 16f * scale, floorY, 6f * scale, mastX, scale, alpha)
    drawSpokedWheel(left + cargoW + 42f * scale, floorY, 6f * scale, mastX, scale, alpha)
}

private fun DrawScope.drawMagmaCrawler(mastX: Float, floorY: Float, lift: Float, cargoW: Float, progressMs: Float, scale: Float, alpha: Float) {
    val deckY = floorY - 18f * scale - lift
    val left = mastX - cargoW - 10f * scale
    // Armored obsidian treads + glowing lava heat shield
    drawRoundRect(Color(0xFF1A1412).copy(alpha = alpha), Offset(left, floorY - 14f * scale), Size(cargoW + 64f * scale, 14f * scale), CornerRadius(7f * scale))
    drawRoundRect(Color(0xFF422116).copy(alpha = alpha), Offset(left + 6f * scale, deckY - 6f * scale), Size(cargoW + 50f * scale, 14f * scale), CornerRadius(4f * scale))
    val glow = 0.55f + 0.45f * sin(progressMs * 0.02f)
    drawRect(Color(0xFFFFB300).copy(alpha = glow * alpha), Offset(left + 10f * scale, deckY), Size(cargoW + 42f * scale, 3f * scale))
    drawCircle(Color(0xFFFF5722).copy(alpha = alpha), 4f * scale, Offset(mastX + 26f * scale, deckY - 10f * scale))
    drawSpokedWheel(left + 14f * scale, floorY, 6.5f * scale, mastX, scale, alpha)
    drawSpokedWheel(left + cargoW * 0.5f + 22f * scale, floorY, 6.5f * scale, mastX, scale, alpha)
    drawSpokedWheel(left + cargoW + 50f * scale, floorY, 6.5f * scale, mastX, scale, alpha)
}

private fun DrawScope.drawSpokedWheel(cx: Float, floorY: Float, r: Float, mastX: Float, scale: Float, alpha: Float) {
    val center = Offset(cx, floorY - r)
    drawCircle(Color(0xFF181818).copy(alpha = alpha), r, center)
    drawCircle(Color(0xFF9E9E9E).copy(alpha = alpha), max(1.5f, r * 0.55f), center)
    val rot = -mastX / max(1f, r)
    val spokeR = r * 0.55f
    val col = Color(0xFF333333).copy(alpha = alpha)
    for (off in doubleArrayOf(0.0, PI / 2.0)) {
        val a = rot + off
        val dx = (cos(a) * spokeR).toFloat()
        val dy = (sin(a) * spokeR).toFloat()
        drawLine(col, Offset(center.x - dx, center.y - dy), Offset(center.x + dx, center.y + dy), max(1f, 1.8f * scale))
    }
}
