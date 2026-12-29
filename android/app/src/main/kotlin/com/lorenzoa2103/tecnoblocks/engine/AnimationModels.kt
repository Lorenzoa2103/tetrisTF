package com.lorenzoa2103.tecnoblocks.engine

/**
 * Pure animation state models for the robotic arm transfer, return arc, and forklift bay.
 */
data class SpawnAnimation(
    val piece: Piece,
    val shapeId: Int,
    var progressMs: Float = 0f,
    val durationMs: Float = 520f,
) {
    val normalized: Float get() = (progressMs / durationMs).coerceIn(0f, 1f)
    val isComplete: Boolean get() = progressMs >= durationMs
}

data class ArmReturnAnimation(
    val fromPieceX: Int,
    val fromPieceY: Int,
    val fromShapeWidthCols: Int,
    val fromShapeHeightRows: Int,
    var progressMs: Float = 0f,
    val durationMs: Float = 380f,
) {
    val normalized: Float get() = (progressMs / durationMs).coerceIn(0f, 1f)
    val isComplete: Boolean get() = progressMs >= durationMs
}

data class ForkliftAnimation(
    val rows: List<IntArray>,
    var progressMs: Float = 0f,
    val durationMs: Float = 2400f,
) {
    val normalized: Float get() = (progressMs / durationMs).coerceIn(0f, 1f)
    val isComplete: Boolean get() = progressMs >= durationMs
}

sealed class GameEvent {
    data object PieceMoved : GameEvent()
    data object PieceRotated : GameEvent()
    data object PieceLocked : GameEvent()
    data object HardDropped : GameEvent()
    data class LinesCleared(val count: Int) : GameEvent()
    data class NewHighScore(val score: Int) : GameEvent()
    data object GameOver : GameEvent()
}
