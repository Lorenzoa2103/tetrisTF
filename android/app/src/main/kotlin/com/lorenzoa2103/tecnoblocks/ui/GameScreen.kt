package com.lorenzoa2103.tecnoblocks.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.lorenzoa2103.tecnoblocks.R
import com.lorenzoa2103.tecnoblocks.data.PreferencesRepository
import com.lorenzoa2103.tecnoblocks.engine.GameEngine
import com.lorenzoa2103.tecnoblocks.engine.GameEvent

@Composable
fun GameScreen() {
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val density = LocalDensity.current

    val prefs = remember { PreferencesRepository(context) }
    var hapticsEnabled by remember { mutableStateOf(prefs.hapticsEnabled) }
    var showGestureGuide by remember { mutableStateOf(!prefs.hasSeenGestureGuide) }
    var frameTick by remember { mutableLongStateOf(0L) }

    val haptics = remember(view) {
        HapticController(view = view, isEnabledProvider = { hapticsEnabled })
    }

    val engine = remember {
        GameEngine(
            initialHighScore = prefs.highScore,
            onEvent = { event ->
                if (event is GameEvent.NewHighScore) {
                    prefs.highScore = event.score
                }
                haptics.onEvent(event)
            },
        ).also { created ->
            if (!prefs.hasSeenGestureGuide) {
                created.setPaused(true)
            }
        }
    }

    val logoBitmap = remember(context) {
        BitmapFactory.decodeResource(context.resources, R.drawable.tf_logo).asImageBitmap()
    }

    // 60fps simulation loop with 50ms frame clamp to prevent jumps after resume
    LaunchedEffect(engine) {
        var lastFrameNanos = 0L
        while (true) {
            withFrameNanos { nowNanos ->
                if (lastFrameNanos != 0L) {
                    val dtMs = ((nowNanos - lastFrameNanos) / 1_000_000f).coerceIn(0f, 50f)
                    engine.update(dtMs)
                }
                lastFrameNanos = nowNanos
                frameTick++
            }
        }
    }

    // Auto-pause when the app leaves the foreground
    DisposableEffect(lifecycleOwner, engine) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE && !engine.isGameOver) {
                engine.setPaused(true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val safeInsets = WindowInsets.safeDrawing.asPaddingValues()
    val topInsetPx = with(density) { safeInsets.calculateTopPadding().toPx() }
    val bottomInsetPx = with(density) { safeInsets.calculateBottomPadding().toPx() }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(TecnoPalette.Background),
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        val layout = remember(widthPx, heightPx, density.density, topInsetPx, bottomInsetPx) {
            GameLayoutMetrics.calculate(
                width = widthPx,
                height = heightPx,
                density = density.density,
                topInsetPx = topInsetPx,
                bottomInsetPx = bottomInsetPx,
            )
        }

        val gestureModifier = Modifier.tetrisGestures(
            blockSizeProvider = { layout.blockSize },
            isInputEnabledProvider = { !showGestureGuide && engine.isPlayableInputActive },
            onMoveHorizontal = { dx -> engine.moveHorizontal(dx) },
            onRotate = { engine.rotate() },
            onSoftDrop = { engine.softDropStep() },
            onHardDrop = { engine.hardDrop() },
        )

        GameCanvas(
            engine = engine,
            layout = layout,
            logoBitmap = logoBitmap,
            frameTick = frameTick,
            onPauseClick = {
                if (!showGestureGuide && !engine.isGameOver) {
                    engine.togglePause()
                }
            },
            modifier = gestureModifier,
        )

        // Read frameTick so overlays react immediately to state transitions from the game loop
        @Suppress("UNUSED_EXPRESSION")
        frameTick

        when {
            showGestureGuide -> GestureGuideOverlay(
                onStart = {
                    prefs.hasSeenGestureGuide = true
                    showGestureGuide = false
                    engine.setPaused(false)
                },
            )
            engine.isGameOver -> GameOverOverlay(
                score = engine.score,
                highScore = engine.highScore,
                lines = engine.lines,
                level = engine.level,
                isNewHighScore = engine.isNewHighScore,
                onRestart = { engine.restart() },
            )
            engine.isPaused -> PauseOverlay(
                hapticsEnabled = hapticsEnabled,
                onToggleHaptics = { enabled ->
                    hapticsEnabled = enabled
                    prefs.hapticsEnabled = enabled
                },
                onResume = { engine.setPaused(false) },
                onRestart = { engine.restart() },
            )
        }
    }
}
