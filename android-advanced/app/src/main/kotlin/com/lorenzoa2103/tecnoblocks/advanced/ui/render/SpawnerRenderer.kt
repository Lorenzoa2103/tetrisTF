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
import androidx.compose.ui.graphics.lerp
import com.lorenzoa2103.tecnoblocks.advanced.model.SpawnerId
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

/**
 * Upgraded realistic industrial piece-delivery machines:
 * - Articulated arms with telescoping chrome hydraulic pistons, hoses, bolted rotary turret, 3D shaded links
 * - Digital Ceramic Printer (VivaJet) with smoked viewing window, CMYK ink tanks, UV curing lamp, gears & rollers
 * - Overhead Bridge Crane (carroponte) with lattice truss, catwalk rail, dynamic festoon cables, hoist drum & sway hook
 * - Hydraulic Steam Press with 4 chrome columns, analog pressure gauge needle, dust bellows & brass steam valves
 * - Royal Magma Claw with obsidian/gold imperial arch, crown crest, pulsing runes, link chains & golden talon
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
        SpawnerId.CLASSIC_ARM -> drawArticulatedArmV2(
            layout = layout,
            target = target,
            gripOpen = gripOpen,
            primary = Color(0xFFB3002E),
            highlight = Color(0xFFE53961),
            shadow = Color(0xFF5C0017),
            jointCore = Color(0xFFB0BEC5),
            laserBeam = false,
            scratchPath = scratchPath,
            timeMs = timeMs,
        )
        SpawnerId.CYBER_TWIN_ARM -> drawArticulatedArmV2(
            layout = layout,
            target = target,
            gripOpen = gripOpen,
            primary = Color(0xFF3E5261),
            highlight = Color(0xFF00E5FF),
            shadow = Color(0xFF152029),
            jointCore = Color(0xFF00E5FF),
            laserBeam = true,
            scratchPath = scratchPath,
            timeMs = timeMs,
        )
        SpawnerId.DIGITAL_PRINTER -> drawDigitalPrinterV2(layout, target, isSpawning, spawnProgress, timeMs, scratchPath)
        SpawnerId.OVERHEAD_CRANE -> drawOverheadCraneV2(layout, target, gripOpen, isSpawning, timeMs, goldForged = false, scratchPath = scratchPath)
        SpawnerId.HYDRAULIC_PRESS -> drawHydraulicPressV2(layout, target, isSpawning, spawnProgress, timeMs, scratchPath)
        SpawnerId.ROYAL_MAGMA_CLAW -> drawOverheadCraneV2(layout, target, gripOpen, isSpawning, timeMs, goldForged = true, scratchPath = scratchPath)
    }
}

private fun DrawScope.drawArticulatedArmV2(
    layout: ArenaLayoutMetrics,
    target: Point2D,
    gripOpen: Float,
    primary: Color,
    highlight: Color,
    shadow: Color,
    jointCore: Color,
    laserBeam: Boolean,
    scratchPath: Path,
    timeMs: Float,
) {
    val scale = (layout.blockSize / 26f).coerceIn(0.65f, 1.35f)
    val joints = solveTwoJointArm(layout.armBasePoint, target, layout.armUpperLength, layout.armForeLength, layout.armGripperLength)
    val bx = joints.base.x
    val by = joints.base.y

    if (laserBeam) {
        val pulse = 0.45f + 0.35f * sin(timeMs * 0.015f)
        drawLine(Color(0xFF00E5FF).copy(alpha = pulse * 0.45f), Offset(joints.hand.x, joints.hand.y), Offset(joints.hand.x, layout.bayTop), max(2.5f, 4f * scale))
        drawLine(Color(0xFFE0F7FA).copy(alpha = pulse), Offset(joints.hand.x, joints.hand.y), Offset(joints.hand.x, layout.bayTop), max(1f, 1.3f * scale))
        // Target reticle at grid top
        val rx = joints.hand.x
        val ry = layout.gridTop + layout.blockSize * 0.5f
        drawCircle(Color(0xFF00E5FF).copy(alpha = pulse * 0.8f), 7f * scale, Offset(rx, ry), style = Stroke(1.4f * scale))
    }

    // Bolted rotary turret pedestal
    drawRoundRect(Color(0xFF1F242B), Offset(bx - 24f * scale, by + 2f * scale), Size(48f * scale, 9f * scale), CornerRadius(3f * scale))
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF606A78), Color(0xFF313740)), by - 8f * scale, by + 4f * scale),
        topLeft = Offset(bx - 18f * scale, by - 8f * scale),
        size = Size(36f * scale, 12f * scale),
        cornerRadius = CornerRadius(4f * scale),
    )
    // Hazard warning stripe on turret
    drawRect(if (laserBeam) Color(0xFF00E5FF) else Color(0xFFFFB300), Offset(bx - 13f * scale, by - 1f * scale), Size(26f * scale, 2.5f * scale))
    for (ox in floatArrayOf(-18f, -10f, 10f, 18f)) {
        drawCircle(Color(0xFFB0BEC5), max(1.3f, 1.8f * scale), Offset(bx + ox * scale, by + 6.5f * scale))
    }

    // Telescoping chrome hydraulic piston spanning shoulder-side to mid-forearm
    val pAnchorA = Offset(
        joints.base.x + (joints.elbow.x - joints.base.x) * 0.38f + 5f * scale,
        joints.base.y + (joints.elbow.y - joints.base.y) * 0.38f + 4f * scale,
    )
    val pAnchorB = Offset(
        joints.elbow.x + (joints.hand.x - joints.elbow.x) * 0.34f,
        joints.elbow.y + (joints.hand.y - joints.elbow.y) * 0.34f,
    )
    val pMid = Offset((pAnchorA.x + pAnchorB.x) * 0.55f, (pAnchorA.y + pAnchorB.y) * 0.55f)
    drawLine(Color(0xFF263238), pAnchorA, pMid, max(3.5f, 5.8f * scale), cap = StrokeCap.Round)
    drawLine(Color(0xFFCFD8DC), pMid, pAnchorB, max(2f, 3.0f * scale), cap = StrokeCap.Round)

    // Flexible curved hydraulic hose
    val ctrlX = joints.elbow.x - 12f * scale
    val ctrlY = joints.elbow.y - 16f * scale
    scratchPath.rewind()
    scratchPath.moveTo(joints.base.x, joints.base.y - 2f * scale)
    scratchPath.quadraticTo(ctrlX, ctrlY, joints.hand.x, joints.hand.y - 2f * scale)
    drawPath(scratchPath, Color(0xFF15181C), style = Stroke(max(1.8f, 2.5f * scale), cap = StrokeCap.Round))

    // 3D cylindrically shaded arm links
    val outW = max(1.2f, 1.9f * scale)
    drawArmLink3D(joints.base, joints.elbow, 16f * scale, 11.5f * scale, primary, highlight, shadow, outW, scratchPath)
    drawArmLink3D(joints.elbow, joints.hand, 11.5f * scale, 7.5f * scale, primary, highlight, shadow, outW, scratchPath)

    // Mechanical joints + servo housing
    drawArmJointV2(joints.base, 13f * scale, jointCore)
    drawArmJointV2(joints.elbow, 10f * scale, jointCore)
    drawArmJointV2(joints.hand, 7.2f * scale, jointCore)

    // Articulated spring gripper fingers
    val angle = atan2(joints.hand.y - joints.elbow.y, joints.hand.x - joints.elbow.x)
    val spread = 0.34f + 0.56f * gripOpen.coerceIn(0f, 1f)
    val sw = max(2.2f, 3.1f * scale)
    for (sign in intArrayOf(-1, 1)) {
        val knuckle = Offset(
            joints.hand.x + cos(angle + sign * spread) * 9.5f * scale,
            joints.hand.y + sin(angle + sign * spread) * 9.5f * scale,
        )
        val tip = Offset(
            knuckle.x + cos(angle + sign * spread * 0.22f) * 8.5f * scale,
            knuckle.y + sin(angle + sign * spread * 0.22f) * 8.5f * scale,
        )
        scratchPath.rewind()
        scratchPath.moveTo(joints.hand.x, joints.hand.y)
        scratchPath.lineTo(knuckle.x, knuckle.y)
        scratchPath.lineTo(tip.x, tip.y)
        drawPath(scratchPath, Color(0xFF263238), style = Stroke(sw + 1.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(scratchPath, Color(0xFFECEFF1), style = Stroke(sw * 0.72f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

private fun DrawScope.drawArmLink3D(
    p1: Point2D,
    p2: Point2D,
    w1: Float,
    w2: Float,
    fill: Color,
    highlight: Color,
    shadow: Color,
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

    // Bottom shadow strip for cylindrical curvature
    path.rewind()
    path.moveTo(p1.x - nx * w1 * 0.08f, p1.y - ny * w1 * 0.08f)
    path.lineTo(p2.x - nx * w2 * 0.08f, p2.y - ny * w2 * 0.08f)
    path.lineTo(p2.x - nx * w2 / 2f, p2.y - ny * w2 / 2f)
    path.lineTo(p1.x - nx * w1 / 2f, p1.y - ny * w1 / 2f)
    path.close()
    drawPath(path, lerp(fill, shadow, 0.55f))

    // Bright top metallic highlight strip
    path.rewind()
    path.moveTo(p1.x + nx * w1 * 0.36f, p1.y + ny * w1 * 0.36f)
    path.lineTo(p2.x + nx * w2 * 0.36f, p2.y + ny * w2 * 0.36f)
    path.lineTo(p2.x + nx * w2 * 0.08f, p2.y + ny * w2 * 0.08f)
    path.lineTo(p1.x + nx * w1 * 0.08f, p1.y + ny * w1 * 0.08f)
    path.close()
    drawPath(path, highlight.copy(alpha = 0.85f))

    // Crisp outline
    path.rewind()
    path.moveTo(p1.x + nx * w1 / 2f, p1.y + ny * w1 / 2f)
    path.lineTo(p2.x + nx * w2 / 2f, p2.y + ny * w2 / 2f)
    path.lineTo(p2.x - nx * w2 / 2f, p2.y - ny * w2 / 2f)
    path.lineTo(p1.x - nx * w1 / 2f, p1.y - ny * w1 / 2f)
    path.close()
    drawPath(path, shadow, style = Stroke(outlineW, join = StrokeJoin.Round))
}

private fun DrawScope.drawArmJointV2(point: Point2D, radius: Float, coreColor: Color) {
    val c = Offset(point.x, point.y)
    drawCircle(Color(0xFF1A1F26), radius + 1.2f, c)
    drawCircle(Color(0xFF45505E), radius, c)
    drawCircle(coreColor, max(1.8f, radius * 0.64f), c)
    drawCircle(Color(0xFF1A1F26), max(1f, radius * 0.30f), c)
    drawCircle(Color.White.copy(alpha = 0.45f), max(1f, radius * 0.16f), Offset(c.x - radius * 0.25f, c.y - radius * 0.25f))
}

/**
 * VivaJet-inspired Digital Ceramic Printer with smoked panoramic window, 4 CMYK ink reservoirs,
 * toothed belt carriage, UV curing lamp cone, and 8 shaded rollers with rotating side gears.
 */
