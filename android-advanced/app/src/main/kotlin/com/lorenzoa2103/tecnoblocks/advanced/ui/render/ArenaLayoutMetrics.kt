package com.lorenzoa2103.tecnoblocks.advanced.ui.render

import com.lorenzoa2103.tecnoblocks.advanced.engine.Grid
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

data class Rect2D(val left: Float, val top: Float, val width: Float, val height: Float) {
    val right: Float get() = left + width
    val bottom: Float get() = top + height
    val centerX: Float get() = left + width / 2f
    val centerY: Float get() = top + height / 2f
}

data class Point2D(val x: Float, val y: Float)

data class ArmJoints(val base: Point2D, val elbow: Point2D, val hand: Point2D)

data class ArmPose(val target: Point2D, val gripOpen: Float)

/**
 * Pure two-joint analytical IK solver used by arm spawners (unit-tested for NaN safety).
 */
fun solveTwoJointArm(
    base: Point2D,
    target: Point2D,
    upperLength: Float,
    foreLength: Float,
    gripperLength: Float,
): ArmJoints {
    val safeU = upperLength.coerceAtLeast(1f)
    val safeF = foreLength.coerceAtLeast(1f)
    val dx = target.x - base.x
    val dy = target.y - base.y
    val rawDist = hypot(dx.toDouble(), dy.toDouble()).let { if (it < 0.001) 0.001 else it }
    val maxReach = max(0.01, (safeU + safeF - gripperLength).toDouble())
    val minReach = min(maxReach, max(0.001, (abs(safeU - safeF) + gripperLength).toDouble()))
    val d = rawDist.coerceIn(minReach, maxReach)

    val dir = atan2(dy.toDouble(), dx.toDouble())
    val u = safeU.toDouble()
    val f = safeF.toDouble()

    val shoulderRatio = ((u * u + d * d - f * f) / (2.0 * u * d)).coerceIn(-1.0, 1.0)
    val shoulderAngle = dir - acos(shoulderRatio)

    val elbowRatio = ((u * u + f * f - d * d) / (2.0 * u * f)).coerceIn(-1.0, 1.0)
    val elbowAngle = PI - acos(elbowRatio)

    val elbowX = base.x + cos(shoulderAngle) * u
    val elbowY = base.y + sin(shoulderAngle) * u
    val handX = elbowX + cos(shoulderAngle + elbowAngle) * f
    val handY = elbowY + sin(shoulderAngle + elbowAngle) * f
    return ArmJoints(base, Point2D(elbowX.toFloat(), elbowY.toFloat()), Point2D(handX.toFloat(), handY.toFloat()))
}

fun bezierArc(start: Point2D, end: Point2D, eased: Float, controlY: Float): Point2D {
    val cx = (start.x + end.x) / 2f
    val inv = 1f - eased
    return Point2D(
        x = inv * inv * start.x + 2f * inv * eased * cx + eased * eased * end.x,
        y = inv * inv * start.y + 2f * inv * eased * controlY + eased * eased * end.y,
    )
}

fun computeSpawnPose(start: Point2D, target: Point2D, normalizedT: Float, bannerBottom: Float): ArmPose {
    val t = normalizedT.coerceIn(0f, 1f)
    return when {
        t < 0.18f -> ArmPose(start, 1f - 0.85f * (t / 0.18f))
        t < 0.86f -> {
            val u = (t - 0.18f) / 0.68f
            val eased = u * u * (3f - 2f * u)
            ArmPose(bezierArc(start, target, eased, bannerBottom * 0.28f), 0.15f)
        }
        else -> {
            val u = (t - 0.86f) / 0.14f
            ArmPose(target, 0.15f + 0.85f * u)
        }
    }
}

fun computeReturnPoint(start: Point2D, target: Point2D, normalizedT: Float, bannerBottom: Float): Point2D {
    val t = normalizedT.coerceIn(0f, 1f)
    val eased = t * t * (3f - 2f * t)
    return bezierArc(start, target, eased, bannerBottom * 0.36f)
}

/**
 * Dynamic portrait layout geometry uniting top banner, 10x20 playfield,
 * spawner rail/arm reach, combo gauge, and bottom loading bay.
 */
