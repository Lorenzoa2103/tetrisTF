package com.lorenzoa2103.tecnoblocks.advanced.ui.screens

import android.graphics.BitmapFactory
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.Brush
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
    var ambientTimeMs by remember { mutableFloatStateOf(0f) }

    // 1.7s skippable cinematic end-match sequence state
    var endAnimElapsedMs by remember(mode) { mutableFloatStateOf(0f) }
    var victoryBurstFired by remember(mode) { mutableStateOf(false) }
    var revealedStarsCount by remember(mode) { mutableIntStateOf(0) }

    val particles = remember { ParticlePool(96) }
    val scratchPath = remember { Path() }
    val lavaPath = remember { Path() }
    val logoBitmap = remember(context) {
        BitmapFactory.decodeResource(context.resources, R.drawable.tf_logo).asImageBitmap()
    }

    var latestLayout by remember { mutableStateOf<ArenaLayoutMetrics?>(null) }
    var emberAccumMs by remember { mutableFloatStateOf(0f) }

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

                val layout = latestLayout
                if (layout != null) {
                    when (event) {
                        is ArenaGameEvent.SpawnReleased -> {
                            val sx = layout.gridLeft + event.pieceColCenter * layout.blockSize
                            val sy = layout.gridTop + event.pieceRow * layout.blockSize
                            when (activeSpawner) {
                                SpawnerId.DIGITAL_PRINTER -> {
                                    particles.spawnSteamPuff(sx - 20f, layout.bannerBottom + 22f * layout.density, -26f, -14f, 10f)
                                    particles.spawnSteamPuff(sx + 20f, layout.bannerBottom + 22f * layout.density, 26f, -14f, 10f)
                                }
                                SpawnerId.HYDRAULIC_PRESS -> {
                                    particles.spawnSteamPuff(sx - 28f, layout.bannerBottom + 34f * layout.density, -72f, -10f, 12f)
                                    particles.spawnSteamPuff(sx + 28f, layout.bannerBottom + 34f * layout.density, 72f, -10f, 12f)
                                }
                                SpawnerId.OVERHEAD_CRANE -> particles.spawnSparks(sx, sy, 10, 0xFFFFD54FL)
                                SpawnerId.CYBER_TWIN_ARM -> particles.spawnSparks(sx, sy, 8, 0xFF00E5FFL)
                                SpawnerId.ROYAL_MAGMA_CLAW -> {
                                    particles.spawnSteamPuff(sx, sy - 10f, 0f, -22f, 12f, darkSmoke = true)
                                    particles.spawnSparks(sx, sy, 12, 0xFFFFAB40L)
                                }
                                SpawnerId.CLASSIC_ARM -> Unit
                            }
                        }
                        is ArenaGameEvent.LinesCleared -> {
                            val burstCol = if (event.breakdown.linesCleared >= 4) 0xFFFFD600L else if (event.breakdown.linesCleared >= 2) 0xFFD500F9L else 0xFF00E5FFL
                            particles.spawnLineBurst(
                                layout.gridLeft,
                                layout.gridTop + layout.gridHeight * 0.65f,
                                layout.gridWidth,
                                if (event.breakdown.linesCleared >= 2) 28 else 12,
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

    val isMatchEnded = engine.isVictory || engine.isGameOver

    // Settle rewards once upon victory or defeat
    LaunchedEffect(isMatchEnded, frameTick) {
        if (isMatchEnded && settlement == null) {
            settlement = onSettleMatch(
                engine.score,
                mode is GameMode.FreePlay,
                activeCampaign,
                engine.isVictory,
                engine.earnedStars,
            )
        }
    }

    // Feed live combo tier level to streaming BGM for dynamic adrenaline boost
    LaunchedEffect(engine.comboTracker.currentTier, isMatchEnded) {
        soundManager.setComboIntensity(if (isMatchEnded) 0 else engine.comboTracker.currentTier.level)
    }

    BackHandler(enabled = !showGuide && !isMatchEnded) {
        engine.togglePause()
    }

    // 60fps simulation loop + cinematic end-match timeline
    LaunchedEffect(engine) {
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                if (last != 0L) {
                    val dtMs = ((now - last) / 1_000_000f).coerceIn(0f, 50f)
                    ambientTimeMs += dtMs
                    engine.update(dtMs)
                    particles.update(dtMs)

                    if (engine.isVictory || engine.isGameOver) {
                        endAnimElapsedMs = (endAnimElapsedMs + dtMs).coerceAtMost(3200f)
                        val layout = latestLayout
                        if (engine.isVictory && !victoryBurstFired && layout != null) {
                            victoryBurstFired = true
                            particles.spawnLineBurst(layout.gridLeft, layout.gridTop + layout.gridHeight * 0.40f, layout.gridWidth, 34, 0xFFFFD600L)
                            particles.spawnSparks(layout.gridLeft + layout.gridWidth * 0.5f, layout.gridTop + layout.gridHeight * 0.35f, 22, 0xFF2ED573L, 1.3f)
                        }
                    }

                    val layout = latestLayout
                    if (layout != null && (activeArena == ArenaThemeId.BLAST_FURNACE || activeArena == ArenaThemeId.LAVA_THRONE)) {
                        emberAccumMs += dtMs
                        val interval = if (activeArena == ArenaThemeId.LAVA_THRONE) 90f else 180f
                        if (emberAccumMs >= interval) {
                            emberAccumMs = 0f
                            particles.spawnLavaEmber(Random.nextFloat() * layout.width, layout.bayTop, if (activeArena == ArenaThemeId.LAVA_THRONE) 1.25f else 0.85f)
                        }
                    }
                }
                last = now
                frameTick++
            }
        }
    }

    // Staggered 1-by-1 star lock-in haptic + chime once the result card opens
    LaunchedEffect(endAnimElapsedMs >= 1350f, engine.isVictory, engine.earnedStars) {
        if (endAnimElapsedMs >= 1350f && engine.isVictory) {
            val targetStars = engine.earnedStars
            for (s in 1..targetStars) {
                kotlinx.coroutines.delay(220L)
                revealedStarsCount = s
                soundManager.playStarTick()
                if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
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

    val isOverlayOpen = showGuide || engine.isPaused || isMatchEnded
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
                        val defeatShake = if (engine.isGameOver && endAnimElapsedMs < 420f) 420f - endAnimElapsedMs else 0f
                        val shake = maxOf(engine.screenShakeMs, defeatShake)
                        if (shake > 0f) {
                            val amp = (shake / 220f) * 8f * density.density
                            translationX = sin(ambientTimeMs * 0.14f) * amp
                            translationY = sin(ambientTimeMs * 0.21f) * amp * 0.6f
                        }
                    },
            ) {
                @Suppress("UNUSED_EXPRESSION")
                frameTick

                // 1. Upgraded realistic arena backdrop
                drawArenaBackdrop(activeArena, layout.width, layout.height, layout.bannerBottom, layout.bayTop, ambientTimeMs, lavaPath)

                // 2. Top banner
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

                listOf(layout.scoreBoxRect, layout.previewBoxRect).forEach { r ->
                    val ins = 2.5f * layout.density
                    drawRoundRect(arenaColors.cardBorder, Offset(r.left, r.top), Size(r.width, r.height), CornerRadius(9f * layout.density))
                    drawRoundRect(arenaColors.cardBg, Offset(r.left + ins, r.top + ins), Size((r.width - ins * 2f).coerceAtLeast(1f), (r.height - ins * 2f).coerceAtLeast(1f)), CornerRadius(7f * layout.density))
                }

                // 3. Playfield grid (with progressive "furnace shutdown" petrification sweep on defeat!)
                val bp = 3f * layout.density
                drawRoundRect(arenaColors.gridBorder, Offset(layout.gridLeft - bp, layout.gridTop - bp), Size(layout.gridWidth + bp * 2f, layout.gridHeight + bp * 2f), CornerRadius(4f * layout.density))
                val defeatRowSweep = if (engine.isGameOver) ((endAnimElapsedMs / 620f) * Grid.ROWS).toInt() else -1

                for (r in 0 until Grid.ROWS) {
                    val row = engine.grid.matrix[r]
                    val y = layout.gridTop + r * layout.blockSize
                    val petrified = defeatRowSweep >= 0 && r <= defeatRowSweep
                    for (c in 0 until Grid.COLS) {
                        val sid = row[c]
                        val x = layout.gridLeft + c * layout.blockSize
                        if (sid == Grid.EMPTY_BLOCK) {
                            drawRect(arenaColors.gridEmpty, Offset(x, y), Size((layout.blockSize - 1f).coerceAtLeast(1f), (layout.blockSize - 1f).coerceAtLeast(1f)))
                        } else {
                            drawSkinnedBlock(
                                color = if (petrified) Color(0xFF4A4E59) else shapeColorFor(sid),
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

                // Shockwave flash on Victory or big multi-line clear
                if (engine.flashAlpha > 0f || (engine.isVictory && endAnimElapsedMs < 550f)) {
                    val victoryFlash = if (engine.isVictory && endAnimElapsedMs < 550f) (1f - endAnimElapsedMs / 550f) * 0.45f else 0f
                    drawRect(
                        color = ArenaPalette.GoldBright.copy(alpha = maxOf(engine.flashAlpha * 0.45f, victoryFlash)),
                        topLeft = Offset(layout.gridLeft, layout.gridTop),
                        size = Size(layout.gridWidth, layout.gridHeight),
                    )
                }

                // 4. Ghost, active piece, and spawn target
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
                    val pCol = if (engine.isGameOver && endAnimElapsedMs > 120f) Color(0xFF5A5E6B) else shapeColorFor(piece.shapeId)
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

                // 5. Evolving bottom loading bay + realistic vehicle
                drawArenaBottomBay(layout, activeArena, activeSkin, engine.bayAnimation, ambientTimeMs, scratchPath)

                // 6. Upgraded realistic spawner machine + carried piece
                drawSpawnerMachine(activeSpawner, layout, armTarget, gripOpen, spawnAnim != null, spawnAnim?.normalized ?: 0f, ambientTimeMs, scratchPath)
                if (spawnAnim != null) {
                    drawSkinnedShapeCentered(spawnAnim.piece.shape, spawnAnim.piece.shapeId, armTarget.x, armTarget.y, previewBlock, activeSkin, ambientTimeMs, scratchPath)
                }

                // 7. Particles
                particles.draw(this, layout.density)
            }

            // Crisp HUD labels
            with(density) {
                Text(
                    text = "PROSSIMO",
                    color = ArenaPalette.TextSecondary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.7.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .offset { IntOffset(layout.previewBoxRect.left.roundToInt(), (layout.previewBoxRect.top + 5f * layout.density).roundToInt()) }
                        .width(layout.previewBoxRect.width.toDp()),
                )

                Box(
                    modifier = Modifier
                        .offset { IntOffset(layout.scoreBoxRect.left.roundToInt(), layout.scoreBoxRect.top.roundToInt()) }
                        .size(layout.scoreBoxRect.width.toDp(), layout.scoreBoxRect.height.toDp())
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1.1f), verticalArrangement = Arrangement.Center) {
                            Text("PUNTI", color = ArenaPalette.TextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            Text(engine.score.toString().padStart(6, '0'), color = ArenaPalette.White, fontSize = 16.sp, fontWeight = FontWeight.Black, maxLines = 1)
                        }
                        VerticalDivider(modifier = Modifier.fillMaxHeight(0.75f).padding(horizontal = 5.dp), color = ArenaPalette.Divider)
                        Column(modifier = Modifier.weight(1.15f), verticalArrangement = Arrangement.SpaceEvenly) {
                            if (activeCampaign != null) {
                                HudMiniStat("RIGHE", "${engine.lines}/${activeCampaign.targetLines}", ArenaPalette.CyanUv)
                                HudMiniStat("META PT", "${activeCampaign.targetScore}", ArenaPalette.GoldBright)
                                val rem = engine.remainingTimeSeconds
                                if (rem != null) {
                                    HudMiniStat("TEMPO", "${rem}s", if (rem <= 20) ArenaPalette.CrimsonSoft else ArenaPalette.TextSecondary)
                                } else if (activeCampaign.minMultiLineClears > 0) {
                                    HudMiniStat("DOPPIE+", "${engine.multiLineClears}/${activeCampaign.minMultiLineClears}", ArenaPalette.GoldLight)
                                }
                            } else {
                                HudMiniStat("RECORD", "${engine.highScore}", ArenaPalette.GoldBright)
                                HudMiniStat("RIGHE", "${engine.lines}", ArenaPalette.TextSecondary)
                                HudMiniStat("LIV.", "${engine.level}", ArenaPalette.CrimsonSoft)
                            }
                        }
                    }
                }

                // Pause button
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
                        onClick = { if (!showGuide && !isMatchEnded) engine.togglePause() },
                        shape = RoundedCornerShape(9.dp),
                        color = arenaColors.cardBg,
                        border = BorderStroke(1.8.dp, ArenaPalette.OutlineDark),
                        modifier = Modifier.size(layout.pauseButtonRect.width.toDp(), layout.pauseButtonRect.height.toDp()),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("⏸", color = ArenaPalette.White, fontSize = 15.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }

                // Compact Radial Combo Ring Medallion (docked top-left, never obstructs active pieces)
                val comboTier = engine.comboTracker.currentTier
                if (comboTier != ComboTier.NONE && !isMatchEnded) {
                    CompactComboRingBadge(
                        tier = comboTier,
                        fraction = engine.comboTracker.timerFraction,
                        remainingSeconds = engine.comboTracker.remainingSeconds,
                        timeMs = ambientTimeMs,
                        modifier = Modifier.offset {
                            IntOffset(
                                (layout.gridLeft + 6f * layout.density).roundToInt(),
                                (layout.gridTop + 6f * layout.density).roundToInt(),
                            )
                        },
                    )
                }

                // Vibrant Dice-Dreams-inspired Arcade Multiplier Callout in upper playfield band
                engine.activePopup?.let { popup ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    layout.gridLeft.roundToInt(),
                                    (layout.gridTop + layout.gridHeight * 0.14f).roundToInt(),
                                )
                            }
                            .width(layout.gridWidth.toDp()),
                    ) {
                        ArcadeMultiplierCallout(
                            headline = popup.headline,
                            subtitle = popup.subtitle,
                            isBig = popup.isBig,
                            isOverdrive = popup.isOverdrive,
                            normalizedAge = popup.normalized,
                        )
                    }
                }
            }
        }

        // First-launch gesture guide
        if (showGuide) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.78f)).padding(24.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ArenaPalette.CardBg,
                    border = BorderStroke(2.5.dp, ArenaPalette.Gold),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 350.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(20.dp)) {
                        OutlinedArcadeText("COMANDI TOUCH", fontSize = 20.sp, strokeWidthPx = 6f)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("◀ ▶ Trascina per spostare\nTAP per ruotare (con wall-kick)\n▼ Trascina giù lento: soft drop\n▼▼ Flick veloce giù: hard drop", color = ArenaPalette.TextSecondary, fontSize = 13.sp, lineHeight = 22.sp, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(16.dp))
                        Clash3DButton(
                            text = "INIZIA!",
                            style = ClashButtonStyle.GOLD,
                            height = 54.dp,
                            fontSize = 19.sp,
                            onClick = {
                                onMarkGestureGuideSeen()
                                showGuide = false
                                engine.setPaused(false)
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        // Pause & shared Settings/Loadout overlay
        if (!showGuide && engine.isPaused && !isMatchEnded) {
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
                    endAnimElapsedMs = 0f
                    victoryBurstFired = false
                    revealedStarsCount = 0
                    particles.clear()
                    engine.restart()
                },
                onReturnHome = onReturnHome,
                onExitApp = onExitApp,
            )
        }

        // 1.7s Skippable Cinematic End-Match Sequence (Board FX -> 3D Crest Slam -> Animated Card)
        if (isMatchEnded) {
            val skipInteraction = remember { MutableInteractionSource() }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(interactionSource = skipInteraction, indication = null) {
                        if (endAnimElapsedMs < 1350f) {
                            endAnimElapsedMs = 1350f
                        }
                    },
            ) {
                when {
                    // Phase 2: Giant 3D Crest Slam ("VITTORIA!" / "SCONFITTA")
                    endAnimElapsedMs in 420f..1349f -> {
                        val p = ((endAnimElapsedMs - 420f) / 360f).coerceIn(0f, 1f)
                        val crestScale = if (p < 0.7f) 2.2f - (p / 0.7f) * 1.25f else 0.95f + ((p - 0.7f) / 0.3f) * 0.08f
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.45f * p)),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = crestScale
                                    scaleY = crestScale
                                },
                            ) {
                                if (engine.isVictory) {
                                    CrownIcon(color = ArenaPalette.GoldBright, size = 64.dp)
                                }
                                OutlinedArcadeText(
                                    text = if (engine.isVictory) "VITTORIA!" else if (engine.isTimeoutDefeat) "TEMPO SCADUTO" else "SCONFITTA",
                                    fontSize = if (engine.isTimeoutDefeat) 30.sp else 40.sp,
                                    fillColor = if (engine.isVictory) ArenaPalette.GoldBright else ArenaPalette.CrimsonSoft,
                                    strokeWidthPx = 12f,
                                )
                            }
                        }
                    }

                    // Phase 3: Animated Match Result Card with 1-by-1 stars & rolling Piastrelle counter
                    endAnimElapsedMs >= 1350f -> {
                        val cardProgress = ((endAnimElapsedMs - 1350f) / 420f).coerceIn(0f, 1f)
                        val displayTiles = ((settlement?.totalTilesEarned ?: 0) * ((endAnimElapsedMs - 1350f) / 700f).coerceIn(0f, 1f)).roundToInt()

                        CinematicResultCard(
                            isVictory = engine.isVictory,
                            isTimeout = engine.isTimeoutDefeat,
                            campaignLevel = activeCampaign,
                            score = engine.score,
                            lines = engine.lines,
                            revealedStars = revealedStarsCount,
                            displayTiles = displayTiles,
                            settlement = settlement,
                            cardEnter = cardProgress,
                            onNextLevel = if (engine.isVictory && activeCampaign != null && activeCampaign.number < CampaignLevels.TOTAL_LEVELS) {
                                { onNextLevel(CampaignLevels.byNumber(activeCampaign.number + 1)) }
                            } else null,
                            onRestart = {
                                settlement = null
                                endAnimElapsedMs = 0f
                                victoryBurstFired = false
                                revealedStarsCount = 0
                                particles.clear()
                                engine.restart()
                            },
                            onReturnHome = onReturnHome,
                            onExitApp = onExitApp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HudMiniStat(label: String, value: String, valueColor: Color) {
    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Text(label, color = ArenaPalette.TextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        Text(value, color = valueColor, fontSize = 9.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun CinematicResultCard(
    isVictory: Boolean,
    isTimeout: Boolean,
    campaignLevel: CampaignLevel?,
    score: Int,
    lines: Int,
    revealedStars: Int,
    displayTiles: Int,
    settlement: MatchSettlement?,
    cardEnter: Float,
    onNextLevel: (() -> Unit)?,
    onRestart: () -> Unit,
    onReturnHome: () -> Unit,
    onExitApp: () -> Unit,
) {
    val borderCol = if (isVictory) ArenaPalette.GoldBright else ArenaPalette.CrimsonBright
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .padding(20.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ArenaPalette.CardBg,
            border = BorderStroke(3.dp, borderCol),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .graphicsLayer {
                    translationY = (1f - cardEnter) * 140f
                    alpha = cardEnter
                },
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .background(Brush.verticalGradient(listOf(Color(0xFF213A59), Color(0xFF102033))))
                    .padding(20.dp),
            ) {
                OutlinedArcadeText(
                    text = when {
                        isVictory -> "VITTORIA LIV. ${campaignLevel?.number ?: ""}!"
                        isTimeout -> "TEMPO SCADUTO"
                        else -> "SCONFITTA"
                    },
                    fontSize = 24.sp,
                    fillColor = if (isVictory) ArenaPalette.GoldBright else ArenaPalette.CrimsonSoft,
                    strokeWidthPx = 8f,
                )

                if (isVictory) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (s in 1..3) {
                            val active = revealedStars >= s
                            Box(
                                modifier = Modifier.graphicsLayer {
                                    val pop = if (active) 1.0f else 0.78f
                                    scaleX = pop; scaleY = pop
                                },
                            ) {
                                StarGlyph(filled = active, size = 34.dp)
                            }
                        }
                    }
                }

                if (settlement?.unlockedMythicSet == true) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(color = Color(0xFF421908), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.5.dp, ArenaPalette.GoldBright)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)) {
                            CrownIcon(size = 20.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("SET MITICO \"SIGNORE DELLA FORNACE\" SBLOCCATO!", color = ArenaPalette.GoldLight, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedArcadeText(score.toString().padStart(6, '0'), fontSize = 32.sp, strokeWidthPx = 8f)
                Text("RIGHE $lines", color = ArenaPalette.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)

                if (settlement != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = Color(0xFF0A1624),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, ArenaPalette.CyanUv),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                DigitalTileIcon(size = 20.dp)
                                OutlinedArcadeText("+$displayTiles PIASTRELLE", fontSize = 17.sp, fillColor = ArenaPalette.CyanUv, strokeWidthPx = 5f)
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            val breakdown = buildList {
                                add("Punti: +${settlement.scoreTiles}")
                                if (settlement.firstClearBonus > 0) add("1ª vittoria: +${settlement.firstClearBonus}")
                                if (settlement.starBonus > 0) add("Stelle: +${settlement.starBonus}")
                            }
                            Text(breakdown.joinToString(" · "), color = ArenaPalette.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                if (onNextLevel != null) {
                    Clash3DButton("AVANTI!", style = ClashButtonStyle.GOLD, height = 52.dp, fontSize = 18.sp, onClick = onNextLevel, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Clash3DButton(
                    text = if (isVictory) "RIGIOCA" else "RITENTA",
                    style = if (onNextLevel == null) ClashButtonStyle.GOLD else ClashButtonStyle.CYAN,
                    height = 48.dp,
                    fontSize = 16.sp,
                    onClick = onRestart,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Clash3DButton("LOBBY", style = ClashButtonStyle.STEEL, height = 44.dp, fontSize = 14.sp, onClick = onReturnHome, modifier = Modifier.weight(1f))
                    Clash3DButton("ESCI", style = ClashButtonStyle.CRIMSON, height = 44.dp, fontSize = 14.sp, onClick = onExitApp, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
