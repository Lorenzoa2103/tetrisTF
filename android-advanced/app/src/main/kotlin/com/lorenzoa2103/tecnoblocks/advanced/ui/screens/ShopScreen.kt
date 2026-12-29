package com.lorenzoa2103.tecnoblocks.advanced.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lorenzoa2103.tecnoblocks.advanced.engine.TetrominoShape
import com.lorenzoa2103.tecnoblocks.advanced.model.ArenaThemeId
import com.lorenzoa2103.tecnoblocks.advanced.model.BlockSkinId
import com.lorenzoa2103.tecnoblocks.advanced.model.MusicTrackId
import com.lorenzoa2103.tecnoblocks.advanced.model.PlayerProgressState
import com.lorenzoa2103.tecnoblocks.advanced.model.Rarity
import com.lorenzoa2103.tecnoblocks.advanced.model.ShopCategory
import com.lorenzoa2103.tecnoblocks.advanced.model.SpawnerId
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.ArenaLayoutMetrics
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.Point2D
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.arenaColorsFor
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.drawArenaBackdrop
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.drawSkinnedShapeCentered
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.drawSpawnerMachine
import com.lorenzoa2103.tecnoblocks.advanced.ui.theme.ArenaPalette

/**
 * 4-category Shop screen using LazyColumn with explicit primitive keys and contentTypes
 * (per jetpack-compose-performance).
 */
