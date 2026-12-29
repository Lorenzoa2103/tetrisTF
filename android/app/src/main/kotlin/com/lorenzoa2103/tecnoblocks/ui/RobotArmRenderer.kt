package com.lorenzoa2103.tecnoblocks.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

data class ArmJoints(
    val base: Point2D,
    val elbow: Point2D,
    val hand: Point2D,
)

data class ArmPose(
    val target: Point2D,
    val gripOpen: Float,
)

/**
 * Pure two-joint analytical inverse kinematics solver ported from src/game_view.py.
 * Always clamps reach so coordinates remain finite (no NaN) for any target.
 */
fun solveTwoJointArm(
    base: Point2D,
    target: Point2D,
    upperLength: Float,
    foreLength: Float,
    gripperLength: Float,
): ArmJoints {
    val safeUpper = upperLength.coerceAtLeast(1f)
    val safeFore = foreLength.coerceAtLeast(1f)
    val dx = target.x - base.x
    val dy = target.y - base.y

    val rawDistance = hypot(dx.toDouble(), dy.toDouble()).let { if (it < 0.001) 0.001 else it }
    val maxReach = max(0.01, (safeUpper + safeFore - gripperLength).toDouble())
    val minReach = min(maxReach, max(0.001, (abs(safeUpper - safeFore) + gripperLength).toDouble()))
    val distance = rawDistance.coerceIn(minReach, maxReach)

    val direction = atan2(dy.toDouble(), dx.toDouble())
    val u = safeUpper.toDouble()
    val f = safeFore.toDouble()

    val shoulderRatio = ((u * u + distance * distance - f * f) / (2.0 * u * distance)).coerceIn(-1.0, 1.0)
    val shoulderAngle = direction - acos(shoulderRatio)

    val elbowRatio = ((u * u + f * f - distance * distance) / (2.0 * u * f)).coerceIn(-1.0, 1.0)
    val elbowAngle = PI - acos(elbowRatio)

    val elbowX = base.x + cos(shoulderAngle) * u
    val elbowY = base.y + sin(shoulderAngle) * u

    val handX = elbowX + cos(shoulderAngle + elbowAngle) * f
    val handY = elbowY + sin(shoulderAngle + elbowAngle) * f

    return ArmJoints(
        base = base,
        elbow = Point2D(elbowX.toFloat(), elbowY.toFloat()),
        hand = Point2D(handX.toFloat(), handY.toFloat()),
    )
}

fun bezierArc(
    start: Point2D,
    end: Point2D,
    eased: Float,
    controlY: Float,
): Point2D {
    val cx = (start.x + end.x) / 2f
    val inv = 1f - eased
    return Point2D(
        x = inv * inv * start.x + 2f * inv * eased * cx + eased * eased * end.x,
        y = inv * inv * start.y + 2f * inv * eased * controlY + eased * eased * end.y,
    )
}

fun computeSpawnArmPose(
    start: Point2D,
    target: Point2D,
    normalizedT: Float,
    bannerBottom: Float,
): ArmPose {
    val t = normalizedT.coerceIn(0f, 1f)
    return when {
        t < 0.18f -> ArmPose(
            target = start,
            gripOpen = 1f - 0.85f * (t / 0.18f),
        )
        t < 0.86f -> {
            val u = (t - 0.18f) / 0.68f
            val eased = u * u * (3f - 2f * u)
            ArmPose(
                target = bezierArc(start, target, eased, bannerBottom * 0.25f),
                gripOpen = 0.15f,
            )
        }
        else -> {
            val u = (t - 0.86f) / 0.14f
            ArmPose(
                target = target,
                gripOpen = 0.15f + 0.85f * u,
            )
        }
    }
}

fun computeReturnArmPoint(
    start: Point2D,
    target: Point2D,
    normalizedT: Float,
    bannerBottom: Float,
): Point2D {
    val t = normalizedT.coerceIn(0f, 1f)
    val eased = t * t * (3f - 2f * t)
    return bezierArc(start, target, eased, bannerBottom * 0.35f)
}

