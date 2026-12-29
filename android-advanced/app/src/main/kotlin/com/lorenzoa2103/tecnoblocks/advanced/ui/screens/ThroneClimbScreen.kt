package com.lorenzoa2103.tecnoblocks.advanced.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lorenzoa2103.tecnoblocks.advanced.model.CampaignLevel
import com.lorenzoa2103.tecnoblocks.advanced.model.CampaignLevels
import com.lorenzoa2103.tecnoblocks.advanced.model.PlayerProgressState
import com.lorenzoa2103.tecnoblocks.advanced.ui.theme.ArenaPalette
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Continuous illustrated 6-biome winding S-road map inspired by the user's roadmap references:
 * Arena 1 (Green Factory Courtyard) -> Arena 2 (Cyan UV Chemical Canal & Steel Bridge) ->
 * Arena 3 (Midnight AGV Yard) -> Arena 4 (Energy Crystal Ridge) ->
 * Arena 5 (Blast Furnace Valley) -> Arena 6 (Volcanic Lava Throne Citadel).
 */
@Composable
fun ThroneClimbScreen(
    contentPadding: PaddingValues,
    progress: PlayerProgressState,
    onPlayLevel: (CampaignLevel) -> Unit,
) {
    val density = LocalDensity.current
    val dpScale = density.density
    val scrollState = rememberScrollState()
    val nodePoints = remember { RoadmapPathGeometry.nodePositions() }
    val frontier = progress.highestUnlockedLevel()
    var briefingLevel by remember { mutableStateOf<CampaignLevel?>(null) }
    var animTimeMs by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var prev = 0L
        while (true) {
            withFrameNanos { now ->
                if (prev != 0L) animTimeMs += ((now - prev) / 1_000_000f).coerceIn(0f, 50f)
                prev = now
            }
        }
    }

    // Center scroll on player's current frontier level
    LaunchedEffect(frontier) {
        val node = nodePoints.firstOrNull { it.levelNumber == frontier } ?: return@LaunchedEffect
        val targetPx = with(density) { (node.yDp - 340f).coerceAtLeast(0f).dp.toPx() }.roundToInt()
        scrollState.scrollTo(targetPx)
    }

    val topPad = contentPadding.calculateTopPadding()
    val bottomPad = contentPadding.calculateBottomPadding()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(top = topPad, bottom = bottomPad),
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val totalHeightDp = RoadmapPathGeometry.TOTAL_MAP_HEIGHT_DP.dp
        val totalHeightPx = with(density) { totalHeightDp.toPx() }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(totalHeightDp),
        ) {
            // 1. Continuous 6-Biome World Illustration + Winding S-Road Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val h = size.height
                val w = size.width

                // Blended 6-biome vertical world backdrop (top = Lava Crater, bottom = Green Factory Courtyard)
                drawRect(
                    brush = Brush.verticalGradient(
                        0.00f to Color(0xFF3E100A), // Lava Crater summit
                        0.15f to Color(0xFF6B1E0D),
                        0.28f to Color(0xFF4B2118), // Blast Furnace valley
                        0.45f to Color(0xFF281C3E), // Crystal Holographic ridge
                        0.62f to Color(0xFF132544), // Midnight AGV Rail Yard
                        0.79f to Color(0xFF265C6B), // UV Chemical Canal zone
                        0.89f to Color(0xFF4B7F36), // Green Factory Courtyard
                        1.00f to Color(0xFF396627),
                    ),
                )

                // Biome 6 (Top): Glowing molten lava rivers + obsidian cliffs
                drawLavaBiomeDetails(w, h, animTimeMs)

                // Biome 5: Foundry smoke stacks & glowing pipes
                drawFoundryDetails(w, h)

                // Biome 4: Faceted amber & violet energy crystals (inspired by reference)
                drawCrystalRidgeDetails(w, h, animTimeMs)

                // Biome 3: AGV laser guide lines & shipping containers
                drawAgvYardDetails(w, h)

                // Biome 2: Bright cyan UV chemical river slicing diagonally + bridge foundation
                val riverPath = Path().apply {
                    val ry = h * 0.785f
                    moveTo(-10f, ry - 26f)
                    cubicTo(w * 0.30f, ry + 32f, w * 0.70f, ry - 48f, w + 10f, ry + 18f)
                    lineTo(w + 10f, ry + 62f)
                    cubicTo(w * 0.70f, ry - 4f, w * 0.30f, ry + 76f, -10f, ry + 18f)
                    close()
                }
                drawPath(riverPath, Color(0xFF00ACC1))
                drawPath(riverPath, Color(0x5584FFFF), style = Stroke(width = 4f * dpScale))

                // Biome 1 (Bottom): Stylized factory courtyard trees & ceramic pallet pads
                drawCourtyardDetails(w, h)

                // Continuous Winding S-Road connecting all 18 nodes up to the Summit Citadel
                val roadPath = Path()
                nodePoints.forEachIndexed { idx, pt ->
                    val px = pt.xFraction * w
                    val py = pt.yDp * dpScale
                    if (idx == 0) {
                        roadPath.moveTo(px, py)
                    } else {
                        val prev = nodePoints[idx - 1]
                        val ppx = prev.xFraction * w
                        val ppy = prev.yDp * dpScale
                        val midY = (ppy + py) / 2f
                        roadPath.cubicTo(ppx, midY, px, midY, px, py)
                    }
                }
                // Final segment to Summit Throne Citadel
                val lastPt = nodePoints.last()
                roadPath.cubicTo(
                    lastPt.xFraction * w, lastPt.yDp * dpScale - 65f * dpScale,
                    w * 0.5f, 175f * dpScale,
                    w * 0.5f, 125f * dpScale,
                )

                // Road shadow / curb / asphalt / dashed centerline
                drawPath(roadPath, Color(0x66000000), style = Stroke(width = 34f * dpScale, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawPath(roadPath, Color(0xFFD7CCC8), style = Stroke(width = 28f * dpScale, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawPath(roadPath, Color(0xFFEFD29A), style = Stroke(width = 21f * dpScale, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawPath(
                    roadPath,
                    Color(0xFFFFFFFF).copy(alpha = 0.65f),
                    style = Stroke(
                        width = 2.6f * dpScale,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f * dpScale, 10f * dpScale)),
                    ),
                )
            }

            // 2. Royal Lava Throne Citadel Summit Card
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, start = 20.dp, end = 20.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(3.dp, ArenaPalette.GoldBright),
                    color = Color(0xEE3B1008),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .background(Brush.verticalGradient(listOf(Color(0xFF6B1E08), Color(0xFF2D0A05))))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        CrownIcon(size = 38.dp)
                        OutlinedArcadeText(
                            text = if (progress.isThroneConquered) "TRONO CONQUISTATO!" else "TRONO DI LAVA · PREMIO MITICO",
                            fontSize = 14.sp,
                            fillColor = ArenaPalette.GoldBright,
                            strokeWidthPx = 5.5f,
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Set \"Signore della Fornace\": Artiglio Magma, Sfondo Lava, Skin Ossidiana & Inno 152 BPM",
                            color = Color(0xFFFFE0B2),
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            // 3. Compact Biome Ribbon Markers along the road
            for (arenaIdx in 1..CampaignLevels.ARENA_COUNT) {
                val firstLevelOfArena = (arenaIdx - 1) * 3 + 1
                val anchorNode = nodePoints.first { it.levelNumber == firstLevelOfArena }
                val theme = CampaignLevels.arenaThemeForIndex(arenaIdx)
                val sideStart = arenaIdx % 2 == 0
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = if (sideStart) (10f * dpScale).roundToInt() else (widthPx - 148f * dpScale).roundToInt(),
                                y = ((anchorNode.yDp + 34f) * dpScale).roundToInt(),
                            )
                        }
                        .width(138.dp),
                ) {
                    Surface(
                        color = Color(0xDD0B1726),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.2.dp, ArenaPalette.Gold),
                    ) {
                        Text(
                            text = "ARENA $arenaIdx · ${theme.displayName}",
                            color = ArenaPalette.GoldLight,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            // 4. 18 3D Shield Medallions with curved 3-Star arcs (inspired by reference)
            val shieldSizePx = with(density) { 64.dp.toPx() }
            nodePoints.forEach { pt ->
                val lvl = CampaignLevels.byNumber(pt.levelNumber)
                val unlocked = progress.isLevelUnlocked(lvl.number)
                val stars = progress.starsForLevel(lvl.number)
                val isFrontier = lvl.number == frontier && unlocked && stars == 0
                val bounceY = if (isFrontier) sin(animTimeMs * 0.008f) * 4f else 0f

                Box(
                    modifier = Modifier.offset {
                        IntOffset(
                            x = (pt.xFraction * widthPx - shieldSizePx / 2f).roundToInt(),
                            y = ((pt.yDp + bounceY) * dpScale - shieldSizePx / 2f).roundToInt(),
                        )
                    },
                ) {
                    LevelShieldPin(
                        levelNumber = lvl.number,
                        unlocked = unlocked,
                        stars = stars,
                        isFrontier = isFrontier,
                        isBoss = lvl.number == CampaignLevels.TOTAL_LEVELS,
                        pulsePhase = animTimeMs,
                        onClick = { if (unlocked) briefingLevel = lvl },
                    )
                }
            }
        }
    }

    // Clash-style Level Briefing Popup on Shield Tap
    briefingLevel?.let { lvl ->
        val earned = progress.starsForLevel(lvl.number)
        Dialog(
            onDismissRequest = { briefingLevel = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f))
                    .clickable { briefingLevel = null }
                    .padding(22.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ArenaPalette.CardBg,
                    border = BorderStroke(3.dp, ArenaPalette.Gold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 350.dp)
                        .clickable(enabled = false) {},
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(18.dp)) {
                        Text("ARENA ${lvl.arenaIndex} · ${lvl.arenaTheme.displayName.uppercase()}", color = ArenaPalette.CyanUv, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedArcadeText("LIVELLO ${lvl.number}: ${lvl.title}", fontSize = 18.sp, strokeWidthPx = 6f, maxLines = 2)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (s in 1..3) StarGlyph(filled = earned >= s, size = 24.dp)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ArenaPalette.Obsidian),
                        ) {
                            ArenaMiniPreview(lvl.arenaTheme, animTimeMs)
                            SpawnerMiniPreview(lvl.spawner, animTimeMs)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(color = Color(0xFF0B1829), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, ArenaPalette.CardBorder), modifier = Modifier.fillMaxWidth()) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(10.dp)) {
                                Text("OBIETTIVO", color = ArenaPalette.TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text(lvl.objectiveSummary(), color = ArenaPalette.White, fontSize = 13.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    DigitalTileIcon(size = 13.dp)
                                    Text(
                                        text = if (earned == 0) "Bonus 1ª vittoria: +${lvl.firstClearBonusTiles} Piastrelle" else "1 Piastrella ogni 25 pt + bonus stelle",
                                        color = ArenaPalette.GoldLight,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Clash3DButton(
                            text = "GIOCA!",
                            style = ClashButtonStyle.GOLD,
                            height = 56.dp,
                            fontSize = 20.sp,
                            onClick = {
                                val target = lvl
                                briefingLevel = null
                                onPlayLevel(target)
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelShieldPin(
    levelNumber: Int,
    unlocked: Boolean,
    stars: Int,
    isFrontier: Boolean,
    isBoss: Boolean,
    pulsePhase: Float,
    onClick: () -> Unit,
) {
    val topCol = when {
        !unlocked -> Color(0xFF455061)
        stars == 3 -> Color(0xFF2ED573)
        isBoss -> Color(0xFFFF6D00)
        isFrontier -> Color(0xFFFFB300)
        else -> Color(0xFFE52E4D)
    }
    val botCol = when {
        !unlocked -> Color(0xFF232A36)
        stars == 3 -> Color(0xFF008F44)
        isBoss -> Color(0xFFB71C1C)
        isFrontier -> Color(0xFFE65100)
        else -> Color(0xFF990024)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(64.dp)
            .clickable(enabled = unlocked, onClick = onClick),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (isFrontier) {
                val r = w * (0.44f + 0.08f * sin(pulsePhase * 0.009f))
                drawCircle(ArenaPalette.GoldBright.copy(alpha = 0.36f), r, Offset(w / 2f, h * 0.44f))
            }
            // Shield banner silhouette inspired by Screenshot_000404
            val shield = Path().apply {
                moveTo(w * 0.20f, h * 0.12f)
                lineTo(w * 0.80f, h * 0.12f)
                lineTo(w * 0.80f, h * 0.54f)
                lineTo(w * 0.50f, h * 0.72f)
                lineTo(w * 0.20f, h * 0.54f)
                close()
            }
            drawPath(shield, ArenaPalette.OutlineDark, style = Stroke(width = 7f, join = StrokeJoin.Round))
            drawPath(shield, Brush.verticalGradient(listOf(topCol, botCol), h * 0.12f, h * 0.72f))
            drawPath(shield, if (unlocked) ArenaPalette.GoldLight else Color(0xFF6B778C), style = Stroke(width = 2.4f, join = StrokeJoin.Round))
            // Gloss highlight bar
            drawRoundRect(Color.White.copy(alpha = 0.25f), Offset(w * 0.26f, h * 0.17f), Size(w * 0.48f, h * 0.11f), CornerRadius(6f))
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.offset(y = (-6).dp),
        ) {
            if (isBoss) {
                CrownIcon(color = ArenaPalette.GoldBright, size = 12.dp)
            }
            OutlinedArcadeText(
                text = if (unlocked) levelNumber.toString() else "✕",
                fontSize = if (isBoss) 15.sp else 18.sp,
                fillColor = if (unlocked) Color.White else Color(0xFFB0BEC5),
                strokeWidthPx = 6f,
            )
        }

        // 3 Golden Stars tucked in a curved arc beneath the shield
        Row(
            horizontalArrangement = Arrangement.spacedBy(1.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-2).dp),
        ) {
            Box(modifier = Modifier.offset(y = (-2).dp)) { StarGlyph(filled = stars >= 1, size = 14.dp) }
            Box(modifier = Modifier.offset(y = 1.dp)) { StarGlyph(filled = stars >= 2, size = 16.dp) }
            Box(modifier = Modifier.offset(y = (-2).dp)) { StarGlyph(filled = stars >= 3, size = 14.dp) }
        }
    }
}

private fun DrawScope.drawLavaBiomeDetails(w: Float, h: Float, timeMs: Float) {
    val pulse = 0.7f + 0.3f * sin(timeMs * 0.005f)
    // Glowing volcanic magma pools on sides
    drawOval(Color(0xFFFF5722).copy(alpha = 0.75f * pulse), Offset(-20f, h * 0.06f), Size(w * 0.38f, 65f))
    drawOval(Color(0xFFFFAB00).copy(alpha = 0.85f * pulse), Offset(w * 0.72f, h * 0.11f), Size(w * 0.36f, 55f))
    // Obsidian crags
    drawCircle(Color(0xFF1E0D0B), 38f, Offset(w * 0.12f, h * 0.18f))
    drawCircle(Color(0xFF28100C), 44f, Offset(w * 0.88f, h * 0.06f))
}

private fun DrawScope.drawFoundryDetails(w: Float, h: Float) {
    drawRoundRect(Color(0xFF2E1712), Offset(w * 0.06f, h * 0.27f), Size(42f, 95f), CornerRadius(6f))
    drawCircle(Color(0xFFFF6D00).copy(alpha = 0.5f), 14f, Offset(w * 0.06f + 21f, h * 0.27f + 18f))
    drawRoundRect(Color(0xFF3A1A12), Offset(w * 0.82f, h * 0.33f), Size(50f, 80f), CornerRadius(6f))
    drawRect(Color(0xFFFF9100).copy(alpha = 0.45f), Offset(w * 0.82f, h * 0.33f + 24f), Size(50f, 5f))
}

private fun DrawScope.drawCrystalRidgeDetails(w: Float, h: Float, timeMs: Float) {
    val glow = 0.65f + 0.35f * sin(timeMs * 0.004f)
    // Violet & Amber faceted crystals inspired by Screenshot_000404
    val c1 = Path().apply {
        moveTo(w * 0.08f, h * 0.49f); lineTo(w * 0.14f, h * 0.42f); lineTo(w * 0.20f, h * 0.49f); lineTo(w * 0.14f, h * 0.53f); close()
    }
    drawPath(c1, Color(0xFFD500F9).copy(alpha = 0.78f * glow))
    drawPath(c1, Color(0xFFF3E5F5), style = Stroke(2f))
    val c2 = Path().apply {
        moveTo(w * 0.78f, h * 0.53f); lineTo(w * 0.85f, h * 0.45f); lineTo(w * 0.92f, h * 0.53f); lineTo(w * 0.85f, h * 0.57f); close()
    }
    drawPath(c2, Color(0xFFFFB300).copy(alpha = 0.78f * glow))
    drawPath(c2, Color(0xFFFFF8E1), style = Stroke(2f))
}

private fun DrawScope.drawAgvYardDetails(w: Float, h: Float) {
    drawRect(Color(0xFF1E3560), Offset(w * 0.05f, h * 0.62f), Size(68f, 34f))
    drawRect(Color(0xFF42A5F5).copy(alpha = 0.55f), Offset(w * 0.05f, h * 0.62f), Size(68f, 4f))
    drawRect(Color(0xFF283E6B), Offset(w * 0.74f, h * 0.67f), Size(72f, 36f))
    drawLine(Color(0x4400E5FF), Offset(0f, h * 0.65f), Offset(w, h * 0.65f), 2f)
}

private fun DrawScope.drawCourtyardDetails(w: Float, h: Float) {
    // Stylized rounded trees & green shrubs flanking the bottom courtyard
    val treePositions = listOf(0.12f to 0.94f, 0.86f to 0.92f, 0.14f to 0.85f, 0.88f to 0.86f)
    for ((fx, fy) in treePositions) {
        val cx = w * fx
        val cy = h * fy
        drawCircle(Color(0x44000000), 28f, Offset(cx + 4f, cy + 8f))
        drawCircle(Color(0xFF2E6B24), 26f, Offset(cx, cy))
        drawCircle(Color(0xFF5FA838), 18f, Offset(cx - 5f, cy - 6f))
    }
    // Concrete ceramic pallet stack pads
    drawRoundRect(Color(0xFFB0BEC5).copy(alpha = 0.45f), Offset(w * 0.74f, h * 0.96f), Size(54f, 22f), CornerRadius(4f))
}
