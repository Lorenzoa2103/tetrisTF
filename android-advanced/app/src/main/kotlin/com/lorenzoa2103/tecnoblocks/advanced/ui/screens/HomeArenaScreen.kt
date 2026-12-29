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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lorenzoa2103.tecnoblocks.advanced.engine.TetrominoShape
import com.lorenzoa2103.tecnoblocks.advanced.model.ArenaThemeId
import com.lorenzoa2103.tecnoblocks.advanced.model.CampaignLevels
import com.lorenzoa2103.tecnoblocks.advanced.model.PlayerProgressState
import com.lorenzoa2103.tecnoblocks.advanced.model.ShopCategory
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
 * Clash Royale-inspired Home Arena screen:
 * - Royal Throne banner / active arena title
 * - Floating 3D isometric Arena Diorama Pedestal with live animated spawner & skin + progress bar
 * - Two big glossy 3D Clash buttons side-by-side ("SCALATA!" Gold + "LIBERA!" Cyan)
 * - Four recessed Loadout Slots below (Machine, Arena, Blocks, Music)
 */
@Composable
fun HomeArenaScreen(
    contentPadding: PaddingValues,
    progress: PlayerProgressState,
    onPlayFreePlay: () -> Unit,
    onContinueClimb: (Int) -> Unit,
    onOpenShopCategory: (ShopCategory) -> Unit,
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
    val music = progress.loadout.musicTrack
    val colors = arenaColorsFor(theme)
    val clearedLevels = progress.levelStars.count { it.value >= 1 }
    val climbFraction = (clearedLevels.toFloat() / CampaignLevels.TOTAL_LEVELS).coerceIn(0f, 1f)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        // Crown Pass-style top banner
        Surface(
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(2.dp, ArenaPalette.OutlineDark),
            color = if (progress.isThroneConquered) Color(0xFF4F2B00) else Color(0xFF1A2D46),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            if (progress.isThroneConquered) {
                                listOf(ArenaPalette.GoldDark, Color(0xFF8C3B00), ArenaPalette.GoldDark)
                            } else {
                                listOf(ArenaPalette.Crimson, Color(0xFF561028), Color(0xFF132C4A))
                            },
                        ),
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Surface(
                    color = ArenaPalette.Gold,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.5.dp, ArenaPalette.OutlineDark),
                    modifier = Modifier.size(34.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CrownIcon(color = Color(0xFF4A2800), size = 22.dp)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    OutlinedArcadeText(
                        text = if (progress.isThroneConquered) "TRONO CONQUISTATO!" else "ARENA ${frontierInfo.arenaIndex} · ${frontierInfo.arenaTheme.displayName.uppercase()}",
                        fontSize = 11.sp,
                        fillColor = ArenaPalette.GoldLight,
                        strokeWidthPx = 4f,
                        modifier = Modifier.align(Alignment.Start),
                    )
                    Text(
                        text = if (progress.isThroneConquered) "Set Mitico Signore della Fornace sbloccato" else "Prossima sfida: Liv. $frontierLevel — ${frontierInfo.title}",
                        color = Color(0xFFE8EEF5),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3D Floating Isometric Diorama Pedestal
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(238.dp),
        ) {
            // Soft ground shadow under floating pedestal
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(0.86f)
                    .height(22.dp)
                    .background(Color(0x55000000), RoundedCornerShape(50)),
            )

            // Outer 3D pedestal base slab
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(ArenaPalette.OutlineDark)
                    .padding(3.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(19.dp))
                        .background(Color(0xFF1A2535)),
                ) {
                    // Live Animated Arena Showcase
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(topStart = 19.dp, topEnd = 19.dp)),
                    ) {
                        drawArenaBackdrop(
                            theme = theme,
                            width = size.width,
                            height = size.height,
                            bannerBottom = 0f,
                            bayTop = size.height * 0.90f,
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
                            gridLeft = size.width * 0.12f,
                            gridWidth = size.width * 0.76f,
                            gridTop = size.height * 0.25f,
                            bayTop = size.height * 0.92f,
                            blockSize = size.width * 0.082f,
                            armBasePoint = Point2D(size.width * 0.80f, 22f * density),
                            armUpperLength = size.width * 0.28f,
                            armForeLength = size.width * 0.26f,
                            armGripperLength = 12f * density,
                        )
                        val cycle = ((animTimeMs * 0.00055f) % 1f)
                        val tx = size.width * (0.5f + 0.17f * sin(animTimeMs * 0.0019f))
                        val ty = size.height * (0.48f + 0.05f * sin(animTimeMs * 0.0029f))
                        val pIdx = ((animTimeMs / 2800f).toInt()) % TetrominoShape.COUNT

                        drawSpawnerMachine(spawner, fakeLayout, Point2D(tx, ty), 0.22f, true, cycle, animTimeMs, scratchPath)
                        drawSkinnedShapeCentered(TetrominoShape.MATRICES[pIdx], pIdx, tx, ty + 18f * density, 22f * density, skin, animTimeMs, scratchPath)

                        if (theme == ArenaThemeId.LAVA_THRONE) {
                            drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color(0x88FF6D00))), Offset(0f, size.height - 40f * density), Size(size.width, 40f * density))
                        }
                        drawRect(colors.accentBar, Offset(0f, size.height - 4f * density), Size(size.width, 4f * density))
                    }

                    // Embedded Trophy / Climb progress bar on front lip of pedestal
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .background(Brush.verticalGradient(listOf(Color(0xFF283A52), Color(0xFF141E2B))))
                            .padding(horizontal = 12.dp),
                    ) {
                        StarGlyph(filled = true, size = 15.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF0A1421)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(climbFraction.coerceAtLeast(0.05f))
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Brush.horizontalGradient(listOf(ArenaPalette.CyanUv, ArenaPalette.GoldBright))),
                            )
                        }
                        Text(
                            text = "$clearedLevels/${CampaignLevels.TOTAL_LEVELS}",
                            color = ArenaPalette.GoldLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // TWO BIG SIDE-BY-SIDE 3D CLASH BUTTONS ("Battle" GOLD + "Party!" CYAN)
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Clash3DButton(
                text = "SCALATA!",
                subtitle = "Liv. $frontierLevel/${CampaignLevels.TOTAL_LEVELS}",
                style = ClashButtonStyle.GOLD,
                height = 70.dp,
                fontSize = 19.sp,
                onClick = { onContinueClimb(frontierLevel) },
                modifier = Modifier.weight(1f),
            )
            Clash3DButton(
                text = "LIBERA!",
                subtitle = "Infinita · +Piastrelle",
                style = ClashButtonStyle.CYAN,
                height = 70.dp,
                fontSize = 19.sp,
                onClick = onPlayFreePlay,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4 Recessed Loadout Slots (reimagining Clash Royale's 4 Chest Slots)
        Row(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            LoadoutChestSlot(
                categoryLabel = "MACCHINA",
                itemLabel = shortSpawner(spawner),
                rarityColor = Color(spawner.rarity.colorArgb),
                onClick = { onOpenShopCategory(ShopCategory.SPAWNER) },
                modifier = Modifier.weight(1f),
            ) {
                SpawnerMiniPreview(spawner, animTimeMs)
            }
            LoadoutChestSlot(
                categoryLabel = "ARENA",
                itemLabel = shortArena(theme),
                rarityColor = Color(theme.rarity.colorArgb),
                onClick = { onOpenShopCategory(ShopCategory.ARENA) },
                modifier = Modifier.weight(1f),
            ) {
                ArenaMiniPreview(theme, animTimeMs)
            }
            LoadoutChestSlot(
                categoryLabel = "PEZZI",
                itemLabel = shortSkin(skin.displayName),
                rarityColor = Color(skin.rarity.colorArgb),
                onClick = { onOpenShopCategory(ShopCategory.BLOCK_SKIN) },
                modifier = Modifier.weight(1f),
            ) {
                SkinMiniPreview(skin, animTimeMs)
            }
            LoadoutChestSlot(
                categoryLabel = "MUSICA",
                itemLabel = "${music.bpm} BPM",
                rarityColor = Color(music.rarity.colorArgb),
                onClick = { onOpenShopCategory(ShopCategory.MUSIC) },
                modifier = Modifier.weight(1f),
            ) {
                MusicMiniPreview(music, animTimeMs)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Scorri a sinistra per lo Shop · a destra per la Scalata al Trono",
            color = ArenaPalette.TextMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

private fun shortSpawner(spawner: SpawnerId): String = when (spawner) {
    SpawnerId.CLASSIC_ARM -> "Braccio TF"
    SpawnerId.DIGITAL_PRINTER -> "Stampante"
    SpawnerId.OVERHEAD_CRANE -> "Carroponte"
    SpawnerId.CYBER_TWIN_ARM -> "Cyber-Arm"
    SpawnerId.HYDRAULIC_PRESS -> "Pressa"
    SpawnerId.ROYAL_MAGMA_CLAW -> "Magma Claw"
}

private fun shortArena(arena: ArenaThemeId): String = when (arena) {
    ArenaThemeId.PALLET_BAY -> "Reparto"
    ArenaThemeId.DIGITAL_PRINT_LAB -> "Stampa UV"
    ArenaThemeId.AGV_WAREHOUSE -> "AGV Yard"
    ArenaThemeId.HOLO_CELL -> "Cella Holo"
    ArenaThemeId.BLAST_FURNACE -> "Altoforno"
    ArenaThemeId.LAVA_THRONE -> "Lava 1200°"
}

private fun shortSkin(name: String): String = name.substringBefore(" ")
