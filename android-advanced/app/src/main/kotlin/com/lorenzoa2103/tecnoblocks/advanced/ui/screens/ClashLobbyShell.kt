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

enum class LobbyTab(val label: String) {
    SHOP("SHOP"),
    HOME("GIOCA"),
    CLIMB("SCALATA"),
}

/**
 * Edge-to-edge Clash-Royale-inspired lobby shell with persistent top resource bar
 * (TecnoFerrari logo, Piastrelle Digitali TF balance, total stars, Settings button)
 * and 3-tab bottom bar extending cleanly behind the navigation bar.
 */
@Composable
fun ClashLobbyShell(
    activeTab: LobbyTab,
    onSelectTab: (LobbyTab) -> Unit,
    progress: PlayerProgressState,
    onOpenSettings: () -> Unit,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        containerColor = ArenaPalette.Obsidian,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ArenaPalette.SteelBg)
                    .statusBarsPadding(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    // TecnoFerrari logo plate
                    Surface(
                        color = ArenaPalette.LogoPlate,
                        shape = RoundedCornerShape(7.dp),
                        modifier = Modifier
                            .height(30.dp)
                            .width(92.dp),
                    ) {
                        Image(
                            painter = painterResource(R.drawable.tf_logo),
                            contentDescription = "TecnoFerrari",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Stars counter pill
                    Surface(
                        color = ArenaPalette.CardBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ArenaPalette.CardBorder),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        ) {
                            StarGlyph(filled = true, size = 14.dp)
                            Text(
                                text = "${progress.totalStars}/${progress.maxPossibleStars}",
                                color = ArenaPalette.GoldLight,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }

                    // Digital Ceramic Tiles balance pill
                    Surface(
                        color = ArenaPalette.CardBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFF00838F)),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        ) {
                            DigitalTileIcon(size = 16.dp)
                            Text(
                                text = progress.tilesBalance.toString(),
                                color = ArenaPalette.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }

                    // Settings & quick loadout button
                    Surface(
                        onClick = onOpenSettings,
                        color = ArenaPalette.CardBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ArenaPalette.CardBorder),
                        modifier = Modifier.size(34.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            GearIcon(size = 18.dp)
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(ArenaPalette.Crimson, ArenaPalette.CrimsonBright, ArenaPalette.Gold),
                            ),
                        ),
                )
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF171820)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.5.dp)
                        .background(ArenaPalette.CardBorder),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LobbyNavItem(
                        tab = LobbyTab.SHOP,
                        selected = activeTab == LobbyTab.SHOP,
                        onClick = { onSelectTab(LobbyTab.SHOP) },
                        modifier = Modifier.weight(1f),
                    )
                    LobbyNavItem(
                        tab = LobbyTab.HOME,
                        selected = activeTab == LobbyTab.HOME,
                        onClick = { onSelectTab(LobbyTab.HOME) },
                        modifier = Modifier.weight(1.2f),
                    )
                    LobbyNavItem(
                        tab = LobbyTab.CLIMB,
                        selected = activeTab == LobbyTab.CLIMB,
                        onClick = { onSelectTab(LobbyTab.CLIMB) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        content = content,
    )
}

@Composable
private fun LobbyNavItem(
    tab: LobbyTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgBrush = if (selected) {
        Brush.verticalGradient(
            if (tab == LobbyTab.HOME) listOf(ArenaPalette.CrimsonBright, ArenaPalette.Crimson)
            else listOf(Color(0xFF33384A), Color(0xFF232632)),
        )
    } else {
        Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
    }
    val borderColor = when {
        selected && tab == LobbyTab.HOME -> ArenaPalette.Gold
        selected -> ArenaPalette.CrimsonBright
        else -> Color.Transparent
    }
    val contentColor = if (selected) ArenaPalette.White else ArenaPalette.TextMuted

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgBrush)
            .then(
                if (selected) Modifier.background(Color.Transparent) else Modifier,
            )
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
    ) {
        when (tab) {
            LobbyTab.SHOP -> NavIconShop(contentColor, size = 21.dp)
            LobbyTab.HOME -> NavIconPlay(if (selected) ArenaPalette.GoldLight else contentColor, size = 22.dp)
            LobbyTab.CLIMB -> NavIconClimb(contentColor, size = 21.dp)
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = tab.label,
            color = contentColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.8.sp,
        )
        if (selected) {
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .width(24.dp)
                    .height(2.5.dp)
                    .background(borderColor, RoundedCornerShape(2.dp)),
            )
        }
    }
}
