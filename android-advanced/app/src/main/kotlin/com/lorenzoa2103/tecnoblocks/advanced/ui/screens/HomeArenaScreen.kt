package com.lorenzoa2103.tecnoblocks.advanced.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lorenzoa2103.tecnoblocks.advanced.engine.TetrominoShape
import com.lorenzoa2103.tecnoblocks.advanced.model.ArenaThemeId
import com.lorenzoa2103.tecnoblocks.advanced.model.CampaignLevels
import com.lorenzoa2103.tecnoblocks.advanced.model.PlayerProgressState
import com.lorenzoa2103.tecnoblocks.advanced.model.SpawnerId
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.ArenaLayoutMetrics
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.Point2D
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.arenaColorsFor
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.drawArenaBackdrop
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.drawSkinnedShapeCentered
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.drawSpawnerMachine
import com.lorenzoa2103.tecnoblocks.advanced.ui.theme.ArenaPalette
import kotlin.math.sin

/**
 * Center Clash-Royale-inspired Home screen showcasing a live animated preview
 * of the player's equipped Arena, Spawner machine, and Block Skin.
 */
@Composable
fun HomeArenaScreen(
    contentPadding: PaddingValues,
    progress: PlayerProgressState,
    onPlayFreePlay: () -> Unit,
    onContinueClimb: (Int) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val frontierLevel = progress.highestUnlockedLevel()
    val frontierInfo = CampaignLevels.byNumber(frontierLevel)
    var animTimeMs by remember { mutableFloatStateOf(0f) }
    val scratchPath = remember { Path() }
    val lavaPath = remember { Path() }

    LaunchedEffect(Unit) {
        var prev = 0L
        while (true) {
            withFrameNanos { now ->
                if (prev != 0L) {
                    animTimeMs += ((now - prev) / 1_000_000f).coerceIn(0f, 50f)
                }
                prev = now
            }
        }
    }

    val theme = progress.loadout.arena
    val spawner = progress.loadout.spawner
    val skin = progress.loadout.blockSkin
    val colors = arenaColorsFor(theme)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        // Crown banner when player has conquered Level 18
        if (progress.isThroneConquered) {
            Surface(
                color = Color(0xFF2B1D06),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, ArenaPalette.Gold),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    CrownIcon(size = 20.dp)
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text(
                        text = "SIGNORE DELLA FORNACE · TRONO CONQUISTATO",
                        color = ArenaPalette.GoldLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                    )
                }
            }
        }

        // Title block
        Text(
            text = "TECNOBLOCKS ARENA",
            color = ArenaPalette.White,
            fontSize = 23.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.4.sp,
        )
        Text(
            text = theme.displayName.uppercase(),
            color = colors.accentBar,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Live animated mini-arena preview card
        Surface(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(2.dp, colors.cardBorder),
            color = colors.gridBorder,
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp)),
            ) {
                drawArenaBackdrop(
                    theme = theme,
                    width = size.width,
                    height = size.height,
                    bannerBottom = 0f,
                    bayTop = size.height * 0.88f,
                    timeMs = animTimeMs,
                    lavaPath = lavaPath,
                )

                val fakeLayout = ArenaLayoutMetrics.calculate(
                    width = size.width,
                    height = size.height * 2.2f,
                    density = density,
                    topInsetPx = 0f,
                    bottomInsetPx = 0f,
                ).copy(
                    bannerBottom = 4f * density,
                    gridLeft = size.width * 0.14f,
                    gridWidth = size.width * 0.72f,
                    gridTop = size.height * 0.24f,
                    bayTop = size.height * 0.90f,
                    blockSize = (size.width * 0.082f),
                    armBasePoint = Point2D(size.width * 0.82f, 22f * density),
                    armUpperLength = size.width * 0.28f,
                    armForeLength = size.width * 0.26f,
                    armGripperLength = 12f * density,
                )

                val cycle = ((animTimeMs * 0.00055f) % 1f)
                val targetX = size.width * (0.5f + 0.18f * sin(animTimeMs * 0.002f))
                val targetY = size.height * (0.46f + 0.06f * sin(animTimeMs * 0.003f))
                val pieceIdx = ((animTimeMs / 2800f).toInt()) % TetrominoShape.COUNT

                drawSpawnerMachine(
                    spawner = spawner,
                    layout = fakeLayout,
                    target = Point2D(targetX, targetY),
                    gripOpen = 0.2f,
                    isSpawning = true,
                    spawnProgress = cycle,
                    timeMs = animTimeMs,
                    scratchPath = scratchPath,
                )

                drawSkinnedShapeCentered(
                    shape = TetrominoShape.MATRICES[pieceIdx],
                    shapeId = pieceIdx,
                    centerX = targetX,
                    centerY = targetY + 18f * density,
                    blockSize = 22f * density,
                    skin = skin,
                    timeMs = animTimeMs,
                    scratchPath = scratchPath,
                )

                // Decorative pedestal strip at bottom
                drawRect(
                    color = colors.accentBar.copy(alpha = 0.85f),
                    topLeft = Offset(0f, size.height - 6f * density),
                    size = Size(size.width, 6f * density),
                )
                if (theme == ArenaThemeId.LAVA_THRONE) {
                    drawRect(
                        Brush.verticalGradient(listOf(Color.Transparent, Color(0x88FF6D00))),
                        Offset(0f, size.height - 46f * density),
                        Size(size.width, 46f * density),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Quick stats row (High Score + Progress)
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            HomeStatCard(
                label = "RECORD LIBERO",
                value = progress.highScore.toString(),
                valueColor = ArenaPalette.GoldLight,
                modifier = Modifier.weight(1f),
            )
            HomeStatCard(
                label = "SCALATA AL TRONO",
                value = "LIV. $frontierLevel/${CampaignLevels.TOTAL_LEVELS}",
                valueColor = ArenaPalette.CyanUv,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Quick equipped loadout summary (tap opens Settings/Loadout sheet)
        Surface(
            onClick = onOpenSettings,
            color = ArenaPalette.CardBg,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, ArenaPalette.CardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "EQUIPAGGIAMENTO ATTIVO",
                        color = ArenaPalette.TextMuted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                    )
                    Text(
                        text = "${shortSpawner(spawner)} · ${skin.displayName}",
                        color = ArenaPalette.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "♪ ${progress.loadout.musicTrack.displayName} (${progress.loadout.musicTrack.bpm} BPM)",
                        color = ArenaPalette.TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = "CAMBIA",
                    color = ArenaPalette.GoldLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Primary CTA — Free Play
        Button(
            onClick = onPlayFreePlay,
            colors = ButtonDefaults.buttonColors(
                containerColor = ArenaPalette.Crimson,
                contentColor = ArenaPalette.White,
            ),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(2.dp, ArenaPalette.Gold),
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "GIOCA PARTITA LIBERA",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                )
                Text(
                    text = "Infinita · 1 Piastrella ogni 25 pt",
                    color = ArenaPalette.GoldLight,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Secondary CTA — Continue Throne Climb
        OutlinedButton(
            onClick = { onContinueClimb(frontierLevel) },
            border = BorderStroke(1.5.dp, ArenaPalette.CyanUv),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        ) {
            Text(
                text = "CONTINUA SCALATA · LIV. $frontierLevel (${frontierInfo.title})",
                color = ArenaPalette.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun HomeStatCard(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = ArenaPalette.CardBg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ArenaPalette.CardBorder),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
        ) {
            Text(
                text = label,
                color = ArenaPalette.TextMuted,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                color = valueColor,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

private fun shortSpawner(spawner: SpawnerId): String = when (spawner) {
    SpawnerId.CLASSIC_ARM -> "Braccio TF"
    SpawnerId.DIGITAL_PRINTER -> "Stampante Rulli"
    SpawnerId.OVERHEAD_CRANE -> "Carroponte"
    SpawnerId.CYBER_TWIN_ARM -> "Cyber-Titanio"
    SpawnerId.HYDRAULIC_PRESS -> "Pressa Vapore"
    SpawnerId.ROYAL_MAGMA_CLAW -> "Artiglio Magma"
}
