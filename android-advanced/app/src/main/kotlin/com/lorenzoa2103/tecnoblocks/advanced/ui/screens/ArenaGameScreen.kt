package com.lorenzoa2103.tecnoblocks.advanced.ui.screens

import android.graphics.BitmapFactory
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.lorenzoa2103.tecnoblocks.advanced.R
import com.lorenzoa2103.tecnoblocks.advanced.audio.ArenaSoundManager
import com.lorenzoa2103.tecnoblocks.advanced.engine.ArenaGameEngine
import com.lorenzoa2103.tecnoblocks.advanced.engine.ArenaGameEvent
import com.lorenzoa2103.tecnoblocks.advanced.engine.ComboTier
import com.lorenzoa2103.tecnoblocks.advanced.engine.GameMode
import com.lorenzoa2103.tecnoblocks.advanced.engine.Grid
import com.lorenzoa2103.tecnoblocks.advanced.engine.TetrominoShape
import com.lorenzoa2103.tecnoblocks.advanced.model.ArenaThemeId
import com.lorenzoa2103.tecnoblocks.advanced.model.BlockSkinId
import com.lorenzoa2103.tecnoblocks.advanced.model.CampaignLevel
import com.lorenzoa2103.tecnoblocks.advanced.model.CampaignLevels
import com.lorenzoa2103.tecnoblocks.advanced.model.MatchSettlement
import com.lorenzoa2103.tecnoblocks.advanced.model.MusicTrackId
import com.lorenzoa2103.tecnoblocks.advanced.model.PlayerProgressState
import com.lorenzoa2103.tecnoblocks.advanced.model.SpawnerId
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.ArenaLayoutMetrics
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.ParticlePool
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.Point2D
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.arenaColorsFor
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.arenaTouchGestures
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.computeReturnPoint
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.computeSpawnPose
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.drawArenaBackdrop
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.drawArenaBottomBay
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.drawGhostCell
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.drawSkinnedBlock
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.drawSkinnedShapeCentered
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.drawSpawnerMachine
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.shapeColorFor
import com.lorenzoa2103.tecnoblocks.advanced.ui.theme.ArenaPalette
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ArenaGameScreen(
    mode: GameMode,
    progress: PlayerProgressState,
    soundManager: ArenaSoundManager,
    hasSeenGestureGuide: Boolean,
    musicEnabled: Boolean,
    sfxEnabled: Boolean,
    hapticsEnabled: Boolean,
    onMarkGestureGuideSeen: () -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onEquipMusic: (MusicTrackId) -> Unit,
    onEquipSkin: (BlockSkinId) -> Unit,
    onEquipSpawner: (SpawnerId) -> Unit,
    onEquipArena: (ArenaThemeId) -> Unit,
    onSettleMatch: (score: Int, isFreePlay: Boolean, level: CampaignLevel?, victory: Boolean, stars: Int) -> MatchSettlement,
    onNextLevel: (CampaignLevel) -> Unit,
    onReturnHome: () -> Unit,
    onExitApp: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val density = LocalDensity.current

    val activeCampaign = (mode as? GameMode.Campaign)?.level
    val activeArena = activeCampaign?.arenaTheme ?: progress.loadout.arena
    val activeSpawner = activeCampaign?.spawner ?: progress.loadout.spawner
    val activeSkin = progress.loadout.blockSkin
    val arenaColors = arenaColorsFor(activeArena)

    var showGuide by remember { mutableStateOf(!hasSeenGestureGuide) }
    var settlement by remember(mode) { mutableStateOf<MatchSettlement?>(null) }
    var frameTick by remember { mutableLongStateOf(0L) }
    var ambientTimeMs by remember { mutableStateOf(0f) }

    val particles = remember { ParticlePool(96) }
    val scratchPath = remember { Path() }
    val lavaPath = remember { Path() }
    val logoBitmap = remember(context) {
        BitmapFactory.decodeResource(context.resources, R.drawable.tf_logo).asImageBitmap()
    }

    var latestLayout by remember { mutableStateOf<ArenaLayoutMetrics?>(null) }
    var emberAccumMs by remember { mutableStateOf(0f) }

    val engine = remember(mode) {
        ArenaGameEngine(
            mode = mode,
            initialHighScore = progress.highScore,
            onEvent = { event ->
                soundManager.playEvent(event)
                if (hapticsEnabled) {
                    when (event) {
                        ArenaGameEvent.PieceMoved, ArenaGameEvent.PieceLocked ->
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        ArenaGameEvent.PieceRotated ->
                            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        ArenaGameEvent.HardDropped, is ArenaGameEvent.LinesCleared, is ArenaGameEvent.LevelVictory -> {
                            val c = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.LONG_PRESS
                            view.performHapticFeedback(c)
                        }
                        ArenaGameEvent.GameOver -> {
                            val c = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS
                            view.performHapticFeedback(c)
                        }
                        else -> Unit
                    }
                }

                // Trigger industrial particle effects on events
                val layout = latestLayout
                if (layout != null) {
                    when (event) {
                        is ArenaGameEvent.SpawnReleased -> {
                            val sx = layout.gridLeft + event.pieceColCenter * layout.blockSize
                            val sy = layout.gridTop + event.pieceRow * layout.blockSize
                            when (activeSpawner) {
                                SpawnerId.DIGITAL_PRINTER -> {
                                    particles.spawnSteamPuff(sx - 18f, layout.bannerBottom + 20f * layout.density, -22f, -14f, 9f)
                                    particles.spawnSteamPuff(sx + 18f, layout.bannerBottom + 20f * layout.density, 22f, -14f, 9f)
                                }
                                SpawnerId.HYDRAULIC_PRESS -> {
                                    particles.spawnSteamPuff(sx - 24f, layout.bannerBottom + 32f * layout.density, -65f, -8f, 11f)
                                    particles.spawnSteamPuff(sx + 24f, layout.bannerBottom + 32f * layout.density, 65f, -8f, 11f)
                                }
                                SpawnerId.OVERHEAD_CRANE -> particles.spawnSparks(sx, sy, 8, 0xFFFFD54FL)
                                SpawnerId.CYBER_TWIN_ARM -> particles.spawnSparks(sx, sy, 7, 0xFF00E5FFL)
                                SpawnerId.ROYAL_MAGMA_CLAW -> {
                                    particles.spawnSteamPuff(sx, sy - 10f, 0f, -20f, 11f, darkSmoke = true)
                                    particles.spawnSparks(sx, sy, 10, 0xFFFFAB40L)
                                }
                                SpawnerId.CLASSIC_ARM -> Unit
                            }
                        }
                        is ArenaGameEvent.LinesCleared -> {
                            val burstCol = if (event.breakdown.linesCleared >= 4) 0xFFFFB300L else 0xFF00E5FFL
                            particles.spawnLineBurst(
                                layout.gridLeft,
                                layout.gridTop + layout.gridHeight * 0.65f,
                                layout.gridWidth,
                                if (event.breakdown.linesCleared >= 2) 22 else 10,
                                burstCol,
                            )
                        }
                        else -> Unit
                    }
                }
            },
        ).also { created ->
            if (!hasSeenGestureGuide) created.setPaused(true)
        }
    }

    // Settle match credits once when entering victory or game over
    LaunchedEffect(engine.isVictory, engine.isGameOver, frameTick) {
        if ((engine.isVictory || engine.isGameOver) && settlement == null) {
            settlement = onSettleMatch(
                engine.score,
                mode is GameMode.FreePlay,
                activeCampaign,
                engine.isVictory,
                engine.earnedStars,
            )
        }
    }

    BackHandler(enabled = !showGuide && !engine.isGameOver && !engine.isVictory) {
        engine.togglePause()
    }

    // 60fps simulation loop
    LaunchedEffect(engine) {
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                if (last != 0L) {
                    val dtMs = ((now - last) / 1_000_000f).coerceIn(0f, 50f)
                    ambientTimeMs += dtMs
                    engine.update(dtMs)
                    particles.update(dtMs)

                    // Continuous ambient embers in Blast Furnace & Lava Throne arenas
                    val layout = latestLayout
                    if (layout != null && (activeArena == ArenaThemeId.BLAST_FURNACE || activeArena == ArenaThemeId.LAVA_THRONE)) {
                        emberAccumMs += dtMs
                        val interval = if (activeArena == ArenaThemeId.LAVA_THRONE) 95f else 185f
                        if (emberAccumMs >= interval) {
                            emberAccumMs = 0f
                            val ex = Random.nextFloat() * layout.width
                            particles.spawnLavaEmber(ex, layout.bayTop, if (activeArena == ArenaThemeId.LAVA_THRONE) 1.2f else 0.8f)
                        }
                    }
                }
                last = now
                frameTick++
            }
        }
    }

    DisposableEffect(lifecycleOwner, engine) {
        val obs = LifecycleEventObserver { _, ev ->
            if (ev == Lifecycle.Event.ON_PAUSE && !engine.isGameOver && !engine.isVictory) {
                engine.setPaused(true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    val isOverlayOpen = showGuide || engine.isPaused || engine.isGameOver || engine.isVictory
    LaunchedEffect(isOverlayOpen) {
        soundManager.setDucked(isOverlayOpen)
    }

    val safeInsets = WindowInsets.safeDrawing.asPaddingValues()
    val topInsetPx = with(density) { safeInsets.calculateTopPadding().toPx() }
    val bottomInsetPx = with(density) { safeInsets.calculateBottomPadding().toPx() }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        val layout = remember(widthPx, heightPx, density.density, topInsetPx, bottomInsetPx) {
            ArenaLayoutMetrics.calculate(widthPx, heightPx, density.density, topInsetPx, bottomInsetPx)
        }
        latestLayout = layout

        val gestureMod = Modifier.arenaTouchGestures(
            blockSizeProvider = { layout.blockSize },
            isInputEnabledProvider = { !showGuide && engine.isPlayableInputActive },
            onMoveHorizontal = { engine.moveHorizontal(it) },
            onRotate = { engine.rotate() },
            onSoftDrop = { engine.softDropStep() },
            onHardDrop = { engine.hardDrop() },
        )

        Box(modifier = gestureMod.fillMaxSize()) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val shake = engine.screenShakeMs
                        if (shake > 0f) {
                            val amp = (shake / 200f) * 8f * density.density
                            translationX = sin(ambientTimeMs * 0.14f) * amp
                            translationY = sin(ambientTimeMs * 0.21f) * amp * 0.6f
                        }
                    },
            ) {
                @Suppress("UNUSED_EXPRESSION")
                frameTick

                // 1. Arena backdrop (with animated magma waves in Lava Throne)
                drawArenaBackdrop(activeArena, layout.width, layout.height, layout.bannerBottom, layout.bayTop, ambientTimeMs, lavaPath)

                // 2. Top banner + crimson/gold/theme accent bar
                drawRect(arenaColors.bannerBg, Offset.Zero, Size(layout.width, layout.bannerBottom))
                drawRect(arenaColors.accentBar, Offset(0f, layout.bannerBottom - layout.accentBarHeight), Size(layout.width, layout.accentBarHeight))

                // Logo plate
                drawRoundRect(ArenaPalette.LogoPlate, Offset(layout.logoPlateRect.left, layout.logoPlateRect.top), Size(layout.logoPlateRect.width, layout.logoPlateRect.height), CornerRadius(7f * layout.density))
                val padX = 6f * layout.density; val padY = 4f * layout.density
                val maxW = (layout.logoPlateRect.width - padX * 2f).coerceAtLeast(1f)
                val maxH = (layout.logoPlateRect.height - padY * 2f).coerceAtLeast(1f)
                val aspect = logoBitmap.width.toFloat() / logoBitmap.height.toFloat().coerceAtLeast(1f)
                val dw = if (maxW / maxH > aspect) maxH * aspect else maxW
                val dh = if (maxW / maxH > aspect) maxH else maxW / aspect
                drawImage(
                    image = logoBitmap,
                    dstOffset = IntOffset((layout.logoPlateRect.left + (layout.logoPlateRect.width - dw) / 2f).roundToInt(), (layout.logoPlateRect.top + (layout.logoPlateRect.height - dh) / 2f).roundToInt()),
                    dstSize = IntSize(dw.roundToInt().coerceAtLeast(1), dh.roundToInt().coerceAtLeast(1)),
                )

                // Score & Preview cards
                listOf(layout.scoreBoxRect, layout.previewBoxRect).forEach { r ->
                    val ins = 2.5f * layout.density
                    drawRoundRect(arenaColors.cardBorder, Offset(r.left, r.top), Size(r.width, r.height), CornerRadius(9f * layout.density))
                    drawRoundRect(arenaColors.cardBg, Offset(r.left + ins, r.top + ins), Size((r.width - ins * 2f).coerceAtLeast(1f), (r.height - ins * 2f).coerceAtLeast(1f)), CornerRadius(7f * layout.density))
                }

                // 3. Playfield border + cells
                val bp = 3f * layout.density
                drawRoundRect(arenaColors.gridBorder, Offset(layout.gridLeft - bp, layout.gridTop - bp), Size(layout.gridWidth + bp * 2f, layout.gridHeight + bp * 2f), CornerRadius(4f * layout.density))

                for (r in 0 until Grid.ROWS) {
                    val row = engine.grid.matrix[r]
                    val y = layout.gridTop + r * layout.blockSize
                    for (c in 0 until Grid.COLS) {
                        val sid = row[c]
                        val x = layout.gridLeft + c * layout.blockSize
                        if (sid == Grid.EMPTY_BLOCK) {
                            drawRect(arenaColors.gridEmpty, Offset(x, y), Size((layout.blockSize - 1f).coerceAtLeast(1f), (layout.blockSize - 1f).coerceAtLeast(1f)))
                        } else {
                            drawSkinnedBlock(
                                color = shapeColorFor(sid),
                                x = x,
                                y = y,
                                blockSize = layout.blockSize,
                                skin = activeSkin,
                                timeMs = ambientTimeMs,
                                isGarbage = sid == Grid.GARBAGE_BLOCK,
                                scratchPath = scratchPath,
                            )
                        }
                    }
                }

                // Flash glow border on big multi-line clears
                if (engine.flashAlpha > 0f) {
                    drawRect(
                        color = ArenaPalette.Gold.copy(alpha = engine.flashAlpha * 0.45f),
                        topLeft = Offset(layout.gridLeft, layout.gridTop),
                        size = Size(layout.gridWidth, layout.gridHeight),
                    )
                }

                // 4. Ghost, active piece, and spawn/return target computation
                val spawnAnim = engine.spawnAnimation
                val returnAnim = engine.armReturnAnimation
                val previewBlock = layout.blockSize * 0.72f

                val armTarget: Point2D
                val gripOpen: Float
                if (spawnAnim != null) {
                    val end = layout.spawnTargetAnchor(spawnAnim.piece.x, spawnAnim.piece.y, spawnAnim.piece.widthCols, spawnAnim.piece.heightRows)
                    val pose = computeSpawnPose(layout.previewAnchor, end, spawnAnim.normalized, layout.bannerBottom)
                    armTarget = pose.target; gripOpen = pose.gripOpen
                } else if (returnAnim != null) {
                    val start = layout.spawnTargetAnchor(returnAnim.fromPieceX, returnAnim.fromPieceY, returnAnim.fromShapeWidthCols, returnAnim.fromShapeHeightRows)
                    armTarget = computeReturnPoint(start, layout.previewAnchor, returnAnim.normalized, layout.bannerBottom)
                    gripOpen = 1f
                } else {
                    armTarget = layout.previewAnchor; gripOpen = 1f
                }

                if (spawnAnim == null) {
                    val piece = engine.piece
                    val gy = engine.ghostY()
                    val gCol = shapeColorFor(piece.shapeId)
                    for (i in piece.shape.indices) {
                        for (j in piece.shape[i].indices) {
                            if (piece.shape[i][j] != 0) {
                                drawGhostCell(gCol, layout.gridLeft + (piece.x + j) * layout.blockSize, layout.gridTop + (gy + i) * layout.blockSize, layout.blockSize, layout.density)
                            }
                        }
                    }
                    val pCol = shapeColorFor(piece.shapeId)
                    for (i in piece.shape.indices) {
                        for (j in piece.shape[i].indices) {
                            if (piece.shape[i][j] != 0) {
                                drawSkinnedBlock(pCol, layout.gridLeft + (piece.x + j) * layout.blockSize, layout.gridTop + (piece.y + i) * layout.blockSize, layout.blockSize, activeSkin, ambientTimeMs, scratchPath = scratchPath)
                            }
                        }
                    }

                    val nextMat = TetrominoShape.MATRICES[engine.nextShapeId]
                    val fitBlock = min(previewBlock, (layout.previewBoxRect.width * 0.72f) / nextMat[0].size)
                    drawSkinnedShapeCentered(nextMat, engine.nextShapeId, layout.previewAnchor.x, layout.previewAnchor.y, fitBlock, activeSkin, ambientTimeMs, scratchPath)
                }

                // 5. Evolving bottom loading bay + vehicle
                drawArenaBottomBay(layout, activeArena, activeSkin, engine.bayAnimation, ambientTimeMs, scratchPath)

                // 6. Spawner machine + carried piece
                drawSpawnerMachine(
                    spawner = activeSpawner,
                    layout = layout,
                    target = armTarget,
                    gripOpen = gripOpen,
                    isSpawning = spawnAnim != null,
                    spawnProgress = spawnAnim?.normalized ?: 0f,
                    timeMs = ambientTimeMs,
                    scratchPath = scratchPath,
                )
                if (spawnAnim != null) {
                    drawSkinnedShapeCentered(spawnAnim.piece.shape, spawnAnim.piece.shapeId, armTarget.x, armTarget.y, previewBlock, activeSkin, ambientTimeMs, scratchPath)
                }

                // 7. Zero-allocation particles (steam, smoke, sparks, lava embers, bursts)
                particles.draw(this, layout.density)
            }

            // Crisp Compose HUD labels aligned to Canvas layout
            with(density) {
                Text(
                    text = "PROSSIMO",
                    color = ArenaPalette.TextSecondary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.7.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .offset { IntOffset(layout.previewBoxRect.left.roundToInt(), (layout.previewBoxRect.top + 5f * layout.density).roundToInt()) }
                        .width(layout.previewBoxRect.width.toDp()),
                )

                // Score card + Campaign Objective / Free Play Stats
                Box(
                    modifier = Modifier
                        .offset { IntOffset(layout.scoreBoxRect.left.roundToInt(), layout.scoreBoxRect.top.roundToInt()) }
                        .size(layout.scoreBoxRect.width.toDp(), layout.scoreBoxRect.height.toDp())
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1.1f), verticalArrangement = Arrangement.Center) {
                            Text("PUNTI", color = ArenaPalette.TextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            Text(engine.score.toString().padStart(6, '0'), color = ArenaPalette.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        }
                        VerticalDivider(modifier = Modifier.fillMaxHeight(0.75f).padding(horizontal = 5.dp), color = ArenaPalette.Divider)
                        Column(modifier = Modifier.weight(1.15f), verticalArrangement = Arrangement.SpaceEvenly) {
                            if (activeCampaign != null) {
                                HudMiniStat("RIGHE", "${engine.lines}/${activeCampaign.targetLines}", ArenaPalette.CyanUv)
                                HudMiniStat("META PT", "${activeCampaign.targetScore}", ArenaPalette.GoldLight)
                                val rem = engine.remainingTimeSeconds
                                if (rem != null) {
                                    HudMiniStat("TEMPO", "${rem}s", if (rem <= 20) ArenaPalette.CrimsonSoft else ArenaPalette.TextSecondary)
                                } else if (activeCampaign.minMultiLineClears > 0) {
                                    HudMiniStat("DOPPIE+", "${engine.multiLineClears}/${activeCampaign.minMultiLineClears}", ArenaPalette.GoldLight)
                                }
                            } else {
                                HudMiniStat("RECORD", "${engine.highScore}", ArenaPalette.GoldLight)
                                HudMiniStat("RIGHE", "${engine.lines}", ArenaPalette.TextSecondary)
                                HudMiniStat("LIV.", "${engine.level}", ArenaPalette.CrimsonSoft)
                            }
                        }
                    }
                }

                // Pause / Settings button
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (layout.pauseButtonRect.centerX - 24.dp.toPx()).roundToInt(),
                                (layout.pauseButtonRect.centerY - 24.dp.toPx()).roundToInt(),
                            )
                        }
                        .size(48.dp),
                ) {
                    Surface(
                        onClick = { if (!showGuide && !engine.isGameOver && !engine.isVictory) engine.togglePause() },
                        shape = RoundedCornerShape(8.dp),
                        color = arenaColors.cardBg,
                        border = BorderStroke(1.dp, arenaColors.cardBorder),
                        modifier = Modifier.size(layout.pauseButtonRect.width.toDp(), layout.pauseButtonRect.height.toDp()),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("⏸", color = ArenaPalette.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Active Combo Multiplier Pill + Countdown Gauge anchored near top of playfield
                val comboTier = engine.comboTracker.currentTier
                if (comboTier != ComboTier.NONE) {
                    val comboColor = when (comboTier) {
                        ComboTier.TIER_1, ComboTier.TIER_2 -> ArenaPalette.CyanUv
                        ComboTier.TIER_3 -> ArenaPalette.Gold
                        ComboTier.TIER_4 -> ArenaPalette.LavaOrange
                        ComboTier.TIER_5 -> ArenaPalette.CrimsonBright
                        ComboTier.OVERDRIVE -> ArenaPalette.GoldLight
                        ComboTier.NONE -> ArenaPalette.TextMuted
                    }
                    Surface(
                        color = ArenaPalette.Obsidian.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.5.dp, comboColor),
                        modifier = Modifier
                            .offset { IntOffset((layout.gridLeft + 8f * layout.density).roundToInt(), (layout.gridTop + 8f * layout.density).roundToInt()) }
                            .graphicsLayer {
                                val pulse = if (comboTier == ComboTier.OVERDRIVE) 1f + 0.06f * sin(ambientTimeMs * 0.02f) else 1f
                                scaleX = pulse; scaleY = pulse
                            },
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp).width(92.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = if (comboTier == ComboTier.OVERDRIVE) "MAX ${comboTier.label}" else "COMBO ${comboTier.label}",
                                    color = comboColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = "${engine.comboTracker.remainingSeconds.roundToInt()}s",
                                    color = ArenaPalette.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            LinearProgressIndicator(
                                progress = { engine.comboTracker.timerFraction },
                                color = comboColor,
                                trackColor = Color(0xFF2E313B),
                                modifier = Modifier.fillMaxWidth().height(4.dp),
                            )
                        }
                    }
                }

                // Animated Multiplier Popup (graphicsLayer phase-deferred, non-blocking)
                engine.activePopup?.let { popup ->
                    val t = popup.normalized
                    val popScale = when {
                        t < 0.18f -> 0.55f + (t / 0.18f) * 0.65f
                        t < 0.35f -> 1.2f - ((t - 0.18f) / 0.17f) * 0.2f
                        else -> 1.0f
                    }
                    val popAlpha = if (t > 0.72f) (1f - (t - 0.72f) / 0.28f).coerceIn(0f, 1f) else 1f
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    layout.gridLeft.roundToInt(),
                                    (layout.gridTop + layout.gridHeight * 0.30f - t * 38f * layout.density).roundToInt(),
                                )
                            }
                            .width(layout.gridWidth.toDp())
                            .graphicsLayer {
                                scaleX = popScale
                                scaleY = popScale
                                alpha = popAlpha
                            },
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = popup.headline,
                                color = if (popup.isOverdrive) ArenaPalette.GoldLight else if (popup.isBig) ArenaPalette.CyanUv else ArenaPalette.White,
                                fontSize = if (popup.isBig) 22.sp else 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = popup.subtitle,
                                color = ArenaPalette.GoldLight,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        // First-launch guide
        if (showGuide) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.78f)).padding(24.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ArenaPalette.CardBg,
                    border = BorderStroke(2.dp, ArenaPalette.Gold),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 350.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(20.dp)) {
                        Text("COMANDI TOUCH", color = ArenaPalette.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("◀ ▶ Trascina per spostare\nTAP per ruotare (con wall-kick)\n▼ Trascina giù lento: soft drop\n▼▼ Flick veloce giù: hard drop", color = ArenaPalette.TextSecondary, fontSize = 13.sp, lineHeight = 22.sp, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                onMarkGestureGuideSeen()
                                showGuide = false
                                engine.setPaused(false)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ArenaPalette.Crimson),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(46.dp),
                        ) {
                            Text("INIZIA!", color = ArenaPalette.White, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // Pause & live Settings/Loadout overlay
        if (!showGuide && engine.isPaused && !engine.isGameOver && !engine.isVictory) {
            SettingsLoadoutOverlay(
                isInGame = true,
                isCampaignMatch = activeCampaign != null,
                progress = progress,
                musicEnabled = musicEnabled,
                sfxEnabled = sfxEnabled,
                hapticsEnabled = hapticsEnabled,
                onToggleMusic = onToggleMusic,
                onToggleSfx = onToggleSfx,
                onToggleHaptics = onToggleHaptics,
                onEquipMusic = onEquipMusic,
                onEquipSkin = onEquipSkin,
                onEquipSpawner = onEquipSpawner,
                onEquipArena = onEquipArena,
                onPrimaryAction = { engine.setPaused(false) },
                onRestart = {
                    settlement = null
                    particles.clear()
                    engine.restart()
                },
                onReturnHome = onReturnHome,
                onExitApp = onExitApp,
            )
        }

        // Match Result Overlay (Victory / Game Over)
        if (engine.isVictory || engine.isGameOver) {
            val res = settlement
            MatchResultOverlay(
                isVictory = engine.isVictory,
                isTimeout = engine.isTimeoutDefeat,
                campaignLevel = activeCampaign,
                score = engine.score,
                lines = engine.lines,
                earnedStars = engine.earnedStars,
                settlement = res,
                onNextLevel = if (engine.isVictory && activeCampaign != null && activeCampaign.number < CampaignLevels.TOTAL_LEVELS) {
                    { onNextLevel(CampaignLevels.byNumber(activeCampaign.number + 1)) }
                } else null,
                onRestart = {
                    settlement = null
                    particles.clear()
                    engine.restart()
                },
                onReturnHome = onReturnHome,
                onExitApp = onExitApp,
            )
        }
    }
}

@Composable
private fun HudMiniStat(label: String, value: String, valueColor: Color) {
    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Text(label, color = ArenaPalette.TextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        Text(value, color = valueColor, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun MatchResultOverlay(
    isVictory: Boolean,
    isTimeout: Boolean,
    campaignLevel: CampaignLevel?,
    score: Int,
    lines: Int,
    earnedStars: Int,
    settlement: MatchSettlement?,
    onNextLevel: (() -> Unit)?,
    onRestart: () -> Unit,
    onReturnHome: () -> Unit,
    onExitApp: () -> Unit,
) {
    val accent = when {
        isVictory -> ArenaPalette.Gold
        settlement?.isNewHighScore == true -> ArenaPalette.Gold
        else -> ArenaPalette.CrimsonBright
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.80f)).padding(22.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ArenaPalette.CardBg,
            border = BorderStroke(2.dp, accent),
            modifier = Modifier.fillMaxWidth().widthIn(max = 360.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(20.dp)) {
                Text(
                    text = when {
                        isVictory -> "VITTORIA LIVELLO ${campaignLevel?.number ?: ""}!"
                        isTimeout -> "TEMPO SCADUTO"
                        else -> "FINE PARTITA"
                    },
                    color = if (isVictory) ArenaPalette.GoldLight else ArenaPalette.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center,
                )

                if (isVictory) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (s in 1..3) {
                            StarGlyph(filled = earnedStars >= s, size = 30.dp)
                        }
                    }
                }

                if (settlement?.unlockedMythicSet == true) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(color = Color(0xFF3E1807), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.5.dp, ArenaPalette.Gold)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            CrownIcon(size = 20.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "SET MITICO \"SIGNORE DELLA FORNACE\" SBLOCCATO!",
                                color = ArenaPalette.GoldLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(score.toString().padStart(6, '0'), color = ArenaPalette.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                Text("RIGHE $lines", color = ArenaPalette.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                if (settlement != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(color = ArenaPalette.Obsidian, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Color(0xFF00838F)), modifier = Modifier.fillMaxWidth()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                DigitalTileIcon(size = 18.dp)
                                Text("+${settlement.totalTilesEarned} PIASTRELLE DIGITALI", color = ArenaPalette.CyanUv, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            val parts = buildList {
                                add("Punti: +${settlement.scoreTiles}")
                                if (settlement.firstClearBonus > 0) add("1ª vittoria: +${settlement.firstClearBonus}")
                                if (settlement.starBonus > 0) add("Stelle: +${settlement.starBonus}")
                            }
                            Text(parts.joinToString(" · "), color = ArenaPalette.TextSecondary, fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                if (onNextLevel != null) {
                    Button(
                        onClick = onNextLevel,
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaPalette.Crimson),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.5.dp, ArenaPalette.Gold),
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                    ) {
                        Text("LIVELLO SUCCESSIVO", color = ArenaPalette.White, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Button(
                    onClick = onRestart,
                    colors = ButtonDefaults.buttonColors(containerColor = if (onNextLevel == null) ArenaPalette.Crimson else ArenaPalette.CardHighlight),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                ) {
                    Text(if (isVictory) "RIGIOCA" else "RITENTA", color = ArenaPalette.White, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onReturnHome,
                    border = BorderStroke(1.5.dp, ArenaPalette.CyanUv.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                ) {
                    Text("TORNA ALLA LOBBY", color = ArenaPalette.CyanUv, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onExitApp,
                    border = BorderStroke(1.5.dp, ArenaPalette.CrimsonBright),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                ) {
                    Text("ESCI DALL'APP", color = ArenaPalette.CrimsonSoft, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
