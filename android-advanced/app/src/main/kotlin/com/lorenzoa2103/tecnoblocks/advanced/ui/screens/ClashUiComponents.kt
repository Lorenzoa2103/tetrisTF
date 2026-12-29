package com.lorenzoa2103.tecnoblocks.advanced.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lorenzoa2103.tecnoblocks.advanced.ui.theme.ArenaPalette

/**
 * Cached ceramic diamond-tile backdrop inspired by Clash Royale's lobby screen
 * (zero per-frame allocations via drawWithCache).
 */
fun Modifier.clashDiamondBackdrop(): Modifier = drawWithCache {
    val tileSize = 42.dp.toPx()
    val half = tileSize / 2f
    val bgBrush = Brush.radialGradient(
        colors = listOf(Color(0xFF215D96), ArenaPalette.RoyaleBlueMid, ArenaPalette.RoyaleBlueDeep),
        center = Offset(size.width * 0.5f, size.height * 0.36f),
        radius = size.maxDimension * 0.85f,
    )
    val diamondPath = Path()
    val cols = (size.width / tileSize).toInt() + 2
    val rows = (size.height / tileSize).toInt() + 2
    for (r in -1..rows) {
        for (c in -1..cols) {
            if ((r + c) % 2 == 0) {
                val cx = c * tileSize
                val cy = r * tileSize
                diamondPath.moveTo(cx, cy - half)
                diamondPath.lineTo(cx + half, cy)
                diamondPath.lineTo(cx, cy + half)
                diamondPath.lineTo(cx - half, cy)
                diamondPath.close()
            }
        }
    }
    val grooveStroke = Stroke(width = 1.4.dp.toPx())
    val vignette = Brush.verticalGradient(
        colors = listOf(Color(0x4406101E), Color.Transparent, Color.Transparent, Color(0x66050D1A)),
    )
    onDrawBehind {
        drawRect(bgBrush)
        drawPath(diamondPath, color = Color(0x28FFFFFF))
        drawPath(diamondPath, color = Color(0x36081629), style = grooveStroke)
        drawRect(vignette)
    }
}

enum class ClashButtonStyle(
    val topColor: Color,
    val bottomColor: Color,
    val lipColor: Color,
    val textColor: Color,
) {
    GOLD(
        topColor = Color(0xFFFFD84D),
        bottomColor = Color(0xFFFF9800),
        lipColor = Color(0xFFB85D00),
        textColor = Color.White,
    ),
    CYAN(
        topColor = Color(0xFF42C8FF),
        bottomColor = Color(0xFF0084E6),
        lipColor = Color(0xFF005199),
        textColor = Color.White,
    ),
    EMERALD(
        topColor = Color(0xFF5CE682),
        bottomColor = Color(0xFF00B84D),
        lipColor = Color(0xFF007530),
        textColor = Color.White,
    ),
    CRIMSON(
        topColor = Color(0xFFFF466E),
        bottomColor = Color(0xFFB8002E),
        lipColor = Color(0xFF6B0019),
        textColor = Color.White,
    ),
    STEEL(
        topColor = Color(0xFF476487),
        bottomColor = Color(0xFF2B4361),
        lipColor = Color(0xFF18293E),
        textColor = Color.White,
    ),
}

/**
 * Heavy-outlined arcade typography matching Clash Royale's glossy Battle / Party! labels.
 */
@Composable
fun OutlinedArcadeText(
    text: String,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    fillColor: Color = Color.White,
    outlineColor: Color = ArenaPalette.OutlineDark,
    strokeWidthPx: Float = 8f,
    letterSpacing: TextUnit = 0.6.sp,
    maxLines: Int = 1,
    textAlign: TextAlign = TextAlign.Center,
) {
    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        Text(
            text = text,
            color = outlineColor.copy(alpha = 0.85f),
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            letterSpacing = letterSpacing,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            textAlign = textAlign,
            modifier = Modifier.offset(y = 2.dp),
            style = TextStyle(
                drawStyle = Stroke(width = strokeWidthPx, join = StrokeJoin.Round),
            ),
        )
        Text(
            text = text,
            color = outlineColor,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            letterSpacing = letterSpacing,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            textAlign = textAlign,
            style = TextStyle(
                drawStyle = Stroke(width = strokeWidthPx, join = StrokeJoin.Round),
            ),
        )
        Text(
            text = text,
            color = fillColor,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            letterSpacing = letterSpacing,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            textAlign = textAlign,
        )
    }
}

