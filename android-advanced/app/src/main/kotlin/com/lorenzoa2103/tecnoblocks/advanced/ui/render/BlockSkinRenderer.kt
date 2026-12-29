package com.lorenzoa2103.tecnoblocks.advanced.ui.render

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import com.lorenzoa2103.tecnoblocks.advanced.engine.Grid
import com.lorenzoa2103.tecnoblocks.advanced.engine.TetrominoShape
import com.lorenzoa2103.tecnoblocks.advanced.model.BlockSkinId
import kotlin.math.max
import kotlin.math.sin

fun shapeColorFor(shapeId: Int): Color = when {
    shapeId == Grid.GARBAGE_BLOCK -> Color(0xFF6B5B53)
    shapeId in 0 until TetrominoShape.COUNT -> Color(TetrominoShape.COLORS_ARGB[shapeId])
    else -> Color(0xFF888888)
}

/**
 * Renders a single block according to the player's equipped [BlockSkinId].
 * Accepts a reusable [scratchPath] to avoid allocations inside 60fps draw loops.
 */
fun DrawScope.drawSkinnedBlock(
    color: Color,
    x: Float,
    y: Float,
    blockSize: Float,
    skin: BlockSkinId,
    timeMs: Float = 0f,
    alpha: Float = 1f,
    isGarbage: Boolean = false,
    scratchPath: Path? = null,
) {
    val side = (blockSize - 1f).coerceAtLeast(1f)
    if (isGarbage) {
        drawGarbageCeramicBlock(x, y, side, alpha)
        return
    }

    when (skin) {
        BlockSkinId.CLASSIC_BEVEL -> drawClassicBevel(color, x, y, side, alpha)
        BlockSkinId.PORCELAIN_GLAZE -> drawPorcelainGlaze(color, x, y, side, alpha, scratchPath)
        BlockSkinId.CYBER_NEON -> drawCyberNeon(color, x, y, side, alpha)
        BlockSkinId.RIVETED_STEEL -> drawRivetedSteel(color, x, y, side, alpha)
        BlockSkinId.CARBON_CRIMSON -> drawCarbonCrimson(color, x, y, side, alpha)
        BlockSkinId.OBSIDIAN_MOLTEN_GOLD -> drawObsidianMoltenGold(color, x, y, side, timeMs, alpha, scratchPath)
    }
}

private fun DrawScope.drawClassicBevel(color: Color, x: Float, y: Float, side: Float, alpha: Float) {
    val b = max(2f, side / 10f)
    drawRect(lerp(color, Color.Black, 0.30f).copy(alpha = alpha), Offset(x, y), Size(side, side))
    drawRect(lerp(color, Color.White, 0.35f).copy(alpha = alpha), Offset(x, y), Size((side - b).coerceAtLeast(1f), (side - b).coerceAtLeast(1f)))
    drawRect(color.copy(alpha = alpha), Offset(x + b, y + b), Size((side - 2f * b).coerceAtLeast(1f), (side - 2f * b).coerceAtLeast(1f)))
}

private fun DrawScope.drawPorcelainGlaze(color: Color, x: Float, y: Float, side: Float, alpha: Float, path: Path?) {
    val cr = CornerRadius(max(2f, side * 0.14f))
    val baseLight = lerp(color, Color.White, 0.22f).copy(alpha = alpha)
    val baseDeep = lerp(color, Color.Black, 0.18f).copy(alpha = alpha)
    drawRoundRect(
        brush = Brush.linearGradient(listOf(baseLight, color.copy(alpha = alpha), baseDeep), Offset(x, y), Offset(x + side, y + side)),
        topLeft = Offset(x, y), size = Size(side, side), cornerRadius = cr,
    )
    // Glossy diagonal ceramic sheen
    val sheen = path ?: Path()
    sheen.rewind()
    sheen.moveTo(x + side * 0.14f, y + side * 0.12f)
    sheen.lineTo(x + side * 0.62f, y + side * 0.12f)
    sheen.lineTo(x + side * 0.14f, y + side * 0.62f)
    sheen.close()
    drawPath(sheen, color = Color.White.copy(alpha = 0.34f * alpha))
    drawRoundRect(
        color = Color.White.copy(alpha = 0.40f * alpha),
        topLeft = Offset(x + 1f, y + 1f), size = Size((side - 2f).coerceAtLeast(1f), (side - 2f).coerceAtLeast(1f)),
        cornerRadius = cr, style = Stroke(width = max(1f, side * 0.06f)),
    )
}

