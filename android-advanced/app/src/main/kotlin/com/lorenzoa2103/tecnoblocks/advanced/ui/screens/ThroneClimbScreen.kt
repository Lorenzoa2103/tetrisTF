package com.lorenzoa2103.tecnoblocks.advanced.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lorenzoa2103.tecnoblocks.advanced.model.ArenaThemeId
import com.lorenzoa2103.tecnoblocks.advanced.model.CampaignLevel
import com.lorenzoa2103.tecnoblocks.advanced.model.CampaignLevels
import com.lorenzoa2103.tecnoblocks.advanced.model.PlayerProgressState
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.arenaColorsFor
import com.lorenzoa2103.tecnoblocks.advanced.ui.theme.ArenaPalette

private sealed class ClimbRowItem(val key: String, val type: String) {
    data object MythicSummit : ClimbRowItem("mythic_summit", "summit")
    data class ArenaHeader(val arenaIndex: Int, val theme: ArenaThemeId) : ClimbRowItem("arena_$arenaIndex", "arena")
    data class LevelNode(val level: CampaignLevel) : ClimbRowItem("level_${level.number}", "level")
}

/**
 * Vertical Clash-Royale-style "Scalata al Trono" path ascending from Arena 1 (bottom)
 * to the 1200°C Lava Throne & Mythic Set (top).
 */
@Composable
fun ThroneClimbScreen(
    contentPadding: PaddingValues,
    progress: PlayerProgressState,
    onPlayLevel: (CampaignLevel) -> Unit,
) {
    val rows = buildList {
        add(ClimbRowItem.MythicSummit)
        for (arena in CampaignLevels.ARENA_COUNT downTo 1) {
            add(ClimbRowItem.ArenaHeader(arena, CampaignLevels.arenaThemeForIndex(arena)))
            CampaignLevels.levelsForArena(arena).sortedByDescending { it.number }.forEach { lvl ->
                add(ClimbRowItem.LevelNode(lvl))
            }
        }
    }

    val frontier = progress.highestUnlockedLevel()
    val listState = rememberLazyListState()

    // Scroll smoothly so the player's current frontier level is centered when opening the map
    LaunchedEffect(frontier) {
        val targetIdx = rows.indexOfFirst { it is ClimbRowItem.LevelNode && it.level.number == frontier }
        if (targetIdx >= 0) {
            listState.scrollToItem((targetIdx - 2).coerceAtLeast(0))
        }
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(
            start = 14.dp,
            end = 14.dp,
            top = contentPadding.calculateTopPadding() + 10.dp,
            bottom = contentPadding.calculateBottomPadding() + 20.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(
            items = rows,
            key = { it.key },
            contentType = { it.type },
        ) { item ->
            when (item) {
                ClimbRowItem.MythicSummit -> MythicSummitCard(conquered = progress.isThroneConquered)
                is ClimbRowItem.ArenaHeader -> ArenaBannerHeader(item.arenaIndex, item.theme)
                is ClimbRowItem.LevelNode -> {
                    val lvl = item.level
                    val unlocked = progress.isLevelUnlocked(lvl.number)
                    val stars = progress.starsForLevel(lvl.number)
                    val isFrontier = lvl.number == frontier && unlocked && stars == 0
                    LevelNodeCard(
                        level = lvl,
                        unlocked = unlocked,
                        stars = stars,
                        isFrontier = isFrontier,
                        onPlay = { onPlayLevel(lvl) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MythicSummitCard(conquered: Boolean) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, ArenaPalette.Gold),
        color = Color(0xFF2B120C),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF3A1109), Color(0xFF6B1E08), Color(0xFF3A1109)),
                    ),
                )
                .padding(14.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                CrownIcon(size = 34.dp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (conquered) "SET MITICO SBLOCCATO!" else "PREMIO FINALE · LIVELLO 18",
                    color = ArenaPalette.GoldLight,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Set \"Signore della Fornace\": Artiglio Magma & Oro, Trono di Lava 1200°C, Skin Ossidiana & Oro Fuso e Inno Finale 152 BPM.",
                    color = ArenaPalette.TextSecondary,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun ArenaBannerHeader(arenaIndex: Int, theme: ArenaThemeId) {
    val colors = arenaColorsFor(theme)
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.bannerBg,
        border = BorderStroke(1.5.dp, colors.accentBar),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Column {
                Text(
                    text = "ARENA $arenaIndex",
                    color = colors.accentBar,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                )
                Text(
                    text = theme.displayName,
                    color = ArenaPalette.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Text(
                text = theme.defaultSpawner.displayName,
                color = ArenaPalette.TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun LevelNodeCard(
    level: CampaignLevel,
    unlocked: Boolean,
    stars: Int,
    isFrontier: Boolean,
    onPlay: () -> Unit,
) {
    val colors = arenaColorsFor(level.arenaTheme)
    val alignBias = when (level.number % 3) {
        0 -> Alignment.CenterEnd
        2 -> Alignment.CenterStart
        else -> Alignment.Center
    }

    Box(
        contentAlignment = alignBias,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (unlocked) ArenaPalette.CardBg else Color(0xFF191A20),
            border = BorderStroke(
                width = if (isFrontier) 2.2.dp else 1.2.dp,
                color = when {
                    isFrontier -> ArenaPalette.Gold
                    stars == 3 -> ArenaPalette.Emerald
                    unlocked -> colors.accentBar.copy(alpha = 0.75f)
                    else -> Color(0xFF2B2E38)
                },
            ),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clickable(enabled = unlocked, onClick = onPlay),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                // Number medallion
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            if (unlocked) colors.accentBar else Color(0xFF2D303A),
                            CircleShape,
                        ),
                ) {
                    Text(
                        text = level.number.toString(),
                        color = if (unlocked) ArenaPalette.White else ArenaPalette.TextMuted,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = level.title,
                            color = if (unlocked) ArenaPalette.White else ArenaPalette.TextMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        if (level.number == CampaignLevels.TOTAL_LEVELS) {
                            CrownIcon(size = 14.dp)
                        }
                    }
                    Text(
                        text = level.objectiveSummary(),
                        color = if (unlocked) ArenaPalette.TextSecondary else ArenaPalette.TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        for (s in 1..3) {
                            StarGlyph(filled = stars >= s, size = 13.dp)
                        }
                        if (stars == 0 && unlocked) {
                            Spacer(modifier = Modifier.width(6.dp))
                            DigitalTileIcon(size = 11.dp)
                            Text(
                                text = "+${level.firstClearBonusTiles}",
                                color = ArenaPalette.GoldLight,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                if (unlocked) {
                    Button(
                        onClick = onPlay,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFrontier) ArenaPalette.Crimson else ArenaPalette.CardHighlight,
                        ),
                        shape = RoundedCornerShape(9.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(34.dp),
                    ) {
                        Text(
                            text = if (stars > 0) "RIGIOCA" else "SFIDA",
                            color = ArenaPalette.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                } else {
                    Text(
                        text = "BLOCCATO",
                        color = ArenaPalette.TextMuted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
