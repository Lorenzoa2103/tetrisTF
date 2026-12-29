package com.lorenzoa2103.tecnoblocks.advanced.ui.render

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.lorenzoa2103.tecnoblocks.advanced.model.SpawnerId
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

/**
 * Renders the 6 distinct industrial piece-delivery machines above/around the playfield.
 */
fun DrawScope.drawSpawnerMachine(
    spawner: SpawnerId,
    layout: ArenaLayoutMetrics,
    target: Point2D,
    gripOpen: Float,
    isSpawning: Boolean,
    spawnProgress: Float,
    timeMs: Float,
    scratchPath: Path,
) {
    when (spawner) {
        SpawnerId.CLASSIC_ARM -> drawArticulatedArm(
            layout = layout,
            target = target,
            gripOpen = gripOpen,
            primary = Color(0xFFA4002A),
            highlight = Color(0xFFC91843),
            outline = Color(0xFF4A0013),
            jointCore = Color(0xFF9E9E9E),
            laserBeam = false,
            scratchPath = scratchPath,
        )
        SpawnerId.CYBER_TWIN_ARM -> drawArticulatedArm(
            layout = layout,
            target = target,
            gripOpen = gripOpen,
            primary = Color(0xFF455A64),
            highlight = Color(0xFF00E5FF),
            outline = Color(0xFF102027),
            jointCore = Color(0xFF00E5FF),
            laserBeam = true,
            scratchPath = scratchPath,
        )
        SpawnerId.DIGITAL_PRINTER -> drawDigitalPrinter(layout, target, isSpawning, spawnProgress, timeMs)
        SpawnerId.OVERHEAD_CRANE -> drawOverheadCrane(layout, target, gripOpen, isSpawning, goldForged = false)
        SpawnerId.HYDRAULIC_PRESS -> drawHydraulicPress(layout, target, isSpawning, spawnProgress, timeMs)
        SpawnerId.ROYAL_MAGMA_CLAW -> drawOverheadCrane(layout, target, gripOpen, isSpawning, goldForged = true)
    }
}