private fun DrawScope.drawCyberNeon(color: Color, x: Float, y: Float, side: Float, alpha: Float) {
    val cr = CornerRadius(max(2f, side * 0.16f))
    val strokeW = max(1.5f, side * 0.11f)
    drawRoundRect(color = Color(0xFF0E121C).copy(alpha = alpha), topLeft = Offset(x, y), size = Size(side, side), cornerRadius = cr)
    drawRoundRect(
        color = color.copy(alpha = 0.26f * alpha),
        topLeft = Offset(x + strokeW, y + strokeW),
        size = Size((side - strokeW * 2f).coerceAtLeast(1f), (side - strokeW * 2f).coerceAtLeast(1f)),
        cornerRadius = CornerRadius(max(1f, side * 0.08f)),
    )
    drawRoundRect(
        color = lerp(color, Color.White, 0.28f).copy(alpha = alpha),
        topLeft = Offset(x + strokeW * 0.5f, y + strokeW * 0.5f),
        size = Size((side - strokeW).coerceAtLeast(1f), (side - strokeW).coerceAtLeast(1f)),
        cornerRadius = cr,
        style = Stroke(width = strokeW),
    )
}

private fun DrawScope.drawRivetedSteel(color: Color, x: Float, y: Float, side: Float, alpha: Float) {
    val b = max(1.8f, side * 0.09f)
    drawRect(lerp(color, Color.Black, 0.45f).copy(alpha = alpha), Offset(x, y), Size(side, side))
    drawRect(
        brush = Brush.verticalGradient(
            listOf(lerp(color, Color.White, 0.22f).copy(alpha = alpha), color.copy(alpha = alpha), lerp(color, Color.Black, 0.25f).copy(alpha = alpha)),
            startY = y, endY = y + side,
        ),
        topLeft = Offset(x + b, y + b),
        size = Size((side - 2f * b).coerceAtLeast(1f), (side - 2f * b).coerceAtLeast(1f)),
    )
    val rivetR = max(1.1f, side * 0.075f)
    val inset = side * 0.22f
    val rivetCol = Color(0xFFDCDFE5).copy(alpha = 0.85f * alpha)
    drawCircle(rivetCol, rivetR, Offset(x + inset, y + inset))
    drawCircle(rivetCol, rivetR, Offset(x + side - inset, y + inset))
    drawCircle(rivetCol, rivetR, Offset(x + inset, y + side - inset))
    drawCircle(rivetCol, rivetR, Offset(x + side - inset, y + side - inset))
}

private fun DrawScope.drawCarbonCrimson(color: Color, x: Float, y: Float, side: Float, alpha: Float) {
    val cr = CornerRadius(max(2f, side * 0.12f))
    drawRoundRect(color = lerp(color, Color(0xFF1A070D), 0.58f).copy(alpha = alpha), topLeft = Offset(x, y), size = Size(side, side), cornerRadius = cr)
    // Cross-weave industrial micro-stripes
    val weave = Color.White.copy(alpha = 0.10f * alpha)
    val step = max(3f, side * 0.26f)
    var o = step
    while (o < side - 2f) {
        drawLine(weave, Offset(x + o, y + 2f), Offset(x + 2f, y + o), strokeWidth = 1f)
        drawLine(weave, Offset(x + o, y + side - 2f), Offset(x + side - 2f, y + o), strokeWidth = 1f)
        o += step
    }
    drawRoundRect(
        color = lerp(color, Color(0xFFFF3366), 0.22f).copy(alpha = alpha),
        topLeft = Offset(x + 1.5f, y + 1.5f),
        size = Size((side - 3f).coerceAtLeast(1f), (side - 3f).coerceAtLeast(1f)),
        cornerRadius = cr,
        style = Stroke(width = max(1.6f, side * 0.11f)),
    )
}

