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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import kotlin.math.sin

private data class ShopZoomTarget(
    val title: String,
    val description: String,
    val rarity: Rarity,
    val price: Int,
    val mythicLocked: Boolean,
    val owned: Boolean,
    val equipped: Boolean,
    val canAfford: Boolean,
    val onAction: () -> Unit,
    val spawner: SpawnerId? = null,
    val arena: ArenaThemeId? = null,
    val skin: BlockSkinId? = null,
    val music: MusicTrackId? = null,
)

/**
 * 2-column Clash Royale collectible card Shop with shared 60fps animation clock
 * and enlarged live preview modal on card tap.
 */
@Composable
fun ShopScreen(
    contentPadding: PaddingValues,
    progress: PlayerProgressState,
    selectedCategory: ShopCategory,
    onSelectCategory: (ShopCategory) -> Unit,
    onBuySpawner: (SpawnerId) -> Unit,
    onEquipSpawner: (SpawnerId) -> Unit,
    onBuyArena: (ArenaThemeId) -> Unit,
    onEquipArena: (ArenaThemeId) -> Unit,
    onBuySkin: (BlockSkinId) -> Unit,
    onEquipSkin: (BlockSkinId) -> Unit,
    onBuyMusic: (MusicTrackId) -> Unit,
    onEquipMusic: (MusicTrackId) -> Unit,
    onPreviewMusic: (MusicTrackId) -> Unit,
) {
    val balance = progress.tilesBalance
    var zoomTarget by remember { mutableStateOf<ShopZoomTarget?>(null) }

    // Single shared screen-level animation clock for all live preview cards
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = contentPadding.calculateTopPadding()),
    ) {
        // Glossy 4-category bar
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
        ) {
            for (cat in ShopCategory.entries) {
                val active = cat == selectedCategory
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) ArenaPalette.Gold else Color(0xCC0D223C),
                    border = BorderStroke(if (active) 2.dp else 1.2.dp, if (active) ArenaPalette.OutlineDark else ArenaPalette.CardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectCategory(cat) },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (active) {
                            OutlinedArcadeText(cat.labelIt, fontSize = 10.sp, fillColor = ArenaPalette.White, strokeWidthPx = 4.5f)
                        } else {
                            Text(cat.labelIt, color = ArenaPalette.TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        }
                    }
                }
            }
        }

        Text(
            text = "Tocca una carta per l'anteprima animata · 1 Piastrella ogni 25 pt",
            color = ArenaPalette.TextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(
                start = 10.dp,
                end = 10.dp,
                top = 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 18.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            when (selectedCategory) {
                ShopCategory.SPAWNER -> items(SpawnerId.entries, key = { it.name }, contentType = { "spawner" }) { item ->
                    val owned = item in progress.ownedSpawners
                    val equipped = progress.loadout.spawner == item
                    val mythicLocked = item.mythicRewardOnly && !owned
                    val canAfford = balance >= item.priceTiles
                    val action = { if (owned) onEquipSpawner(item) else onBuySpawner(item) }
                    ShopCollectibleCard(
                        title = item.displayName,
                        rarity = item.rarity,
                        price = item.priceTiles,
                        mythicLocked = mythicLocked,
                        owned = owned,
                        equipped = equipped,
                        canAfford = canAfford,
                        onOpenZoom = {
                            zoomTarget = ShopZoomTarget(item.displayName, item.description, item.rarity, item.priceTiles, mythicLocked, owned, equipped, canAfford, action, spawner = item)
                        },
                        onAction = action,
                        preview = { SpawnerMiniPreview(item, animTimeMs) },
                    )
                }

                ShopCategory.ARENA -> items(ArenaThemeId.entries, key = { it.name }, contentType = { "arena" }) { item ->
                    val owned = item in progress.ownedArenas
                    val equipped = progress.loadout.arena == item
                    val mythicLocked = item.mythicRewardOnly && !owned
                    val canAfford = balance >= item.priceTiles
                    val action = { if (owned) onEquipArena(item) else onBuyArena(item) }
                    ShopCollectibleCard(
                        title = item.displayName,
                        rarity = item.rarity,
                        price = item.priceTiles,
                        mythicLocked = mythicLocked,
                        owned = owned,
                        equipped = equipped,
                        canAfford = canAfford,
                        onOpenZoom = {
                            zoomTarget = ShopZoomTarget(item.displayName, item.description, item.rarity, item.priceTiles, mythicLocked, owned, equipped, canAfford, action, arena = item)
                        },
                        onAction = action,
                        preview = { ArenaMiniPreview(item, animTimeMs) },
                    )
                }

                ShopCategory.BLOCK_SKIN -> items(BlockSkinId.entries, key = { it.name }, contentType = { "skin" }) { item ->
                    val owned = item in progress.ownedSkins
                    val equipped = progress.loadout.blockSkin == item
                    val mythicLocked = item.mythicRewardOnly && !owned
                    val canAfford = balance >= item.priceTiles
                    val action = { if (owned) onEquipSkin(item) else onBuySkin(item) }
                    ShopCollectibleCard(
                        title = item.displayName,
                        rarity = item.rarity,
                        price = item.priceTiles,
                        mythicLocked = mythicLocked,
                        owned = owned,
                        equipped = equipped,
                        canAfford = canAfford,
                        onOpenZoom = {
                            zoomTarget = ShopZoomTarget(item.displayName, item.description, item.rarity, item.priceTiles, mythicLocked, owned, equipped, canAfford, action, skin = item)
                        },
                        onAction = action,
                        preview = { SkinMiniPreview(item, animTimeMs) },
                    )
                }

                ShopCategory.MUSIC -> items(MusicTrackId.entries, key = { it.name }, contentType = { "music" }) { item ->
                    val owned = item in progress.ownedMusic
                    val equipped = progress.loadout.musicTrack == item
                    val mythicLocked = item.mythicRewardOnly && !owned
                    val canAfford = balance >= item.priceTiles
                    val action = { if (owned) onEquipMusic(item) else onBuyMusic(item) }
                    ShopCollectibleCard(
                        title = item.displayName,
                        rarity = item.rarity,
                        price = item.priceTiles,
                        mythicLocked = mythicLocked,
                        owned = owned,
                        equipped = equipped,
                        canAfford = canAfford,
                        onOpenZoom = {
                            if (owned) onPreviewMusic(item)
                            zoomTarget = ShopZoomTarget(item.displayName, item.description, item.rarity, item.priceTiles, mythicLocked, owned, equipped, canAfford, action, music = item)
                        },
                        onAction = action,
                        preview = { MusicMiniPreview(item, animTimeMs) },
                    )
                }
            }
        }
    }

    // Live Zoom Showcase Modal
    zoomTarget?.let { target ->
        Dialog(
            onDismissRequest = { zoomTarget = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f))
                    .clickable { zoomTarget = null }
                    .padding(22.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ArenaPalette.CardBg,
                    border = BorderStroke(3.dp, Color(target.rarity.colorArgb)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 350.dp)
                        .clickable(enabled = false) {},
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                        Surface(color = Color(target.rarity.colorArgb), shape = RoundedCornerShape(8.dp)) {
                            Text(target.rarity.labelIt, color = ArenaPalette.OutlineDark, fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedArcadeText(target.title, fontSize = 18.sp, strokeWidthPx = 6f, maxLines = 2)
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(185.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ArenaPalette.Obsidian),
                            contentAlignment = Alignment.Center,
                        ) {
                            when {
                                target.spawner != null -> SpawnerMiniPreview(target.spawner, animTimeMs, large = true)
                                target.arena != null -> ArenaMiniPreview(target.arena, animTimeMs)
                                target.skin != null -> SkinMiniPreview(target.skin, animTimeMs, large = true)
                                target.music != null -> MusicMiniPreview(target.music, animTimeMs, large = true)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(target.description, color = ArenaPalette.TextSecondary, fontSize = 12.sp, textAlign = TextAlign.Center, lineHeight = 16.sp)
                        Spacer(modifier = Modifier.height(14.dp))
                        when {
                            target.equipped -> Clash3DButton("EQUIPAGGIATO ✓", onClick = { zoomTarget = null }, style = ClashButtonStyle.EMERALD, height = 50.dp, fontSize = 15.sp, modifier = Modifier.fillMaxWidth())
                            target.owned -> Clash3DButton("EQUIPAGGIA", onClick = { target.onAction(); zoomTarget = null }, style = ClashButtonStyle.CYAN, height = 50.dp, fontSize = 16.sp, modifier = Modifier.fillMaxWidth())
                            target.mythicLocked -> Text("👑 VINCI IL TRONO DI LAVA (LIV. 18)", color = ArenaPalette.GoldBright, fontSize = 12.sp, fontWeight = FontWeight.Black)
                            else -> Clash3DButton(
                                text = "COMPRA · ${target.price}",
                                style = ClashButtonStyle.GOLD,
                                enabled = target.canAfford,
                                height = 52.dp,
                                fontSize = 16.sp,
                                leadingContent = { DigitalTileIcon(size = 17.dp) },
                                onClick = { target.onAction(); zoomTarget = null },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopCollectibleCard(
    title: String,
    rarity: Rarity,
    price: Int,
    mythicLocked: Boolean,
    owned: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    onOpenZoom: () -> Unit,
    onAction: () -> Unit,
    preview: @Composable () -> Unit,
) {
    val rColor = Color(rarity.colorArgb)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF13263E),
        border = BorderStroke(if (equipped) 2.5.dp else 2.dp, if (equipped) ArenaPalette.GoldBright else rColor.copy(alpha = 0.85f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenZoom),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(8.dp)) {
            // Rarity ribbon
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(rColor.copy(alpha = 0.25f))
                    .padding(vertical = 2.dp),
            ) {
                Text(rarity.labelIt, color = rColor, fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))

            // Live animated preview window
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF0A1624), Color(0xFF152942)))),
            ) {
                preview()
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                color = ArenaPalette.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))

            when {
                equipped -> Clash3DButton("ATTIVO ✓", onClick = onOpenZoom, style = ClashButtonStyle.EMERALD, height = 38.dp, fontSize = 12.sp, modifier = Modifier.fillMaxWidth())
                owned -> Clash3DButton("EQUIPAGGIA", onClick = onAction, style = ClashButtonStyle.CYAN, height = 38.dp, fontSize = 11.sp, modifier = Modifier.fillMaxWidth())
                mythicLocked -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth().height(38.dp),
                ) {
                    CrownIcon(size = 14.dp)
                    Text(" LIV. 18", color = ArenaPalette.GoldBright, fontSize = 11.sp, fontWeight = FontWeight.Black)
                }
                else -> Clash3DButton(
                    text = "$price",
                    style = ClashButtonStyle.GOLD,
                    enabled = canAfford,
                    height = 38.dp,
                    fontSize = 13.sp,
                    leadingContent = { DigitalTileIcon(size = 13.dp) },
                    onClick = onAction,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
fun SpawnerMiniPreview(spawner: SpawnerId, animTimeMs: Float, large: Boolean = false) {
    val path = remember { Path() }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val fake = ArenaLayoutMetrics.calculate(size.width * 2.2f, size.height * 4.5f, density, 0f, 0f).copy(
            bannerBottom = 2f * density,
            gridLeft = size.width * 0.10f,
            gridWidth = size.width * 0.80f,
            gridTop = size.height * 0.56f,
            bayTop = size.height,
            blockSize = if (large) 20f * density else 12f * density,
            armBasePoint = Point2D(size.width * 0.78f, size.height * 0.24f),
            armUpperLength = size.width * 0.36f,
            armForeLength = size.width * 0.34f,
            armGripperLength = if (large) 10f * density else 6f * density,
        )
        val swayX = size.width * (0.48f + 0.14f * sin(animTimeMs * 0.0022f))
        val swayY = size.height * (0.64f + 0.04f * sin(animTimeMs * 0.003f))
        val cycle = ((animTimeMs * 0.0006f) % 1f)
        drawSpawnerMachine(spawner, fake, Point2D(swayX, swayY), 0.32f, true, cycle, animTimeMs, path)
    }
}

@Composable
fun ArenaMiniPreview(theme: ArenaThemeId, animTimeMs: Float) {
    val path = remember { Path() }
    val colors = arenaColorsFor(theme)
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawArenaBackdrop(theme, size.width, size.height, 0f, size.height * 0.86f, animTimeMs, path)
        drawRect(colors.accentBar, Offset(0f, size.height - 5f * density), Size(size.width, 5f * density))
    }
}

@Composable
fun SkinMiniPreview(skin: BlockSkinId, animTimeMs: Float, large: Boolean = false) {
    val path = remember { Path() }
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawSkinnedShapeCentered(
            shape = TetrominoShape.MATRICES[5],
            shapeId = 5,
            centerX = size.width / 2f,
            centerY = size.height * 0.60f,
            blockSize = if (large) 30f * density else 16f * density,
            skin = skin,
            timeMs = animTimeMs,
            scratchPath = path,
        )
    }
}

@Composable
fun MusicMiniPreview(track: MusicTrackId, animTimeMs: Float, large: Boolean = false) {
    val barColor = Color(track.rarity.colorArgb)
    Canvas(modifier = Modifier.fillMaxSize()) {
        val count = if (large) 9 else 6
        val bw = size.width / (count * 1.7f)
        for (i in 0 until count) {
            val wave = 0.25f + 0.65f * ((sin(animTimeMs * 0.006f + i * 0.85f) + 1f) * 0.5f)
            val bh = size.height * wave * 0.68f
            val x = size.width * 0.12f + i * (bw * 1.48f)
            drawRect(barColor, Offset(x, size.height * 0.82f - bh), Size(bw, bh))
        }
    }
}
