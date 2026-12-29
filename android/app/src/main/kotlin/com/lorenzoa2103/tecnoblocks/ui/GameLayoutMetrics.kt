package com.lorenzoa2103.tecnoblocks.ui

import com.lorenzoa2103.tecnoblocks.engine.Grid
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

data class Rect2D(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
) {
    val right: Float get() = left + width
    val bottom: Float get() = top + height
    val centerX: Float get() = left + width / 2f
    val centerY: Float get() = top + height / 2f
}

data class Point2D(
    val x: Float,
    val y: Float,
)

/**
 * Dynamic portrait layout geometry uniting top banner, 10x20 grid,
 * robotic arm IK reach, and bottom forklift loading bay in one coordinate space.
 */
data class GameLayoutMetrics(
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
        ): GameLayoutMetrics {
            val dp = density.coerceAtLeast(1f)
            val safeWidth = width.coerceAtLeast(1f)
            val safeHeight = height.coerceAtLeast(1f)

            val pad = 8f * dp
            val accentBarHeight = 3.5f * dp
            val bannerContentHeight = (safeHeight * 0.145f).coerceIn(104f * dp, 134f * dp)
            val bannerBottom = topInsetPx + bannerContentHeight

            val contentTop = topInsetPx + 6f * dp
            val contentHeight = (bannerBottom - accentBarHeight - 6f * dp - contentTop).coerceAtLeast(60f * dp)

            val previewWidth = (safeWidth * 0.25f).coerceIn(84f * dp, 108f * dp)
            val previewBoxRect = Rect2D(
                left = safeWidth - pad - previewWidth,
                top = contentTop,
                width = previewWidth,
                height = contentHeight,
            )
            val previewAnchor = Point2D(
                x = previewBoxRect.centerX,
                y = previewBoxRect.centerY + contentHeight * 0.11f,
            )

            val leftColWidth = (previewBoxRect.left - pad * 2f).coerceAtLeast(120f * dp)
            val pauseSize = 36f * dp
            val logoRowHeight = (contentHeight * 0.42f).coerceIn(32f * dp, 44f * dp)

            val logoPlateRect = Rect2D(
                left = pad,
                top = contentTop,
                width = (leftColWidth - pauseSize - 6f * dp).coerceAtLeast(80f * dp),
                height = logoRowHeight,
            )
            val pauseButtonRect = Rect2D(
                left = logoPlateRect.right + 6f * dp,
                top = contentTop + (logoRowHeight - pauseSize) / 2f,
                width = pauseSize,
                height = pauseSize,
            )

            val scoreTop = logoPlateRect.bottom + 6f * dp
            val scoreHeight = (contentTop + contentHeight - scoreTop).coerceAtLeast(36f * dp)
            val scoreBoxRect = Rect2D(
                left = pad,
                top = scoreTop,
                width = leftColWidth,
                height = scoreHeight,
            )

            // Reserve space for the bottom forklift bay so the 10x20 grid fits cleanly
            val sidePadding = 10f * dp
            val minBayContent = 76f * dp
            val gridTopGap = 8f * dp
            val approxBlock = min(
                (safeWidth - sidePadding * 2f) / Grid.COLS,
                (safeHeight - bannerBottom - gridTopGap - minBayContent - bottomInsetPx) / Grid.ROWS,
            ).coerceAtLeast(8f)

            val bayContentHeight = max(minBayContent, approxBlock * 3.05f)
            val availableGridHeight = (safeHeight - bannerBottom - gridTopGap - bayContentHeight - bottomInsetPx)
                .coerceAtLeast(Grid.ROWS * 8f)
            val availableGridWidth = (safeWidth - sidePadding * 2f)
                .coerceAtLeast(Grid.COLS * 8f)

            val blockSize = min(availableGridWidth / Grid.COLS, availableGridHeight / Grid.ROWS)
            val gridWidth = blockSize * Grid.COLS
            val gridHeight = blockSize * Grid.ROWS
            val gridLeft = (safeWidth - gridWidth) / 2f
            val extraVertical = (availableGridHeight - gridHeight).coerceAtLeast(0f)
            val gridTop = bannerBottom + gridTopGap + extraVertical * 0.5f
            val bayTop = gridTop + gridHeight

            // Robotic arm mounted near top-right edge of the playfield
            val armBasePoint = Point2D(
                x = gridLeft + gridWidth - blockSize * 0.95f,
                y = bannerBottom - 2f * dp,
            )
            val spawnCenter = Point2D(
                x = gridLeft + gridWidth * 0.5f,
                y = gridTop + blockSize * 1.0f,
            )
            val distToPreview = hypot(previewAnchor.x - armBasePoint.x, previewAnchor.y - armBasePoint.y)
            val distToSpawn = hypot(spawnCenter.x - armBasePoint.x, spawnCenter.y - armBasePoint.y)
            val maxReachTarget = max(distToPreview, distToSpawn).coerceAtLeast(blockSize * 3f) * 1.12f
            val armGripperLength = blockSize * 0.45f
            val armUpperLength = (maxReachTarget + armGripperLength) * 0.56f
            val armForeLength = (maxReachTarget + armGripperLength) * 0.52f

            return GameLayoutMetrics(
                width = safeWidth,
                height = safeHeight,
                density = dp,
                topInsetPx = topInsetPx,
                bottomInsetPx = bottomInsetPx,
                bannerBottom = bannerBottom,
                accentBarHeight = accentBarHeight,
                logoPlateRect = logoPlateRect,
                scoreBoxRect = scoreBoxRect,
                previewBoxRect = previewBoxRect,
                pauseButtonRect = pauseButtonRect,
                previewAnchor = previewAnchor,
                blockSize = blockSize,
                gridLeft = gridLeft,
                gridTop = gridTop,
                gridWidth = gridWidth,
                gridHeight = gridHeight,
                bayTop = bayTop,
                bayContentHeight = bayContentHeight,
                armBasePoint = armBasePoint,
                armUpperLength = armUpperLength,
                armForeLength = armForeLength,
                armGripperLength = armGripperLength,
            )
        }
    }
}
