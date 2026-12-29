package com.lorenzoa2103.tecnoblocks.advanced.ui.render

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.SuspendingPointerInputModifierNode
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.hypot

/**
 * High-performance touch gesture modifier built on Modifier.Node + DelegatingNode
 * (zero Modifier.composed subcomposition overhead, per jetpack-compose-performance).
 */
fun Modifier.arenaTouchGestures(
    blockSizeProvider: () -> Float,
    isInputEnabledProvider: () -> Boolean,
    onMoveHorizontal: (Int) -> Unit,
    onRotate: () -> Unit,
    onSoftDrop: () -> Unit,
    onHardDrop: () -> Unit,
): Modifier = this then ArenaGestureElement(
    blockSizeProvider = blockSizeProvider,
    isInputEnabledProvider = isInputEnabledProvider,
    onMoveHorizontal = onMoveHorizontal,
    onRotate = onRotate,
    onSoftDrop = onSoftDrop,
    onHardDrop = onHardDrop,
)

private data class ArenaGestureElement(
    val blockSizeProvider: () -> Float,
    val isInputEnabledProvider: () -> Boolean,
    val onMoveHorizontal: (Int) -> Unit,
    val onRotate: () -> Unit,
    val onSoftDrop: () -> Unit,
    val onHardDrop: () -> Unit,
) : ModifierNodeElement<ArenaGestureNode>() {
    override fun create(): ArenaGestureNode = ArenaGestureNode(
        blockSizeProvider = blockSizeProvider,
        isInputEnabledProvider = isInputEnabledProvider,
        onMoveHorizontal = onMoveHorizontal,
        onRotate = onRotate,
        onSoftDrop = onSoftDrop,
        onHardDrop = onHardDrop,
    )

    override fun update(node: ArenaGestureNode) {
        node.blockSizeProvider = blockSizeProvider
        node.isInputEnabledProvider = isInputEnabledProvider
        node.onMoveHorizontal = onMoveHorizontal
        node.onRotate = onRotate
        node.onSoftDrop = onSoftDrop
        node.onHardDrop = onHardDrop
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "arenaTouchGestures"
    }
}

private class ArenaGestureNode(
    var blockSizeProvider: () -> Float,
    var isInputEnabledProvider: () -> Boolean,
    var onMoveHorizontal: (Int) -> Unit,
    var onRotate: () -> Unit,
    var onSoftDrop: () -> Unit,
    var onHardDrop: () -> Unit,
) : DelegatingNode(), CompositionLocalConsumerModifierNode {

    @Suppress("unused")
    private val pointerInputNode = delegate(
        SuspendingPointerInputModifierNode {
            val viewConfig = currentValueOf(LocalViewConfiguration)
            val density = currentValueOf(LocalDensity)
            val hardDropVelocityThresholdPx = with(density) { 850.dp.toPx() }
            val touchSlop = viewConfig.touchSlop

            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                if (!isInputEnabledProvider()) return@awaitEachGesture

                val velocityTracker = VelocityTracker()
                velocityTracker.addPosition(down.uptimeMillis, down.position)

                val startPos = down.position
                val downTime = down.uptimeMillis
                var totalDx = 0f
                var totalDy = 0f
                var accumX = 0f
                var accumY = 0f
                var didHorizontal = false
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
                    if (!isInputEnabledProvider()) {
                        change.consume()
                        continue
                    }

                    val stepPx = (blockSizeProvider() * 0.85f).coerceAtLeast(16f)
                    val delta = change.position - change.previousPosition
                    velocityTracker.addPosition(change.uptimeMillis, change.position)

                    totalDx = change.position.x - startPos.x
                    totalDy = change.position.y - startPos.y
                    accumX += delta.x
                    accumY += delta.y

                    if (!didSoftDrop && abs(accumX) >= stepPx) {
                        val dir = if (accumX > 0f) 1 else -1
                        while (abs(accumX) >= stepPx) {
                            onMoveHorizontal(dir)
                            accumX -= dir * stepPx
                            didHorizontal = true
                            accumY = 0f
                        }
                        change.consume()
                    } else if (!didHorizontal && accumY >= stepPx && totalDy > abs(totalDx) * 1.4f) {
                        while (accumY >= stepPx) {
                            onSoftDrop()
                            accumY -= stepPx
                            didSoftDrop = true
                        }
                        change.consume()
                    }
                }

                if (!isInputEnabledProvider()) return@awaitEachGesture

                val blockSize = blockSizeProvider().coerceAtLeast(16f)
                val velocityY = velocityTracker.calculateVelocity().y
                val distance = hypot(totalDx, totalDy)
                val durationMs = lastUpTime - downTime

                val isFastDownFlick =
                    !didHorizontal &&
                        velocityY > hardDropVelocityThresholdPx &&
                        totalDy > blockSize * 1.4f &&
                        totalDy > abs(totalDx) * 1.6f

                if (isFastDownFlick) {
                    onHardDrop()
                } else if (!didHorizontal && !didSoftDrop && distance < touchSlop && durationMs < 260L) {
                    onRotate()
                }
            }
        },
    )
}