private fun DrawScope.drawDigitalPrinterV2(
    layout: ArenaLayoutMetrics,
    target: Point2D,
    isSpawning: Boolean,
    spawnProgress: Float,
    timeMs: Float,
    scratchPath: Path,
) {
    val d = layout.density
    val top = layout.bannerBottom + 1f * d
    val bodyH = 19f * d
    val left = layout.gridLeft - 8f * d
    val width = layout.gridWidth + 16f * d

    // Outer sculpted printer housing
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF394B5C), Color(0xFF1C2630)), top, top + bodyH),
        topLeft = Offset(left, top),
        size = Size(width, bodyH),
        cornerRadius = CornerRadius(5f * d),
    )
    drawRoundRect(Color(0xFF0E141A), Offset(left, top), Size(width, bodyH), CornerRadius(5f * d), style = Stroke(1.6f * d))

    // Smoked glass panoramic viewing window + chrome guide rail
    val winL = left + 36f * d
    val winW = (width - 44f * d).coerceAtLeast(30f * d)
    drawRoundRect(Color(0xFF0C1721), Offset(winL, top + 3.5f * d), Size(winW, 9.5f * d), CornerRadius(2.5f * d))
    drawLine(Color(0xFF90A4AE), Offset(winL + 2f * d, top + 8f * d), Offset(winL + winW - 2f * d, top + 8f * d), 1.8f * d)
    // Glass diagonal reflection
    drawLine(Color.White.copy(alpha = 0.22f), Offset(winL + 8f * d, top + 12f * d), Offset(winL + 20f * d, top + 4f * d), 2f * d)

    // 4 transparent CMYK ink tanks on left with pulsing liquid level
    val inkCols = arrayOf(Color(0xFF00E5FF), Color(0xFFFF4081), Color(0xFFFFEA00), Color(0xFFECEFF1))
    for (i in inkCols.indices) {
        val tx = left + (6f + i * 7f) * d
        val ty = top + 3f * d
        drawRoundRect(Color(0xFF0A1015), Offset(tx, ty), Size(5f * d, 11f * d), CornerRadius(1.2f * d))
        val level = (0.55f + 0.35f * sin(timeMs * 0.002f + i * 1.1f)).coerceIn(0.25f, 0.92f)
        val lh = 9f * d * level
        drawRect(inkCols[i], Offset(tx + 0.8f * d, ty + 10f * d - lh), Size(3.4f * d, lh))
    }

    // Bottom UV LED trim strip
    drawRect(Color(0xFF00E5FF), Offset(left + 5f * d, top + bodyH - 2.6f * d), Size(width - 10f * d, 2.2f * d))

    // 8 metallic rollers + spinning gear crossbars
    val rollerR = 4.0f * d
    val rollerY = top + bodyH + 1.5f * d
    val spin = if (isSpawning) timeMs * 0.022f else timeMs * 0.0028f
    for (i in 0 until 8) {
        val rx = left + (width / 9f) * (i + 1)
        drawCircle(Color(0xFF263238), rollerR + 0.8f, Offset(rx, rollerY))
        drawCircle(Color(0xFF607D8B), rollerR, Offset(rx, rollerY))
        drawCircle(Color(0xFFCFD8DC), rollerR * 0.45f, Offset(rx, rollerY))
        val dx = cos(spin + i * 0.4f) * rollerR * 0.78f
        val dy = sin(spin + i * 0.4f) * rollerR * 0.78f
        drawLine(Color(0xFF1C2630), Offset(rx - dx, rollerY - dy), Offset(rx + dx, rollerY + dy), 1.4f)
    }

    // Sliding inkjet printhead carriage + volumetric UV curing light cone
    val headX = if (isSpawning) {
        target.x.coerceIn(winL + 14f * d, winL + winW - 14f * d)
    } else {
        winL + winW * (0.5f + 0.36f * sin(timeMs * 0.0024f))
    }
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF78909C), Color(0xFF37474F)), top, top + bodyH + 2f * d),
        topLeft = Offset(headX - 11f * d, top - 2f * d),
        size = Size(22f * d, bodyH + 4f * d),
        cornerRadius = CornerRadius(3f * d),
    )
    drawRect(Color(0xFF00E5FF), Offset(headX - 7f * d, top + bodyH), Size(14f * d, 2.5f * d))
    if (isSpawning && spawnProgress in 0.08f..0.90f) {
        scratchPath.rewind()
        scratchPath.moveTo(headX - 8f * d, rollerY + rollerR * 0.6f)
        scratchPath.lineTo(headX + 8f * d, rollerY + rollerR * 0.6f)
        scratchPath.lineTo(headX + 20f * d, layout.gridTop + layout.blockSize * 2.1f)
        scratchPath.lineTo(headX - 20f * d, layout.gridTop + layout.blockSize * 2.1f)
        scratchPath.close()
        drawPath(
            scratchPath,
            Brush.verticalGradient(
                listOf(Color(0x7000E5FF), Color(0x1200E5FF), Color.Transparent),
                startY = rollerY, endY = layout.gridTop + layout.blockSize * 2.1f,
            ),
        )
    }
}

