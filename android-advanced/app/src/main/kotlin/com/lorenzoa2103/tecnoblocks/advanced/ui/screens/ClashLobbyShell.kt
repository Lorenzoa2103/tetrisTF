package com.lorenzoa2103.tecnoblocks.advanced.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lorenzoa2103.tecnoblocks.advanced.R
import com.lorenzoa2103.tecnoblocks.advanced.model.PlayerProgressState
import com.lorenzoa2103.tecnoblocks.advanced.ui.theme.ArenaPalette

enum class LobbyTab(val pageIndex: Int, val label: String) {
    SHOP(0, "SHOP"),
    HOME(1, "GIOCA"),
    CLIMB(2, "SCALATA"),
    ;

    companion object {
        fun fromPage(page: Int): LobbyTab = entries.firstOrNull { it.pageIndex == page } ?: HOME
    }
}

/**
 * Edge-to-edge Clash Royale-styled lobby shell with:
 * - Ceramic quilted blue-steel diamond backdrop
 * - 2-tier glossy top resource & profile bar
 * - Smooth swipeable HorizontalPager (SHOP <-> GIOCA <-> SCALATA)
 * - Expanding 3-tab bottom bar with "< GIOCA >" swipe affordance
 */
@Composable
fun ClashLobbyShell(
    pagerState: PagerState,
    onSelectTab: (LobbyTab) -> Unit,
    progress: PlayerProgressState,
    onOpenSettings: () -> Unit,
    pageContent: @Composable (page: Int, innerPadding: PaddingValues) -> Unit,
) {
    val activeTab = LobbyTab.fromPage(pagerState.currentPage)

    Scaffold(
        containerColor = ArenaPalette.RoyaleBlueDeep,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(ArenaPalette.RoyaleHeaderBar, ArenaPalette.RoyaleHeaderTop)),
                    )
                    .statusBarsPadding(),
            ) {
                // Tier 1: Stars, Piastrelle Digitali TF, Menu Button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    ClashResourcePill(
                        value = "${progress.totalStars}/${progress.maxPossibleStars}",
                        borderColor = ArenaPalette.Gold,
                        icon = { StarGlyph(filled = true, size = 15.dp) },
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    ClashResourcePill(
                        value = progress.tilesBalance.toString(),
                        borderColor = ArenaPalette.CyanUv,
                        icon = { DigitalTileIcon(size = 16.dp) },
                    )
                    // 3D Square Menu / Settings button
                    Surface(
                        onClick = onOpenSettings,
                        color = Color(0xFF28486E),
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.8.dp, ArenaPalette.OutlineDark),
                        modifier = Modifier.size(34.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            GearIcon(color = ArenaPalette.White, size = 18.dp)
                        }
                    }
                }

                // Tier 2: TecnoFerrari Plate + Trophy/Record Strip + Crown Status
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Surface(
                        color = ArenaPalette.LogoPlate,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.2.dp, ArenaPalette.OutlineDark),
                        modifier = Modifier
                            .height(26.dp)
                            .width(86.dp),
                    ) {
                        Image(
                            painter = painterResource(R.drawable.tf_logo),
                            contentDescription = "TecnoFerrari",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp),
                        )
                    }

                    Surface(
                        color = Color(0xFF0A182B),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ArenaPalette.CardBorder),
                        modifier = Modifier.weight(1f).height(26.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                if (progress.isThroneConquered) {
                                    CrownIcon(size = 14.dp)
                                }
                                Text(
                                    text = if (progress.isThroneConquered) "CAMPIONE" else "RECORD",
                                    color = if (progress.isThroneConquered) ArenaPalette.GoldLight else ArenaPalette.TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.6.sp,
                                )
                            }
                            Text(
                                text = "${progress.highScore} PT",
                                color = ArenaPalette.GoldBright,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(ArenaPalette.OutlineDark, ArenaPalette.CrimsonBright, ArenaPalette.Gold, ArenaPalette.OutlineDark),
                            ),
                        ),
                )
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0D2036)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp)
                        .background(ArenaPalette.OutlineDark),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ClashNavButton(
                        tab = LobbyTab.SHOP,
                        selected = activeTab == LobbyTab.SHOP,
                        onClick = { onSelectTab(LobbyTab.SHOP) },
                        modifier = Modifier.weight(if (activeTab == LobbyTab.SHOP) 1.38f else 1f),
                    )
                    ClashNavButton(
                        tab = LobbyTab.HOME,
                        selected = activeTab == LobbyTab.HOME,
                        onClick = { onSelectTab(LobbyTab.HOME) },
                        modifier = Modifier.weight(if (activeTab == LobbyTab.HOME) 1.48f else 1f),
                    )
                    ClashNavButton(
                        tab = LobbyTab.CLIMB,
                        selected = activeTab == LobbyTab.CLIMB,
                        onClick = { onSelectTab(LobbyTab.CLIMB) },
                        modifier = Modifier.weight(if (activeTab == LobbyTab.CLIMB) 1.38f else 1f),
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clashDiamondBackdrop(),
        ) {
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                pageContent(page, innerPadding)
            }
        }
    }
}

@Composable
private fun ClashNavButton(
    tab: LobbyTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgBrush = if (selected) {
        Brush.verticalGradient(listOf(Color(0xFF39699E), Color(0xFF20426B)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF152C47), Color(0xFF0E2036)))
    }
    val topAccent = when {
        selected && tab == LobbyTab.HOME -> ArenaPalette.GoldBright
        selected && tab == LobbyTab.SHOP -> ArenaPalette.CyanUv
        selected && tab == LobbyTab.CLIMB -> ArenaPalette.CrimsonBright
        else -> Color.Transparent
    }
    val iconColor = if (selected) ArenaPalette.GoldBright else ArenaPalette.TextMuted

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .height(if (selected) 58.dp else 50.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) ArenaPalette.OutlineDark else Color.Transparent)
            .padding(if (selected) 2.dp else 0.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgBrush)
            .clickable(onClick = onClick),
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(2.5.dp)
                    .background(topAccent, RoundedCornerShape(2.dp)),
            )
            Spacer(modifier = Modifier.height(3.dp))
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (selected && tab != LobbyTab.SHOP) {
                Text("‹", color = Color(0xAAFFFFFF), fontSize = 14.sp, fontWeight = FontWeight.Black)
            }
            when (tab) {
                LobbyTab.SHOP -> NavIconShop(iconColor, size = if (selected) 23.dp else 20.dp)
                LobbyTab.HOME -> NavIconPlay(iconColor, size = if (selected) 24.dp else 20.dp)
                LobbyTab.CLIMB -> NavIconClimb(iconColor, size = if (selected) 23.dp else 20.dp)
            }
            if (selected && tab != LobbyTab.CLIMB) {
                Text("›", color = Color(0xAAFFFFFF), fontSize = 14.sp, fontWeight = FontWeight.Black)
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        OutlinedArcadeText(
            text = tab.label,
            fontSize = if (selected) 11.sp else 9.sp,
            fillColor = if (selected) ArenaPalette.White else ArenaPalette.TextSecondary,
            strokeWidthPx = if (selected) 5f else 3f,
            letterSpacing = 0.5.sp,
        )
    }
}