private fun DrawScope.drawTaperedLink(
    p1: Point2D,
    p2: Point2D,
    w1: Float,
    w2: Float,
    outlineWidth: Float,
) {
    val dx = p2.x - p1.x
    val dy = p2.y - p1.y
    val len = hypot(dx, dy).let { if (it < 0.001f) 1f else it }
    val nx = -dy / len
    val ny = dx / len

    val bodyPath = Path().apply {
        moveTo(p1.x + nx * w1 / 2f, p1.y + ny * w1 / 2f)
        lineTo(p2.x + nx * w2 / 2f, p2.y + ny * w2 / 2f)
        lineTo(p2.x - nx * w2 / 2f, p2.y - ny * w2 / 2f)
        lineTo(p1.x - nx * w1 / 2f, p1.y - ny * w1 / 2f)
        close()
    }
    drawPath(bodyPath, color = TecnoPalette.Accent)

    val highlightPath = Path().apply {
        moveTo(p1.x + nx * w1 * 0.28f, p1.y + ny * w1 * 0.28f)
        lineTo(p2.x + nx * w2 * 0.28f, p2.y + ny * w2 * 0.28f)
        lineTo(p2.x + nx * w2 * 0.04f, p2.y + ny * w2 * 0.04f)
        lineTo(p1.x + nx * w1 * 0.04f, p1.y + ny * w1 * 0.04f)
        close()
    }
    drawPath(highlightPath, color = TecnoPalette.AccentHighlight)
    drawPath(bodyPath, color = TecnoPalette.AccentOutline, style = Stroke(width = outlineWidth, join = StrokeJoin.Round))
}

private fun DrawScope.drawJoint(point: Point2D, radius: Float) {
    val center = Offset(point.x, point.y)
    drawCircle(color = Color(0xFF383838), radius = radius, center = center)
    drawCircle(color = Color(0xFF9E9E9E), radius = max(1.5f, radius * 0.68f), center = center)
    drawCircle(color = Color(0xFF222222), radius = max(1f, radius * 0.32f), center = center)
}

/**
 * Renders the TecnoFerrari palletizer robotic arm with articulated 2-finger gripper.
 */
fun DrawScope.drawRobotArm(
    layout: GameLayoutMetrics,
    target: Point2D,
    gripOpen: Float,
) {
    val scale = (layout.blockSize / 26f).coerceIn(0.65f, 1.35f)
    val joints = solveTwoJointArm(
        base = layout.armBasePoint,
        target = target,
        upperLength = layout.armUpperLength,
        foreLength = layout.armForeLength,
        gripperLength = layout.armGripperLength,
    )
    val bx = joints.base.x
    val by = joints.base.y

    // Mounting base plate + bolts
    drawRoundRect(
        color = Color(0xFF444444),
        topLeft = Offset(bx - 15f * scale, by - 4f * scale),
        size = Size(30f * scale, 9f * scale),
        cornerRadius = CornerRadius(3f * scale, 3f * scale),
    )
    drawRoundRect(
        color = Color(0xFF2E2E2E),
        topLeft = Offset(bx - 20f * scale, by + 1f * scale),
        size = Size(40f * scale, 8f * scale),
        cornerRadius = CornerRadius(3f * scale, 3f * scale),
    )
    drawCircle(Color(0xFF8A8A8A), radius = max(1.5f, 2f * scale), center = Offset(bx - 14f * scale, by + 5f * scale))
    drawCircle(Color(0xFF8A8A8A), radius = max(1.5f, 2f * scale), center = Offset(bx + 14f * scale, by + 5f * scale))

    val outlineW = max(1.2f, 1.8f * scale)
    drawTaperedLink(joints.base, joints.elbow, 14f * scale, 10f * scale, outlineW)
    drawTaperedLink(joints.elbow, joints.hand, 10f * scale, 6.5f * scale, outlineW)

    drawJoint(joints.base, 12f * scale)
    drawJoint(joints.elbow, 9.5f * scale)
    drawJoint(joints.hand, 6.5f * scale)

    // Articulated gripper fingers
    val angle = atan2(joints.hand.y - joints.elbow.y, joints.hand.x - joints.elbow.x)
    val spread = 0.35f + 0.55f * gripOpen.coerceIn(0f, 1f)
    val strokeW = max(2f, 2.8f * scale)
    val fingerColor = Color(0xFFD8D8D8)

    for (sign in intArrayOf(-1, 1)) {
        val knuckle = Offset(
            x = joints.hand.x + cos(angle + sign * spread) * 9f * scale,
            y = joints.hand.y + sin(angle + sign * spread) * 9f * scale,
        )
        val tip = Offset(
            x = knuckle.x + cos(angle + sign * spread * 0.25f) * 8f * scale,
            y = knuckle.y + sin(angle + sign * spread * 0.25f) * 8f * scale,
        )
        val fingerPath = Path().apply {
            moveTo(joints.hand.x, joints.hand.y)
            lineTo(knuckle.x, knuckle.y)
            lineTo(tip.x, tip.y)
        }
        drawPath(
            path = fingerPath,
            color = fingerColor,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