private fun DrawScope.drawObsidianMoltenGold(
    color: Color,
    x: Float,
    y: Float,
    side: Float,
    timeMs: Float,
    alpha: Float,
    path: Path?,
) {
    val pulse = 0.72f + 0.28f * sin(timeMs * 0.006f + x * 0.05f)
    val cr = CornerRadius(max(2f, side * 0.14f))
    drawRoundRect(
        brush = Brush.linearGradient(
            listOf(Color(0xFF282026).copy(alpha = alpha), Color(0xFF140E12).copy(alpha = alpha)),
            Offset(x, y), Offset(x + side, y + side),
        ),
        topLeft = Offset(x, y), size = Size(side, side), cornerRadius = cr,
    )
    // Glowing magma-gold fissure vein
    val crack = path ?: Path()
    crack.rewind()
    crack.moveTo(x + side * 0.15f, y + side * 0.78f)
    crack.lineTo(x + side * 0.45f, y + side * 0.52f)
    crack.lineTo(x + side * 0.62f, y + side * 0.60f)
    crack.lineTo(x + side * 0.85f, y + side * 0.20f)
    drawPath(crack, color = lerp(color, Color(0xFFFFB300), 0.65f).copy(alpha = 0.90f * pulse * alpha), style = Stroke(width = max(1.4f, side * 0.09f)))
    // Molten gold rim
    drawRoundRect(
        color = Color(0xFFFFCA28).copy(alpha = 0.78f * pulse * alpha),
        topLeft = Offset(x + 1.2f, y + 1.2f),
        size = Size((side - 2.4f).coerceAtLeast(1f), (side - 2.4f).coerceAtLeast(1f)),
        cornerRadius = cr,
        style = Stroke(width = max(1.2f, side * 0.08f)),
    )
}

private fun DrawScope.drawGarbageCeramicBlock(x: Float, y: Float, side: Float, alpha: Float) {
    drawRect(Color(0xFF3E3532).copy(alpha = alpha), Offset(x, y), Size(side, side))
    val b = max(1.5f, side * 0.09f)
    drawRect(Color(0xFF6B5A53).copy(alpha = alpha), Offset(x + b, y + b), Size((side - 2f * b).coerceAtLeast(1f), (side - 2f * b).coerceAtLeast(1f)))
    // Cracked kiln scrap lines
    val crackColor = Color(0xFF28201E).copy(alpha = 0.85f * alpha)
    drawLine(crackColor, Offset(x + side * 0.2f, y + side * 0.15f), Offset(x + side * 0.55f, y + side * 0.55f), strokeWidth = 1.4f)
    drawLine(crackColor, Offset(x + side * 0.55f, y + side * 0.55f), Offset(x + side * 0.82f, y + side * 0.78f), strokeWidth = 1.4f)
}

fun DrawScope.drawGhostCell(color: Color, x: Float, y: Float, blockSize: Float, density: Float) {
    val side = (blockSize - 1f).coerceAtLeast(1f)
    val sw = max(1f, 1.5f * density)
    drawRect(color.copy(alpha = 0.16f), Offset(x, y), Size(side, side))
    drawRect(color.copy(alpha = 0.65f), Offset(x + sw / 2f, y + sw / 2f), Size((side - sw).coerceAtLeast(1f), (side - sw).coerceAtLeast(1f)), style = Stroke(sw))
}

fun DrawScope.drawSkinnedShapeCentered(
    shape: Array<IntArray>,
    shapeId: Int,
    centerX: Float,
    centerY: Float,
    blockSize: Float,
    skin: BlockSkinId,
    timeMs: Float = 0f,
    scratchPath: Path? = null,
) {
    val w = shape[0].size * blockSize
    val h = shape.size * blockSize
    val col = shapeColorFor(shapeId)
    for (i in shape.indices) {
        for (j in shape[i].indices) {
            if (shape[i][j] != 0) {
                drawSkinnedBlock(col, centerX - w / 2f + j * blockSize, centerY - h / 2f + i * blockSize, blockSize, skin, timeMs, scratchPath = scratchPath)
            }
        }
    }
}