data class ArenaLayoutMetrics(
    val width: Float,
    val height: Float,
    val density: Float,
    val topInsetPx: Float,
    val bottomInsetPx: Float,
    val bannerBottom: Float,
    val accentBarHeight: Float,
    val logoPlateRect: Rect2D,
    val scoreBoxRect: Rect2D,
    val previewBoxRect: Rect2D,
    val pauseButtonRect: Rect2D,
    val previewAnchor: Point2D,
    val blockSize: Float,
    val gridLeft: Float,
    val gridTop: Float,
    val gridWidth: Float,
    val gridHeight: Float,
    val bayTop: Float,
    val bayContentHeight: Float,
    val armBasePoint: Point2D,
    val armUpperLength: Float,
    val armForeLength: Float,
    val armGripperLength: Float,
) {
    fun spawnTargetAnchor(pieceX: Int, pieceY: Int, shapeCols: Int, shapeRows: Int): Point2D =
        Point2D(
            x = gridLeft + (pieceX + shapeCols / 2f) * blockSize,
            y = gridTop + (pieceY + shapeRows / 2f) * blockSize,
        )

    companion object {
        fun calculate(
            width: Float,
            height: Float,
            density: Float,
            topInsetPx: Float,
            bottomInsetPx: Float,
        ): ArenaLayoutMetrics {
            val dp = density.coerceAtLeast(1f)
            val safeW = width.coerceAtLeast(1f)
            val safeH = height.coerceAtLeast(1f)

            val pad = 8f * dp
            val accentBarHeight = 3.5f * dp
            val bannerContentHeight = (safeH * 0.148f).coerceIn(108f * dp, 138f * dp)
            val bannerBottom = topInsetPx + bannerContentHeight

            val contentTop = topInsetPx + 6f * dp
            val contentHeight = (bannerBottom - accentBarHeight - 6f * dp - contentTop).coerceAtLeast(64f * dp)

            val previewWidth = (safeW * 0.24f).coerceIn(80f * dp, 104f * dp)
            val previewBoxRect = Rect2D(safeW - pad - previewWidth, contentTop, previewWidth, contentHeight)
            val previewAnchor = Point2D(previewBoxRect.centerX, previewBoxRect.centerY + contentHeight * 0.11f)

            val leftColWidth = (previewBoxRect.left - pad * 2f).coerceAtLeast(120f * dp)
            val pauseSize = 36f * dp
            val topRowH = (contentHeight * 0.40f).coerceIn(32f * dp, 42f * dp)

            val logoPlateRect = Rect2D(pad, contentTop, (leftColWidth - pauseSize - 6f * dp).coerceAtLeast(80f * dp), topRowH)
            val pauseButtonRect = Rect2D(logoPlateRect.right + 6f * dp, contentTop + (topRowH - pauseSize) / 2f, pauseSize, pauseSize)

            val scoreTop = logoPlateRect.bottom + 5f * dp
            val scoreHeight = (contentTop + contentHeight - scoreTop).coerceAtLeast(38f * dp)
            val scoreBoxRect = Rect2D(pad, scoreTop, leftColWidth, scoreHeight)

            // Reserve headroom above the grid for overhead cranes, digital printer rollers, and hydraulic presses
            val sidePadding = 10f * dp
            val spawnerHeadroom = 24f * dp
            val minBayContent = 74f * dp
            val approxBlock = min(
                (safeW - sidePadding * 2f) / Grid.COLS,
                (safeH - bannerBottom - spawnerHeadroom - minBayContent - bottomInsetPx) / Grid.ROWS,
            ).coerceAtLeast(8f)

            val bayContentHeight = max(minBayContent, approxBlock * 2.95f)
            val availableGridH = (safeH - bannerBottom - spawnerHeadroom - bayContentHeight - bottomInsetPx).coerceAtLeast(Grid.ROWS * 8f)
            val availableGridW = (safeW - sidePadding * 2f).coerceAtLeast(Grid.COLS * 8f)

            val blockSize = min(availableGridW / Grid.COLS, availableGridH / Grid.ROWS)
            val gridWidth = blockSize * Grid.COLS
            val gridHeight = blockSize * Grid.ROWS
            val gridLeft = (safeW - gridWidth) / 2f
            val extraV = (availableGridH - gridHeight).coerceAtLeast(0f)
            val gridTop = bannerBottom + spawnerHeadroom + extraV * 0.5f
            val bayTop = gridTop + gridHeight

            val armBasePoint = Point2D(gridLeft + gridWidth - blockSize * 0.95f, bannerBottom - 2f * dp)
            val spawnCenter = Point2D(gridLeft + gridWidth * 0.5f, gridTop + blockSize * 1.0f)
            val distPreview = hypot(previewAnchor.x - armBasePoint.x, previewAnchor.y - armBasePoint.y)
            val distSpawn = hypot(spawnCenter.x - armBasePoint.x, spawnCenter.y - armBasePoint.y)
            val maxReachTarget = max(distPreview, distSpawn).coerceAtLeast(blockSize * 3f) * 1.14f
            val armGripperLength = blockSize * 0.45f
            val armUpperLength = (maxReachTarget + armGripperLength) * 0.56f
            val armForeLength = (maxReachTarget + armGripperLength) * 0.52f

            return ArenaLayoutMetrics(
                width = safeW, height = safeH, density = dp,
                topInsetPx = topInsetPx, bottomInsetPx = bottomInsetPx,
                bannerBottom = bannerBottom, accentBarHeight = accentBarHeight,
                logoPlateRect = logoPlateRect, scoreBoxRect = scoreBoxRect,
                previewBoxRect = previewBoxRect, pauseButtonRect = pauseButtonRect,
                previewAnchor = previewAnchor, blockSize = blockSize,
                gridLeft = gridLeft, gridTop = gridTop, gridWidth = gridWidth, gridHeight = gridHeight,
                bayTop = bayTop, bayContentHeight = bayContentHeight,
                armBasePoint = armBasePoint, armUpperLength = armUpperLength,
                armForeLength = armForeLength, armGripperLength = armGripperLength,
            )
        }
    }
}
