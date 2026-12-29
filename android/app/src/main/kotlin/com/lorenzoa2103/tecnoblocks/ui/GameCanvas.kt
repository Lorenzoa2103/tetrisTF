package com.lorenzoa2103.tecnoblocks.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lorenzoa2103.tecnoblocks.engine.GameEngine
import com.lorenzoa2103.tecnoblocks.engine.Grid
import com.lorenzoa2103.tecnoblocks.engine.TetrominoShape
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Unified 60fps Canvas rendering the banner, grid, ghost piece, active/carried tetromino,
 * robotic arm IK transfer, and bottom forklift loading bay, paired with crisp Compose HUD labels.
 */
@Composable
fun GameCanvas(
    engine: GameEngine,
    layout: GameLayoutMetrics,
    logoBitmap: ImageBitmap,
    frameTick: Long,
    onPauseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Read frameTick so Canvas redraws smoothly every frame at 60fps
            @Suppress("UNUSED_EXPRESSION")
            frameTick

            // 1. Background
            drawRect(color = TecnoPalette.Background)

            // 2. Top Banner background + crimson accent bar
            drawRect(
                color = TecnoPalette.BannerBg,
                topLeft = Offset.Zero,
                size = Size(layout.width, layout.bannerBottom),
            )
            drawRect(
                color = TecnoPalette.Accent,
                topLeft = Offset(0f, layout.bannerBottom - layout.accentBarHeight),
                size = Size(layout.width, layout.accentBarHeight),
            )

            // 3. Logo plate
            drawLogoPlate(layout.logoPlateRect, logoBitmap, layout.density)

            // 4. Score & preview cards
            drawIndustrialCard(layout.scoreBoxRect, layout.density)
            drawIndustrialCard(layout.previewBoxRect, layout.density)

            // 5. Grid border frame & cells
            val borderPad = 3f * layout.density
            drawRoundRect(
                color = TecnoPalette.SidebarBorder,
                topLeft = Offset(layout.gridLeft - borderPad, layout.gridTop - borderPad),
                size = Size(layout.gridWidth + borderPad * 2f, layout.gridHeight + borderPad * 2f),
                cornerRadius = CornerRadius(4f * layout.density, 4f * layout.density),
            )

            for (r in 0 until Grid.ROWS) {
                val row = engine.grid.matrix[r]
                val y = layout.gridTop + r * layout.blockSize
                for (c in 0 until Grid.COLS) {
                    val shapeId = row[c]
                    val color = if (shapeId == Grid.EMPTY_BLOCK) {
                        TecnoPalette.EmptyBlock
                    } else {
                        TecnoPalette.shapeColor(shapeId)
                    }
                    drawBeveledBlock(
                        color = color,
                        x = layout.gridLeft + c * layout.blockSize,
                        y = y,
                        blockSize = layout.blockSize,
                    )
                }
            }

            // 6. Active & ghost piece (or preview piece while idle)
            val spawnAnim = engine.spawnAnimation
            val returnAnim = engine.armReturnAnimation
            val previewBlockSize = layout.blockSize * 0.72f

            val armTarget: Point2D
            val gripOpen: Float

            if (spawnAnim != null) {
                val targetAnchor = layout.spawnTargetAnchor(
                    pieceX = spawnAnim.piece.x,
                    pieceY = spawnAnim.piece.y,
                    shapeCols = spawnAnim.piece.widthCols,
                    shapeRows = spawnAnim.piece.heightRows,
                )
                val pose = computeSpawnArmPose(
                    start = layout.previewAnchor,
                    target = targetAnchor,
                    normalizedT = spawnAnim.normalized,
                    bannerBottom = layout.bannerBottom,
                )
                armTarget = pose.target
                gripOpen = pose.gripOpen
            } else if (returnAnim != null) {
                val fromAnchor = layout.spawnTargetAnchor(
                    pieceX = returnAnim.fromPieceX,
                    pieceY = returnAnim.fromPieceY,
                    shapeCols = returnAnim.fromShapeWidthCols,
                    shapeRows = returnAnim.fromShapeHeightRows,
                )
                armTarget = computeReturnArmPoint(
                    start = fromAnchor,
                    target = layout.previewAnchor,
                    normalizedT = returnAnim.normalized,
                    bannerBottom = layout.bannerBottom,
                )
                gripOpen = 1f
            } else {
                armTarget = layout.previewAnchor
                gripOpen = 1f
            }

            if (spawnAnim == null) {
                val piece = engine.piece
                val ghostY = engine.ghostY()
                val ghostColor = TecnoPalette.shapeColor(piece.shapeId)
                for (i in piece.shape.indices) {
                    val row = piece.shape[i]
                    for (j in row.indices) {
                        if (row[j] != 0) {
                            drawGhostBlock(
                                color = ghostColor,
                                x = layout.gridLeft + (piece.x + j) * layout.blockSize,
                                y = layout.gridTop + (ghostY + i) * layout.blockSize,
                                blockSize = layout.blockSize,
                                density = layout.density,
                            )
                        }
                    }
                }
                drawShape(
                    shape = piece.shape,
                    shapeId = piece.shapeId,
                    x = layout.gridLeft + piece.x * layout.blockSize,
                    y = layout.gridTop + piece.y * layout.blockSize,
                    blockSize = layout.blockSize,
                )

                val nextMatrix = TetrominoShape.MATRICES[engine.nextShapeId]
                val previewFitBlock = min(
                    previewBlockSize,
                    (layout.previewBoxRect.width * 0.72f) / nextMatrix[0].size,
                )
                drawShapeCentered(
                    shape = nextMatrix,
                    shapeId = engine.nextShapeId,
                    centerX = layout.previewAnchor.x,
                    centerY = layout.previewAnchor.y,
                    blockSize = previewFitBlock,
                )
            }

            // 7. Bottom loading bay + animated forklift
            drawBottomBay(layout, engine.forkliftAnimation)

            // 8. Robotic arm + carried piece (drawn on top of banner/grid edge)
            drawRobotArm(layout, armTarget, gripOpen)
            if (spawnAnim != null) {
                drawShapeCentered(
                    shape = spawnAnim.piece.shape,
                    shapeId = spawnAnim.piece.shapeId,
                    centerX = armTarget.x,
                    centerY = armTarget.y,
                    blockSize = previewBlockSize,
                )
            }
        }

        // Crisp Compose HUD labels aligned to Canvas cards
        with(density) {
            // PROSSIMO label
            Text(
                text = "PROSSIMO",
                color = TecnoPalette.LabelText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            layout.previewBoxRect.left.roundToInt(),
                            (layout.previewBoxRect.top + 6f * layout.density).roundToInt(),
                        )
                    }
                    .width(layout.previewBoxRect.width.toDp()),
            )

            // Score card content
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            layout.scoreBoxRect.left.roundToInt(),
                            layout.scoreBoxRect.top.roundToInt(),
                        )
                    }
                    .size(layout.scoreBoxRect.width.toDp(), layout.scoreBoxRect.height.toDp())
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1.15f),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = "PUNTEGGIO",
                            color = TecnoPalette.LabelText,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                        )
                        Text(
                            text = engine.score.toString().padStart(6, '0'),
                            color = TecnoPalette.ValueText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                        )
                    }
                    VerticalDivider(
                        modifier = Modifier
                            .fillMaxHeight(0.75f)
                            .padding(horizontal = 6.dp),
                        color = TecnoPalette.Divider,
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        StatRow(label = "RECORD", value = engine.highScore.toString(), valueColor = TecnoPalette.HazardYellow)
                        StatRow(label = "RIGHE", value = engine.lines.toString(), valueColor = TecnoPalette.SubtleText)
                        StatRow(label = "LIVELLO", value = engine.level.toString(), valueColor = TecnoPalette.LevelText)
                    }
                }
            }

            // Pause button (48dp touch area centered over pauseButtonRect)
            val pauseTouchSize = 48.dp
            val pauseCenterX = layout.pauseButtonRect.centerX
            val pauseCenterY = layout.pauseButtonRect.centerY
            val touchHalfPx = pauseTouchSize.toPx() / 2f
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (pauseCenterX - touchHalfPx).roundToInt(),
                            (pauseCenterY - touchHalfPx).roundToInt(),
                        )
                    }
                    .size(pauseTouchSize),
            ) {
                Surface(
                    onClick = onPauseClick,
                    shape = RoundedCornerShape(8.dp),
                    color = TecnoPalette.CardBg,
                    modifier = Modifier.size(layout.pauseButtonRect.width.toDp(), layout.pauseButtonRect.height.toDp()),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "⏸",
                            color = TecnoPalette.ValueText,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatRow(
    label: String,
    value: String,
    valueColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = TecnoPalette.LabelText,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

private fun DrawScope.drawLogoPlate(
    rect: Rect2D,
    logo: ImageBitmap,
    density: Float,
) {
    drawRoundRect(
        color = TecnoPalette.LogoPlate,
        topLeft = Offset(rect.left, rect.top),
        size = Size(rect.width, rect.height),
        cornerRadius = CornerRadius(7f * density, 7f * density),
    )

    val padX = 7f * density
    val padY = 4f * density
    val maxW = (rect.width - padX * 2f).coerceAtLeast(1f)
    val maxH = (rect.height - padY * 2f).coerceAtLeast(1f)
    val aspect = logo.width.toFloat() / logo.height.toFloat().coerceAtLeast(1f)
    val drawW: Float
    val drawH: Float
    if (maxW / maxH > aspect) {
        drawH = maxH
        drawW = drawH * aspect
    } else {
        drawW = maxW
        drawH = drawW / aspect
    }
    val dstLeft = rect.left + (rect.width - drawW) / 2f
    val dstTop = rect.top + (rect.height - drawH) / 2f

    drawImage(
        image = logo,
        dstOffset = IntOffset(dstLeft.roundToInt(), dstTop.roundToInt()),
        dstSize = IntSize(drawW.roundToInt().coerceAtLeast(1), drawH.roundToInt().coerceAtLeast(1)),
    )
}

private fun DrawScope.drawIndustrialCard(
    rect: Rect2D,
    density: Float,
) {
    val inset = 3f * density
    drawRoundRect(
        color = TecnoPalette.CardBorder,
        topLeft = Offset(rect.left, rect.top),
        size = Size(rect.width, rect.height),
        cornerRadius = CornerRadius(10f * density, 10f * density),
    )
    drawRoundRect(
        color = TecnoPalette.CardBg,
        topLeft = Offset(rect.left + inset, rect.top + inset),
        size = Size((rect.width - inset * 2f).coerceAtLeast(1f), (rect.height - inset * 2f).coerceAtLeast(1f)),
        cornerRadius = CornerRadius(8f * density, 8f * density),
    )
}