/**
 * Factory Overhead Bridge Crane (carroponte) with lattice truss, maintenance catwalk,
 * dynamic draped festoon power cable, hoist drum, damped pendulum sway, and hazard hook block.
 * Also renders the forged obsidian/gold Royal Magma Claw when [goldForged] is true.
 */
private fun DrawScope.drawOverheadCraneV2(
    layout: ArenaLayoutMetrics,
    target: Point2D,
    gripOpen: Float,
    isSpawning: Boolean,
    timeMs: Float,
    goldForged: Boolean,
    scratchPath: Path,
) {
    val d = layout.density
    val girderTop = layout.bannerBottom + 2f * d
    val girderH = 14f * d
    val left = layout.gridLeft - 10f * d
    val width = layout.gridWidth + 20f * d

    val beamTop = if (goldForged) Color(0xFF3E2723) else Color(0xFFFFCA28)
    val beamBot = if (goldForged) Color(0xFF1A0F0D) else Color(0xFFC78F00)
    val trussCol = if (goldForged) Color(0xFFFFB300) else Color(0xFF212121)
    val trolleyCol = if (goldForged) Color(0xFF8C1D00) else Color(0xFF37474F)
    val cableCol = if (goldForged) Color(0xFFFFAB00) else Color(0xFFCFD8DC)

    // Maintenance handrail above girder
    drawLine(trussCol.copy(alpha = 0.7f), Offset(left + 4f * d, girderTop - 3f * d), Offset(left + width - 4f * d, girderTop - 3f * d), 1.3f * d)
    var rx = left + 8f * d
    while (rx < left + width - 6f * d) {
        drawLine(trussCol.copy(alpha = 0.6f), Offset(rx, girderTop - 3f * d), Offset(rx, girderTop), 1.2f * d)
        rx += 22f * d
    }

    // End wall mounting trucks
    drawRoundRect(Color(0xFF263238), Offset(left - 2f * d, girderTop - 2f * d), Size(10f * d, girderH + 6f * d), CornerRadius(2f * d))
    drawRoundRect(Color(0xFF263238), Offset(left + width - 8f * d, girderTop - 2f * d), Size(10f * d, girderH + 6f * d), CornerRadius(2f * d))

    // Shaded double lattice girder
    drawRect(Brush.verticalGradient(listOf(beamTop, beamBot), girderTop, girderTop + girderH), Offset(left, girderTop), Size(width, girderH))
    drawRect(trussCol, Offset(left, girderTop), Size(width, 2.5f * d))
    drawRect(trussCol, Offset(left, girderTop + girderH - 2.5f * d), Size(width, 2.5f * d))
    val step = 18f * d
    var x = left + 6f * d
    while (x + step < left + width - 4f * d) {
        drawLine(trussCol, Offset(x, girderTop + girderH - 2f * d), Offset(x + step * 0.5f, girderTop + 2f * d), 1.7f * d)
        drawLine(trussCol, Offset(x + step * 0.5f, girderTop + 2f * d), Offset(x + step, girderTop + girderH - 2f * d), 1.7f * d)
        x += step
    }

    // Center golden crown crest for Royal Magma Claw
    if (goldForged) {
        val cx = left + width / 2f
        val cy = girderTop + girderH * 0.5f
        scratchPath.rewind()
        scratchPath.moveTo(cx - 10f * d, cy + 4f * d)
        scratchPath.lineTo(cx - 8f * d, cy - 5f * d)
        scratchPath.lineTo(cx - 3f * d, cy)
        scratchPath.lineTo(cx, cy - 7f * d)
        scratchPath.lineTo(cx + 3f * d, cy)
        scratchPath.lineTo(cx + 8f * d, cy - 5f * d)
        scratchPath.lineTo(cx + 10f * d, cy + 4f * d)
        scratchPath.close()
        drawPath(scratchPath, Color(0xFFFFD54F))
    }

    // Dynamic draped festoon power cable looping from left rail to trolley
    val trolleyX = target.x.coerceIn(left + 22f * d, left + width - 22f * d)
    val festoonSpan = (trolleyX - (left + 12f * d)).coerceAtLeast(18f * d)
    val loops = 4
    val segW = festoonSpan / loops
    scratchPath.rewind()
    val cableY = girderTop + girderH + 1f * d
    scratchPath.moveTo(left + 12f * d, cableY)
    for (i in 0 until loops) {
        val sx = left + 12f * d + i * segW
        val sag = (7f + (1f - festoonSpan / width) * 6f) * d
        scratchPath.quadraticTo(sx + segW * 0.5f, cableY + sag, sx + segW, cableY)
    }
    drawPath(scratchPath, if (goldForged) Color(0xFFFF6D00) else Color(0xFF15191F), style = Stroke(1.9f * d))

    // Sliding trolley + hoist drum
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(lerp(trolleyCol, Color.White, 0.25f), trolleyCol), girderTop - 3f * d, girderTop + girderH + 4f * d),
        topLeft = Offset(trolleyX - 18f * d, girderTop - 3f * d),
        size = Size(36f * d, girderH + 6f * d),
        cornerRadius = CornerRadius(3f * d),
    )
    drawCircle(Color(0xFF111418), 4.5f * d, Offset(trolleyX - 10f * d, girderTop + girderH))
    drawCircle(Color(0xFF111418), 4.5f * d, Offset(trolleyX + 10f * d, girderTop + girderH))
    val beaconCol = if (goldForged) Color(0xFFFFD54F) else Color(0xFFFF9800)
    val pulse = 0.55f + 0.45f * sin(timeMs * 0.02f)
    drawCircle(beaconCol.copy(alpha = pulse), 3.6f * d, Offset(trolleyX, girderTop + girderH * 0.48f))

    // Slight damped pendulum sway on hook block
    val sway = if (isSpawning) sin(timeMs * 0.015f) * 2.5f * d else sin(timeMs * 0.004f) * 1.2f * d
    val hookX = trolleyX + sway
    val hookY = if (isSpawning) {
        target.y.coerceIn(girderTop + girderH + 10f * d, layout.gridTop + layout.blockSize * 2.5f)
    } else {
        girderTop + girderH + 12f * d
    }

    // Dual cables or glowing forged chain links
    val cOff = 6.5f * d
    if (goldForged) {
        var ly = girderTop + girderH + 2f * d
        while (ly < hookY - 4f * d) {
            drawOval(cableCol, Offset(trolleyX - cOff - 2f * d, ly), Size(4f * d, 5.5f * d), style = Stroke(1.6f * d))
            drawOval(cableCol, Offset(trolleyX + cOff - 2f * d, ly), Size(4f * d, 5.5f * d), style = Stroke(1.6f * d))
            ly += 5f * d
        }
    } else {
        drawLine(cableCol, Offset(trolleyX - cOff, girderTop + girderH), Offset(hookX - cOff, hookY - 5f * d), 2.1f * d)
        drawLine(cableCol, Offset(trolleyX + cOff, girderTop + girderH), Offset(hookX + cOff, hookY - 5f * d), 2.1f * d)
    }

    // Sheave hook block with hazard stripes + articulated talons/claws
    drawRoundRect(
        color = if (goldForged) Color(0xFFFFB300) else Color(0xFFFFB300),
        topLeft = Offset(hookX - 11f * d, hookY - 7f * d),
        size = Size(22f * d, 8f * d),
        cornerRadius = CornerRadius(2f * d),
    )
    drawRect(Color(0xFF1A1A1A), Offset(hookX - 6f * d, hookY - 6f * d), Size(4f * d, 6f * d))
    drawRect(Color(0xFF1A1A1A), Offset(hookX + 2f * d, hookY - 6f * d), Size(4f * d, 6f * d))

    val clawSpread = (6.5f + 6.5f * gripOpen.coerceIn(0f, 1f)) * d
    val clawCol = if (goldForged) Color(0xFFFFE082) else Color(0xFFECEFF1)
    drawLine(clawCol, Offset(hookX - 7f * d, hookY + 1f * d), Offset(hookX - clawSpread, hookY + 10f * d), 2.8f * d, cap = StrokeCap.Round)
    drawLine(clawCol, Offset(hookX + 7f * d, hookY + 1f * d), Offset(hookX + clawSpread, hookY + 10f * d), 2.8f * d, cap = StrokeCap.Round)
    if (goldForged) {
        drawCircle(Color(0xFFFF5722).copy(alpha = 0.7f * pulse), 4f * d, Offset(hookX, hookY + 2f * d))
    }
}