private fun DrawScope.drawArticulatedArm(
    layout: ArenaLayoutMetrics,
    target: Point2D,
    gripOpen: Float,
    primary: Color,
    highlight: Color,
    outline: Color,
    jointCore: Color,
    laserBeam: Boolean,
    scratchPath: Path,
) {
    val scale = (layout.blockSize / 26f).coerceIn(0.65f, 1.35f)
    val joints = solveTwoJointArm(layout.armBasePoint, target, layout.armUpperLength, layout.armForeLength, layout.armGripperLength)
    val bx = joints.base.x
    val by = joints.base.y

    if (laserBeam) {
        drawLine(
            color = Color(0x5500E5FF),
            start = Offset(joints.hand.x, joints.hand.y),
            end = Offset(joints.hand.x, layout.bayTop),
            strokeWidth = max(1.2f, 2f * scale),
        )
    }

    drawRoundRect(Color(0xFF444444), Offset(bx - 15f * scale, by - 4f * scale), Size(30f * scale, 9f * scale), CornerRadius(3f * scale))
    drawRoundRect(Color(0xFF2E2E2E), Offset(bx - 20f * scale, by + 1f * scale), Size(40f * scale, 8f * scale), CornerRadius(3f * scale))
    drawCircle(Color(0xFF8A8A8A), max(1.5f, 2f * scale), Offset(bx - 14f * scale, by + 5f * scale))
    drawCircle(Color(0xFF8A8A8A), max(1.5f, 2f * scale), Offset(bx + 14f * scale, by + 5f * scale))

    val outW = max(1.2f, 1.8f * scale)
    drawArmLink(joints.base, joints.elbow, 14f * scale, 10f * scale, primary, highlight, outline, outW, scratchPath)
    drawArmLink(joints.elbow, joints.hand, 10f * scale, 6.5f * scale, primary, highlight, outline, outW, scratchPath)

    drawArmJoint(joints.base, 12f * scale, jointCore)
    drawArmJoint(joints.elbow, 9.5f * scale, jointCore)
    drawArmJoint(joints.hand, 6.5f * scale, jointCore)

    val angle = atan2(joints.hand.y - joints.elbow.y, joints.hand.x - joints.elbow.x)
    val spread = 0.35f + 0.55f * gripOpen.coerceIn(0f, 1f)
    val sw = max(2f, 2.8f * scale)
    for (sign in intArrayOf(-1, 1)) {
        val knuckle = Offset(
            joints.hand.x + cos(angle + sign * spread) * 9f * scale,
            joints.hand.y + sin(angle + sign * spread) * 9f * scale,
        )
        val tip = Offset(
            knuckle.x + cos(angle + sign * spread * 0.25f) * 8f * scale,
            knuckle.y + sin(angle + sign * spread * 0.25f) * 8f * scale,
        )
        scratchPath.rewind()
        scratchPath.moveTo(joints.hand.x, joints.hand.y)
        scratchPath.lineTo(knuckle.x, knuckle.y)
        scratchPath.lineTo(tip.x, tip.y)
        drawPath(scratchPath, Color(0xFFD8D8D8), style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

private fun DrawScope.drawArmLink(
    p1: Point2D,
    p2: Point2D,
    w1: Float,
    w2: Float,
    fill: Color,
    highlight: Color,
    outline: Color,
    outlineW: Float,
    path: Path,
) {
    val dx = p2.x - p1.x
    val dy = p2.y - p1.y
    val len = hypot(dx, dy).let { if (it < 0.001f) 1f else it }
    val nx = -dy / len
    val ny = dx / len

    path.rewind()
    path.moveTo(p1.x + nx * w1 / 2f, p1.y + ny * w1 / 2f)
    path.lineTo(p2.x + nx * w2 / 2f, p2.y + ny * w2 / 2f)
    path.lineTo(p2.x - nx * w2 / 2f, p2.y - ny * w2 / 2f)
    path.lineTo(p1.x - nx * w1 / 2f, p1.y - ny * w1 / 2f)
    path.close()
    drawPath(path, fill)
    drawPath(path, outline, style = Stroke(outlineW, join = StrokeJoin.Round))

    path.rewind()
    path.moveTo(p1.x + nx * w1 * 0.28f, p1.y + ny * w1 * 0.28f)
    path.lineTo(p2.x + nx * w2 * 0.28f, p2.y + ny * w2 * 0.28f)
    path.lineTo(p2.x + nx * w2 * 0.04f, p2.y + ny * w2 * 0.04f)
    path.lineTo(p1.x + nx * w1 * 0.04f, p1.y + ny * w1 * 0.04f)
    path.close()
    drawPath(path, highlight)
}

private fun DrawScope.drawArmJoint(point: Point2D, radius: Float, coreColor: Color) {
    val c = Offset(point.x, point.y)
    drawCircle(Color(0xFF383838), radius, c)
    drawCircle(coreColor, max(1.5f, radius * 0.68f), c)
    drawCircle(Color(0xFF222222), max(1f, radius * 0.32f), c)
}

/**
 * TecnoFerrari Digital Ceramic Printer with rotating rollers, CMYK LEDs, and sliding UV head.
 */
private fun DrawScope.drawDigitalPrinter(
    layout: ArenaLayoutMetrics,
    target: Point2D,
    isSpawning: Boolean,
    spawnProgress: Float,
    timeMs: Float,
) {
    val railTop = layout.bannerBottom + 2f * layout.density
    val barH = 16f * layout.density
    val left = layout.gridLeft - 6f * layout.density
    val width = layout.gridWidth + 12f * layout.density

    // Main printer bridge body
    drawRoundRect(
        color = Color(0xFF202A34),
        topLeft = Offset(left, railTop),
        size = Size(width, barH),
        cornerRadius = CornerRadius(4f * layout.density),
    )
    drawRect(Color(0xFF00B8D4), Offset(left + 4f, railTop + barH - 2.5f * layout.density), Size(width - 8f, 2.5f * layout.density))

    // CMYK ink status LEDs on left side
    val ledColors = arrayOf(Color(0xFF00E5FF), Color(0xFFFF4081), Color(0xFFFFEA00), Color(0xFFEEEEEE))
    val ledY = railTop + barH * 0.45f
    for (i in ledColors.indices) {
        val pulse = if (isSpawning) 0.5f + 0.5f * sin(timeMs * 0.03f + i) else 0.7f
        drawCircle(ledColors[i].copy(alpha = pulse), 2.2f * layout.density, Offset(left + (10f + i * 7f) * layout.density, ledY))
    }

    // Motorized rotating output rollers feeding pieces into the grid
    val rollerR = 4.2f * layout.density
    val rollerY = railTop + barH + 1f * layout.density
    val rollerCount = 6
    val spinRate = if (isSpawning) timeMs * 0.018f else timeMs * 0.002f
    for (i in 0 until rollerCount) {
        val rx = left + (width / (rollerCount + 1)) * (i + 1)
        drawCircle(Color(0xFF546E7A), rollerR, Offset(rx, rollerY))
        drawCircle(Color(0xFFB0BEC5), rollerR * 0.48f, Offset(rx, rollerY))
        val dx = (cos(spinRate) * rollerR * 0.75f)
        val dy = (sin(spinRate) * rollerR * 0.75f)
        drawLine(Color(0xFF263238), Offset(rx - dx, rollerY - dy), Offset(rx + dx, rollerY + dy), 1.4f)
    }

    // Active inkjet printhead sliding across the roller bridge
    val headX = if (isSpawning) target.x.coerceIn(left + 16f, left + width - 16f) else {
        left + width * (0.5f + 0.36f * sin(timeMs * 0.0025f))
    }
    drawRoundRect(
        color = Color(0xFF37474F),
        topLeft = Offset(headX - 10f * layout.density, railTop - 2f * layout.density),
        size = Size(20f * layout.density, barH + 4f * layout.density),
        cornerRadius = CornerRadius(3f * layout.density),
    )
    if (isSpawning && spawnProgress in 0.12f..0.88f) {
        drawRect(
            color = Color(0x6600E5FF),
            topLeft = Offset(headX - 7f * layout.density, rollerY + rollerR),
            size = Size(14f * layout.density, (layout.gridTop + layout.blockSize * 2f - rollerY).coerceAtLeast(8f)),
        )
    }
}

/**
 * Factory Overhead Bridge Crane (carroponte) — also styled as Royal Magma & Gold for the mythic reward.
 */
private fun DrawScope.drawOverheadCrane(
    layout: ArenaLayoutMetrics,
    target: Point2D,
    gripOpen: Float,
    isSpawning: Boolean,
    goldForged: Boolean,
) {
    val d = layout.density
    val girderTop = layout.bannerBottom + 1f * d
    val girderH = 12f * d
    val left = layout.gridLeft - 8f * d
    val width = layout.gridWidth + 16f * d

    val girderColor = if (goldForged) Color(0xFF1F1614) else Color(0xFFE0A800)
    val trussColor = if (goldForged) Color(0xFFFFB300) else Color(0xFF262626)
    val trolleyColor = if (goldForged) Color(0xFF8C1D00) else Color(0xFF37474F)
    val cableColor = if (goldForged) Color(0xFFFF8F00) else Color(0xFFB0BEC5)

    // Horizontal I-beam bridge girder
    drawRect(girderColor, Offset(left, girderTop), Size(width, girderH))
    drawRect(trussColor, Offset(left, girderTop), Size(width, 2.5f * d))
    drawRect(trussColor, Offset(left, girderTop + girderH - 2.5f * d), Size(width, 2.5f * d))

    // Truss diagonal struts
    val step = 18f * d
    var x = left + 4f * d
    while (x + step < left + width) {
        drawLine(trussColor, Offset(x, girderTop + girderH - 2f * d), Offset(x + step * 0.5f, girderTop + 2f * d), 1.6f * d)
        drawLine(trussColor, Offset(x + step * 0.5f, girderTop + 2f * d), Offset(x + step, girderTop + girderH - 2f * d), 1.6f * d)
        x += step
    }

    // Sliding trolley + cables + electromagnet/magma claw
    val trolleyX = target.x.coerceIn(left + 18f * d, left + width - 18f * d)
    drawRoundRect(trolleyColor, Offset(trolleyX - 16f * d, girderTop - 2f * d), Size(32f * d, girderH + 5f * d), CornerRadius(3f * d))
    drawCircle(if (goldForged) Color(0xFFFFD54F) else Color(0xFFFF9800), 3.2f * d, Offset(trolleyX, girderTop + girderH * 0.5f))

    val hookY = if (isSpawning) {
        target.y.coerceIn(girderTop + girderH + 8f * d, layout.gridTop + layout.blockSize * 2.5f)
    } else {
        girderTop + girderH + 10f * d
    }

    // Dual steel cables / glowing chains
    val cOff = 6f * d
    drawLine(cableColor, Offset(trolleyX - cOff, girderTop + girderH), Offset(trolleyX - cOff, hookY - 4f * d), 2f * d)
    drawLine(cableColor, Offset(trolleyX + cOff, girderTop + girderH), Offset(trolleyX + cOff, hookY - 4f * d), 2f * d)

    // Hook / electromagnet / golden claw
    val clawSpread = (6f + 6f * gripOpen.coerceIn(0f, 1f)) * d
    drawRoundRect(
        color = if (goldForged) Color(0xFFFFB300) else Color(0xFF455A64),
        topLeft = Offset(trolleyX - 10f * d, hookY - 6f * d),
        size = Size(20f * d, 7f * d),
        cornerRadius = CornerRadius(2f * d),
    )
    drawLine(if (goldForged) Color(0xFFFFE082) else Color(0xFFD8D8D8), Offset(trolleyX - 7f * d, hookY), Offset(trolleyX - clawSpread, hookY + 9f * d), 2.5f * d, cap = StrokeCap.Round)
    drawLine(if (goldForged) Color(0xFFFFE082) else Color(0xFFD8D8D8), Offset(trolleyX + 7f * d, hookY), Offset(trolleyX + clawSpread, hookY + 9f * d), 2.5f * d, cap = StrokeCap.Round)
}

/**
 * Heavy Armored Hydraulic Steam Press delivering blocks straight down with twin vent nozzles.
 */
private fun DrawScope.drawHydraulicPress(
    layout: ArenaLayoutMetrics,
    target: Point2D,
    isSpawning: Boolean,
    spawnProgress: Float,
    timeMs: Float,
) {
    val d = layout.density
    val top = layout.bannerBottom + 1f * d
    val px = if (isSpawning) target.x.coerceIn(layout.gridLeft + 24f * d, layout.gridLeft + layout.gridWidth - 24f * d) else layout.gridLeft + layout.gridWidth * 0.5f
    val strokeDown = if (isSpawning) {
        sin(spawnProgress * PI.toFloat()).coerceIn(0f, 1f) * 20f * d
    } else {
        sin(timeMs * 0.002f) * 2f * d + 2f * d
    }

    // Overhead support beam
    drawRect(Color(0xFF2E2220), Offset(layout.gridLeft - 6f * d, top), Size(layout.gridWidth + 12f * d, 8f * d))
    // Hydraulic cylinder rod
    drawRect(Color(0xFF9E9E9E), Offset(px - 6f * d, top + 6f * d), Size(12f * d, 10f * d + strokeDown))
    // Heavy press head + safety warning stripes
    val headTop = top + 14f * d + strokeDown
    drawRoundRect(Color(0xFF42312D), Offset(px - 26f * d, headTop), Size(52f * d, 10f * d), CornerRadius(3f * d))
    drawRect(Color(0xFFFF6D00), Offset(px - 22f * d, headTop + 6f * d), Size(44f * d, 2.5f * d))
    // Side steam nozzles
    drawCircle(Color(0xFF6E5C57), 3f * d, Offset(px - 27f * d, headTop + 5f * d))
    drawCircle(Color(0xFF6E5C57), 3f * d, Offset(px + 27f * d, headTop + 5f * d))
}