@Composable
fun ShopScreen(
    contentPadding: PaddingValues,
    progress: PlayerProgressState,
    onBuySpawner: (SpawnerId) -> Unit,
    onEquipSpawner: (SpawnerId) -> Unit,
    onBuyArena: (ArenaThemeId) -> Unit,
    onEquipArena: (ArenaThemeId) -> Unit,
    onBuySkin: (BlockSkinId) -> Unit,
    onEquipSkin: (BlockSkinId) -> Unit,
    onBuyMusic: (MusicTrackId) -> Unit,
    onEquipMusic: (MusicTrackId) -> Unit,
) {
    var selectedCategory by remember { mutableStateOf(ShopCategory.SPAWNER) }
    val balance = progress.tilesBalance

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = contentPadding.calculateTopPadding()),
    ) {
        // 4 category filter chips
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            for (cat in ShopCategory.entries) {
                val active = cat == selectedCategory
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) ArenaPalette.Crimson else ArenaPalette.CardBg,
                    border = BorderStroke(1.dp, if (active) ArenaPalette.Gold else ArenaPalette.CardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedCategory = cat },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = cat.labelIt,
                            color = if (active) ArenaPalette.White else ArenaPalette.TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Info strip
        Text(
            text = "1 Piastrella ogni 25 pt in qualsiasi partita · 0 iniziali",
            color = ArenaPalette.TextMuted,
            fontSize = 10.sp,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
        )

        LazyColumn(
            contentPadding = PaddingValues(
                start = 12.dp,
                end = 12.dp,
                top = 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 14.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            when (selectedCategory) {
                ShopCategory.SPAWNER -> items(
                    items = SpawnerId.entries,
                    key = { it.name },
                    contentType = { "spawner" },
                ) { item ->
                    ShopItemCard(
                        title = item.displayName,
                        description = item.description,
                        rarity = item.rarity,
                        price = item.priceTiles,
                        mythicLocked = item.mythicRewardOnly && item !in progress.ownedSpawners,
                        owned = item in progress.ownedSpawners,
                        equipped = progress.loadout.spawner == item,
                        canAfford = balance >= item.priceTiles,
                        onAction = {
                            if (item in progress.ownedSpawners) onEquipSpawner(item) else onBuySpawner(item)
                        },
                        preview = { SpawnerMiniPreview(item) },
                    )
                }

                ShopCategory.ARENA -> items(
                    items = ArenaThemeId.entries,
                    key = { it.name },
                    contentType = { "arena" },
                ) { item ->
                    ShopItemCard(
                        title = item.displayName,
                        description = item.description,
                        rarity = item.rarity,
                        price = item.priceTiles,
                        mythicLocked = item.mythicRewardOnly && item !in progress.ownedArenas,
                        owned = item in progress.ownedArenas,
                        equipped = progress.loadout.arena == item,
                        canAfford = balance >= item.priceTiles,
                        onAction = {
                            if (item in progress.ownedArenas) onEquipArena(item) else onBuyArena(item)
                        },
                        preview = { ArenaMiniPreview(item) },
                    )
                }

                ShopCategory.BLOCK_SKIN -> items(
                    items = BlockSkinId.entries,
                    key = { it.name },
                    contentType = { "skin" },
                ) { item ->
                    ShopItemCard(
                        title = item.displayName,
                        description = item.description,
                        rarity = item.rarity,
                        price = item.priceTiles,
                        mythicLocked = item.mythicRewardOnly && item !in progress.ownedSkins,
                        owned = item in progress.ownedSkins,
                        equipped = progress.loadout.blockSkin == item,
                        canAfford = balance >= item.priceTiles,
                        onAction = {
                            if (item in progress.ownedSkins) onEquipSkin(item) else onBuySkin(item)
                        },
                        preview = { SkinMiniPreview(item) },
                    )
                }

                ShopCategory.MUSIC -> items(
                    items = MusicTrackId.entries,
                    key = { it.name },
                    contentType = { "music" },
                ) { item ->
                    ShopItemCard(
                        title = item.displayName,
                        description = item.description,
                        rarity = item.rarity,
                        price = item.priceTiles,
                        mythicLocked = item.mythicRewardOnly && item !in progress.ownedMusic,
                        owned = item in progress.ownedMusic,
                        equipped = progress.loadout.musicTrack == item,
                        canAfford = balance >= item.priceTiles,
                        onAction = {
                            if (item in progress.ownedMusic) onEquipMusic(item) else onBuyMusic(item)
                        },
                        preview = { MusicMiniPreview(item) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopItemCard(
    title: String,
    description: String,
    rarity: Rarity,
    price: Int,
    mythicLocked: Boolean,
    owned: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    onAction: () -> Unit,
    preview: @Composable () -> Unit,
) {
    val rarityColor = Color(rarity.colorArgb)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ArenaPalette.CardBg,
        border = BorderStroke(if (equipped) 2.dp else 1.2.dp, if (equipped) ArenaPalette.Gold else rarityColor.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ArenaPalette.Obsidian),
                contentAlignment = Alignment.Center,
            ) {
                preview()
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        color = rarityColor.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(4.dp),
                    ) {
                        Text(
                            text = rarity.labelIt,
                            color = rarityColor,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        )
                    }
                    Text(
                        text = title,
                        color = ArenaPalette.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = description,
                    color = ArenaPalette.TextSecondary,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    maxLines = 2,
                )
                Spacer(modifier = Modifier.height(7.dp))
                when {
                    equipped -> Surface(
                        color = ArenaPalette.Emerald.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(7.dp),
                        border = BorderStroke(1.dp, ArenaPalette.Emerald),
                    ) {
                        Text(
                            text = "EQUIPAGGIATO ✓",
                            color = ArenaPalette.Emerald,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                    owned -> Button(
                        onClick = onAction,
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaPalette.CardHighlight),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier.height(30.dp),
                    ) {
                        Text("EQUIPAGGIA", color = ArenaPalette.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    mythicLocked -> Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        CrownIcon(size = 14.dp)
                        Text(
                            text = "VINCI IL TRONO (LIV. 18)",
                            color = ArenaPalette.GoldLight,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    else -> Button(
                        onClick = onAction,
                        enabled = canAfford,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ArenaPalette.Crimson,
                            disabledContainerColor = Color(0xFF2D2E36),
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(30.dp),
                    ) {
                        DigitalTileIcon(size = 13.dp)
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "COMPRA · $price",
                            color = if (canAfford) ArenaPalette.White else ArenaPalette.TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpawnerMiniPreview(spawner: SpawnerId) {
    val path = remember { Path() }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val fake = ArenaLayoutMetrics.calculate(size.width * 2.5f, size.height * 5f, density, 0f, 0f).copy(
            bannerBottom = 2f * density,
            gridLeft = size.width * 0.12f,
            gridWidth = size.width * 0.76f,
            gridTop = size.height * 0.55f,
            bayTop = size.height,
            blockSize = 12f * density,
            armBasePoint = Point2D(size.width * 0.78f, size.height * 0.25f),
            armUpperLength = size.width * 0.36f,
            armForeLength = size.width * 0.34f,
            armGripperLength = 6f * density,
        )
        drawSpawnerMachine(spawner, fake, Point2D(size.width * 0.45f, size.height * 0.62f), 0.35f, true, 0.5f, 1200f, path)
    }
}

@Composable
private fun ArenaMiniPreview(theme: ArenaThemeId) {
    val path = remember { Path() }
    val colors = arenaColorsFor(theme)
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawArenaBackdrop(theme, size.width, size.height, 0f, size.height * 0.85f, 1800f, path)
        drawRect(colors.accentBar, Offset(0f, size.height - 6f * density), Size(size.width, 6f * density))
    }
}

@Composable
private fun SkinMiniPreview(skin: BlockSkinId) {
    val path = remember { Path() }
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawSkinnedShapeCentered(
            shape = TetrominoShape.MATRICES[5],
            shapeId = 5,
            centerX = size.width / 2f,
            centerY = size.height * 0.58f,
            blockSize = 18f * density,
            skin = skin,
            timeMs = 1400f,
            scratchPath = path,
        )
    }
}

@Composable
private fun MusicMiniPreview(track: MusicTrackId) {
    val barColor = Color(track.rarity.colorArgb)
    Canvas(modifier = Modifier.fillMaxSize()) {
        val heights = floatArrayOf(0.32f, 0.68f, 0.48f, 0.85f, 0.56f, 0.38f)
        val bw = size.width / 10f
        for (i in heights.indices) {
            val bh = size.height * heights[i] * 0.65f
            val x = size.width * 0.14f + i * (bw * 1.25f)
            drawRect(barColor, Offset(x, size.height * 0.72f - bh), Size(bw, bh))
        }
    }
}
