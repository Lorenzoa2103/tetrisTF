package com.lorenzoa2103.tecnoblocks.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Pure touch gesture controls for the TecnoBlocks playfield:
 * - Horizontal drag: smooth cell-by-cell movement
 * - Short tap: rotate clockwise (with wall-kick)
 * - Slow downward drag: continuous soft drop
 * - Fast downward flick: immediate hard drop
 */
fun Modifier.tetrisGestures(
    blockSizeProvider: () -> Float,
    isInputEnabledProvider: () -> Boolean,
    onMoveHorizontal: (Int) -> Unit,
    onRotate: () -> Unit,
    onSoftDrop: () -> Unit,
    onHardDrop: () -> Unit,
): Modifier = composed {
    val currentBlockSize by rememberUpdatedState(blockSizeProvider)
    val currentInputEnabled by rememberUpdatedState(isInputEnabledProvider)
    val currentMoveHorizontal by rememberUpdatedState(onMoveHorizontal)
    val currentRotate by rememberUpdatedState(onRotate)
    val currentSoftDrop by rememberUpdatedState(onSoftDrop)
    val currentHardDrop by rememberUpdatedState(onHardDrop)

    val viewConfig = LocalViewConfiguration.current
    val hardDropVelocityThresholdPx = with(LocalDensity.current) { 850.dp.toPx() }
    val touchSlop = viewConfig.touchSlop

    pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            if (!currentInputEnabled()) {
                return@awaitEachGesture
            }

            val velocityTracker = VelocityTracker()
            velocityTracker.addPosition(down.uptimeMillis, down.position)

            val startPos = down.position
            val downTime = down.uptimeMillis
            var totalDx = 0f
            var totalDy = 0f
            var accumX = 0f
            var accumY = 0f
            var didHorizontalDrag = false
            var didSoftDrop = false
            var lastUpTime = downTime

            val pointerId = down.id

            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == pointerId } ?: break

                if (!change.pressed) {
                    velocityTracker.addPosition(change.uptimeMillis, change.position)
                    lastUpTime = change.uptimeMillis
                    change.consume()
                    break
                }

                if (!currentInputEnabled()) {
                    change.consume()
                    continue
                }

                val stepPx = (currentBlockSize() * 0.85f).coerceAtLeast(16f)
                val delta = change.position - change.previousPosition
                velocityTracker.addPosition(change.uptimeMillis, change.position)

                totalDx = change.position.x - startPos.x
                totalDy = change.position.y - startPos.y
                accumX += delta.x
                accumY += delta.y

                // Horizontal cell-by-cell dragging
                if (!didSoftDrop && abs(accumX) >= stepPx) {
                    val dir = if (accumX > 0f) 1 else -1
                    while (abs(accumX) >= stepPx) {
                        currentMoveHorizontal(dir)
                        accumX -= dir * stepPx
                        didHorizontalDrag = true
                        accumY = 0f
                    }
                    change.consume()
                } else if (
                    !didHorizontalDrag &&
                    accumY >= stepPx &&
                    totalDy > abs(totalDx) * 1.4f
                ) {
                    // Slow downward drag -> continuous soft drop
                    while (accumY >= stepPx) {
                        currentSoftDrop()
                        accumY -= stepPx
                        didSoftDrop = true
                    }
                    change.consume()
                }
            }

            if (!currentInputEnabled()) return@awaitEachGesture

            val blockSize = currentBlockSize().coerceAtLeast(16f)
            val velocityY = velocityTracker.calculateVelocity().y
            val distance = hypot(totalDx, totalDy)
            val durationMs = lastUpTime - downTime

            val isFastDownwardFlick =
                !didHorizontalDrag &&
                    velocityY > hardDropVelocityThresholdPx &&
                    totalDy > blockSize * 1.4f &&
                    totalDy > abs(totalDx) * 1.6f

            if (isFastDownwardFlick) {
                currentHardDrop()
            } else if (!didHorizontalDrag && !didSoftDrop && distance < touchSlop && durationMs < 260L) {
                currentRotate()
            }
        }
    }
}
