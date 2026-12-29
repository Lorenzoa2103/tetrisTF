package com.lorenzoa2103.tecnoblocks.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import com.lorenzoa2103.tecnoblocks.engine.TetrominoShape
import kotlin.math.max

/**
 * Shared industrial palette matching src/config.py and src/game_view.py.
 */
object TecnoPalette {
    val Background = Color(0xFF292929)
    val BannerBg = Color(0xFF202020)
    val BayBg = Color(0xFF1B1B1B)
    val SidebarBorder = Color(0xFF1A1A1A)
    val EmptyBlock = Color(0xFF343434)
    val CardBorder = Color(0xFF454545)
    val CardBg = Color(0xFF2A2A2A)
    val LogoPlate = Color(0xFFF2F2F2)
    val Accent = Color(0xFFA4002A)
    val AccentHighlight = Color(0xFFC91843)
    val AccentDark = Color(0xFF73001D)
    val AccentOutline = Color(0xFF4A0013)
    val LevelText = Color(0xFFE85D75)
    val LabelText = Color(0xFFBBBBBB)
    val ValueText = Color(0xFFFFFFFF)
    val SubtleText = Color(0xFFCCCCCC)
    val Divider = Color(0xFF3A3A3A)
    val HazardYellow = Color(0xFFE0A800)
    val HazardBlack = Color(0xFF222222)
    val FloorLine = Color(0xFF383838)

    fun shapeColor(shapeId: Int): Color = Color(TetrominoShape.COLORS_ARGB[shapeId])
}

/**
 * Draws a single 3-tone beveled block matching draw_block() in src/game_view.py.
 */
fun DrawScope.drawBeveledBlock(
    color: Color,
    x: Float,
    y: Float,
    blockSize: Float,
    alpha: Float = 1f,
) {
    val side = (blockSize - 1f).coerceAtLeast(1f)
    if (color == TecnoPalette.EmptyBlock) {
        drawRect(
            color = color.copy(alpha = color.alpha * alpha),
            topLeft = Offset(x, y),
            size = Size(side, side),
        )
        return
    }

    val bevel = max(2f, blockSize / 10f)
    val shadow = lerp(color, Color.Black, 0.30f).copy(alpha = alpha)
    val highlight = lerp(color, Color.White, 0.35f).copy(alpha = alpha)
    val core = color.copy(alpha = alpha)

    drawRect(color = shadow, topLeft = Offset(x, y), size = Size(side, side))
    drawRect(
        color = highlight,
        topLeft = Offset(x, y),
        size = Size((side - bevel).coerceAtLeast(1f), (side - bevel).coerceAtLeast(1f)),
    )
    drawRect(
        color = core,
        topLeft = Offset(x + bevel, y + bevel),
        size = Size((side - 2f * bevel).coerceAtLeast(1f), (side - 2f * bevel).coerceAtLeast(1f)),
    )
}

fun DrawScope.drawGhostBlock(
    color: Color,
    x: Float,
    y: Float,
    blockSize: Float,
    density: Float,
) {
    val side = (blockSize - 1f).coerceAtLeast(1f)
    val strokeW = max(1f, 1.5f * density)
    drawRect(
        color = color.copy(alpha = 0.18f),
        topLeft = Offset(x, y),
        size = Size(side, side),
    )
    drawRect(
        color = color.copy(alpha = 0.67f),
        topLeft = Offset(x + strokeW / 2f, y + strokeW / 2f),
        size = Size((side - strokeW).coerceAtLeast(1f), (side - strokeW).coerceAtLeast(1f)),
        style = Stroke(width = strokeW),
    )
}

fun DrawScope.drawShape(
    shape: Array<IntArray>,
    shapeId: Int,
    x: Float,
    y: Float,
    blockSize: Float,
    alpha: Float = 1f,
) {
    val color = TecnoPalette.shapeColor(shapeId)
    for (i in shape.indices) {
        val row = shape[i]
        for (j in row.indices) {
            if (row[j] != 0) {
                drawBeveledBlock(
                    color = color,
                    x = x + j * blockSize,
                    y = y + i * blockSize,
                    blockSize = blockSize,
                    alpha = alpha,
                )
            }
        }
    }
}

fun DrawScope.drawShapeCentered(
    shape: Array<IntArray>,
    shapeId: Int,
    centerX: Float,
    centerY: Float,
    blockSize: Float,
    alpha: Float = 1f,
) {
    val width = shape[0].size * blockSize
    val height = shape.size * blockSize
    drawShape(
        shape = shape,
        shapeId = shapeId,
        x = centerX - width / 2f,
        y = centerY - height / 2f,
        blockSize = blockSize,
        alpha = alpha,
    )
}