/**
 * Heavy Armored Hydraulic Steam Press with 4 chrome guide columns, analog pressure gauge needle,
 * dust bellows, stamped die plate, and brass steam exhaust valves.
 */
private fun DrawScope.drawHydraulicPressV2(
    layout: ArenaLayoutMetrics,
    target: Point2D,
    isSpawning: Boolean,
    spawnProgress: Float,
    timeMs: Float,
    scratchPath: Path,
) {
    val d = layout.density
    val top = layout.bannerBottom + 1f * d
    val px = if (isSpawning) {
        target.x.coerceIn(layout.gridLeft + 30f * d, layout.gridLeft + layout.gridWidth - 30f * d)
    } else {
        layout.gridLeft + layout.gridWidth * 0.5f
    }
    val strokeWave = if (isSpawning) sin(spawnProgress * PI.toFloat()).coerceIn(0f, 1f) else 0.08f
    val strokeDown = strokeWave * 21f * d

    // Overhead beam & oil tank
    drawRect(Color(0xFF281C19), Offset(layout.gridLeft - 8f * d, top), Size(layout.gridWidth + 16f * d, 9f * d))
    drawRoundRect(Color(0xFF3E2C27), Offset(px - 22f * d, top - 1f * d), Size(44f * d, 11f * d), CornerRadius(3f * d))

    // Chrome guide columns
    for (ox in floatArrayOf(-20f, 20f)) {
        drawRect(Color(0xFFB0BEC5), Offset(px + ox * d - 2f * d, top + 8f * d), Size(4f * d, 16f * d + strokeDown))
    }
    // Accordion rubber bellows around main piston
    val bHeight = (14f * d + strokeDown)
    val pleats = 5
    scratchPath.rewind()
    for (i in 0..pleats) {
        val py = top + 8f * d + (bHeight * i) / pleats
        val offset = if (i % 2 == 0) 7.5f * d else 5.5f * d
        if (i == 0) scratchPath.moveTo(px - offset, py) else scratchPath.lineTo(px - offset, py)
    }
    drawPath(scratchPath, Color(0xFF1F1D1C), style = Stroke(2.2f * d))
    drawRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFF78909C), Color(0xFFECEFF1), Color(0xFF546E7A)), px - 6f * d, px + 6f * d),
        topLeft = Offset(px - 5.5f * d, top + 7f * d),
        size = Size(11f * d, bHeight),
    )

    // Heavy armored press head with hazard chevrons
    val headTop = top + 14f * d + strokeDown
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF5A403A), Color(0xFF2B1E1B)), headTop, headTop + 12f * d),
        topLeft = Offset(px - 29f * d, headTop),
        size = Size(58f * d, 12f * d),
        cornerRadius = CornerRadius(3.5f * d),
    )
    drawRect(Color(0xFFFF6D00), Offset(px - 24f * d, headTop + 7.5f * d), Size(48f * d, 2.5f * d))
    // Twin brass steam valves
    drawCircle(Color(0xFFD4A017), 3.6f * d, Offset(px - 30f * d, headTop + 6f * d))
    drawCircle(Color(0xFFD4A017), 3.6f * d, Offset(px + 30f * d, headTop + 6f * d))

    // Analog circular pressure gauge on top beam right side
    val gx = layout.gridLeft + layout.gridWidth - 14f * d
    val gy = top + 4.5f * d
    val gr = 7f * d
    drawCircle(Color(0xFFCFD8DC), gr + 1.2f * d, Offset(gx, gy))
    drawCircle(Color(0xFF15191F), gr, Offset(gx, gy))
    // Red danger arc indicator
    drawArc(Color(0xFFFF3D00), -35f, 55f, false, Offset(gx - gr * 0.72f, gy - gr * 0.72f), Size(gr * 1.44f, gr * 1.44f), style = Stroke(1.8f * d))
    // Needle ticking into red zone during press stroke
    val needleAngle = (-140.0 + strokeWave * 165.0 + sin(timeMs * 0.01f) * 4.0) * PI / 180.0
    drawLine(
        color = Color(0xFFFF5252),
        start = Offset(gx, gy),
        end = Offset(gx + (cos(needleAngle) * gr * 0.75f).toFloat(), gy + (sin(needleAngle) * gr * 0.75f).toFloat()),
        strokeWidth = 1.6f * d,
        cap = StrokeCap.Round,
    )
}