/**
 * Tactile 3D beveled Clash Royale button with extruded lip that physically presses down,
 * thick dark outer stroke, vertical vibrant gradient, and top glossy specular pill.
 */
@Composable
fun Clash3DButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    style: ClashButtonStyle = ClashButtonStyle.GOLD,
    enabled: Boolean = true,
    height: Dp = 64.dp,
    fontSize: TextUnit = 20.sp,
    leadingContent: (@Composable () -> Unit)? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val lipHeight = 6.dp
    val pressOffset = if (pressed && enabled) 4.dp else 0.dp
    val corner = RoundedCornerShape(14.dp)

    val topCol = if (enabled) style.topColor else Color(0xFF475364)
    val botCol = if (enabled) style.bottomColor else Color(0xFF2F3845)
    val lipCol = if (enabled) style.lipColor else Color(0xFF1D242E)

    Box(
        modifier = modifier
            .height(height)
            .clip(corner)
            .background(ArenaPalette.OutlineDark)
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .padding(2.5.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(11.5.dp))
                .background(lipCol),
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = pressOffset, bottom = (lipHeight - pressOffset).coerceAtLeast(1.dp))
                .clip(RoundedCornerShape(11.5.dp))
                .background(Brush.verticalGradient(listOf(topCol, botCol)))
                .drawWithCache {
                    val glossH = size.height * 0.40f
                    val glossPadX = size.width * 0.05f
                    val glossPadY = size.height * 0.08f
                    onDrawBehind {
                        drawRoundRect(
                            color = Color.White.copy(alpha = if (enabled) 0.28f else 0.08f),
                            topLeft = Offset(glossPadX, glossPadY),
                            size = Size((size.width - glossPadX * 2f).coerceAtLeast(1f), glossH),
                            cornerRadius = CornerRadius(glossH * 0.45f, glossH * 0.45f),
                        )
                    }
                },
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (leadingContent != null) leadingContent()
                    OutlinedArcadeText(
                        text = text,
                        fontSize = fontSize,
                        fillColor = if (enabled) style.textColor else ArenaPalette.TextMuted,
                        strokeWidthPx = if (fontSize.value >= 18f) 8.5f else 6f,
                    )
                }
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        color = if (enabled) Color(0xFFFFF8E1) else ArenaPalette.TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Recessed Clash-style slot card for the 4 bottom equipment slots on Home
 * (reimagining Clash Royale's 4 Chest Slots as active TecnoFerrari Loadout Slots).
 */
@Composable
fun LoadoutChestSlot(
    categoryLabel: String,
    itemLabel: String,
    rarityColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    preview: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color(0xCC0D223C),
        border = BorderStroke(1.8.dp, rarityColor.copy(alpha = 0.90f)),
        modifier = modifier.height(104.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 5.dp),
        ) {
            Text(
                text = categoryLabel,
                color = ArenaPalette.TextSecondary,
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp,
                maxLines = 1,
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 3.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0A1728))
                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(8.dp)),
            ) {
                preview()
            }
            Text(
                text = itemLabel,
                color = ArenaPalette.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun ClashResourcePill(
    value: String,
    borderColor: Color,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF0B1829),
        border = BorderStroke(1.5.dp, borderColor),
        modifier = modifier.height(30.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 8.dp),
        ) {
            icon()
            Text(
                text = value,
                color = ArenaPalette.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
            )
        }
    }
}
