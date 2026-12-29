package com.lorenzoa2103.tecnoblocks.advanced.engine

import com.lorenzoa2103.tecnoblocks.advanced.model.CampaignLevel

sealed class GameMode {
    data object FreePlay : GameMode()
    data class Campaign(val level: CampaignLevel) : GameMode()
}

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

data class BayAnimation(
    val rows: List<IntArray>,
    var progressMs: Float = 0f,
    val durationMs: Float = 2400f,
) {
    val normalized: Float get() = (progressMs / durationMs).coerceIn(0f, 1f)
    val isComplete: Boolean get() = progressMs >= durationMs
}

data class ScorePopup(
    val headline: String,
    val subtitle: String,
    val isBig: Boolean,
    val isOverdrive: Boolean,
    var ageMs: Float = 0f,
    val durationMs: Float = 1350f,
) {
    val normalized: Float get() = (ageMs / durationMs).coerceIn(0f, 1f)
    val isComplete: Boolean get() = ageMs >= durationMs
}

sealed class ArenaGameEvent {
    data object PieceMoved : ArenaGameEvent()
    data object PieceRotated : ArenaGameEvent()
    data object PieceLocked : ArenaGameEvent()
    data object HardDropped : ArenaGameEvent()
    data class LinesCleared(val breakdown: ScoreClearBreakdown) : ArenaGameEvent()
    data class ComboTierUp(val tier: ComboTier) : ArenaGameEvent()
    data class NewHighScore(val score: Int) : ArenaGameEvent()
    data class LevelVictory(val stars: Int) : ArenaGameEvent()
    data object GameOver : ArenaGameEvent()
    data class SpawnReleased(val pieceColCenter: Float, val pieceRow: Int) : ArenaGameEvent()
}

/**
 * Pure Kotlin game engine for TecnoBlocks Arena supporting Free Play and 18-level
 * Campaign objectives, timed combo multipliers, screen shake feedback, and animated popups.
 */
class ArenaGameEngine(
    val mode: GameMode = GameMode.FreePlay,
    initialHighScore: Int = 0,
    private val randomizer: BagRandomizer = BagRandomizer(),
    private val onEvent: (ArenaGameEvent) -> Unit = {},
) {
    companion object {
        val LINE_SCORES = intArrayOf(0, 100, 300, 500, 800)
    }

    val campaignLevel: CampaignLevel? = (mode as? GameMode.Campaign)?.level
    val grid: Grid = Grid()
    val gravity: Gravity = Gravity(initialMultiplier = campaignLevel?.initialGravityMultiplier ?: 1.0)
    val comboTracker: ComboMultiplierTracker = ComboMultiplierTracker()

    var piece: Piece = Piece(randomizer.nextShapeId())
        private set
    var nextShapeId: Int = randomizer.nextShapeId()
        private set

    var score: Int = 0
        private set
    var highScore: Int = initialHighScore
        private set
    var isNewHighScore: Boolean = false
        private set
    var lines: Int = 0
        private set
    var multiLineClears: Int = 0
        private set
    var level: Int = 1
        private set
    var elapsedMs: Float = 0f
        private set
    var isPaused: Boolean = false
        private set
    var isGameOver: Boolean = false
        private set
    var isVictory: Boolean = false
        private set
    var earnedStars: Int = 0
        private set
    var isTimeoutDefeat: Boolean = false
        private set

    var spawnAnimation: SpawnAnimation? = null
        private set
    var armReturnAnimation: ArmReturnAnimation? = null
        private set
    var bayAnimation: BayAnimation? = null
        private set
    val bayQueue: ArrayDeque<List<IntArray>> = ArrayDeque()
    var activePopup: ScorePopup? = null
        private set
    var screenShakeMs: Float = 0f
        private set
    var flashAlpha: Float = 0f
        private set

    init {
        campaignLevel?.let { lvl ->
            if (lvl.garbageRows > 0) {
                grid.seedGarbageRows(lvl.garbageRows, lvl.garbageSeed)
            }
        }
    }

    val isPlayableInputActive: Boolean
        get() = !isPaused && !isGameOver && !isVictory && spawnAnimation == null

    val remainingTimeSeconds: Int?
        get() {
            val limit = campaignLevel?.timeLimitSeconds ?: return null
            val remaining = (limit - (elapsedMs / 1000f)).coerceAtLeast(0f)
            return kotlin.math.ceil(remaining).toInt()
        }

    fun update(dtMs: Float) {
        if (isPaused || dtMs <= 0f) return

        updateBayAnimation(dtMs)
        updateArmReturnAnimation(dtMs)

        activePopup?.let { popup ->
            popup.ageMs += dtMs
            if (popup.isComplete) activePopup = null
        }
        if (screenShakeMs > 0f) {
            screenShakeMs = (screenShakeMs - dtMs).coerceAtLeast(0f)
        }
        if (flashAlpha > 0f) {
            flashAlpha = (flashAlpha - dtMs / 360f).coerceAtLeast(0f)
        }

        if (isGameOver || isVictory) return

        elapsedMs += dtMs
        comboTracker.update(dtMs)

        // Check campaign time limit
        val limit = campaignLevel?.timeLimitSeconds
        if (limit != null && elapsedMs >= limit * 1000f) {
            isTimeoutDefeat = true
            isGameOver = true
            onEvent(ArenaGameEvent.GameOver)
            return
        }

        val activeSpawn = spawnAnimation
        if (activeSpawn != null) {
            activeSpawn.progressMs += dtMs
            if (activeSpawn.isComplete) {
                completeSpawnAnimation()
            }
            return
        }

        if (gravity.updateProgress(dtMs.toDouble())) {
            movePieceDown(emitLockEvent = true)
        }
    }

    fun moveHorizontal(dx: Int): Boolean {
        if (!isPlayableInputActive || dx == 0) return false
        val step = if (dx > 0) 1 else -1
        var moved = false
        repeat(kotlin.math.abs(dx)) {
            if (tryMove(step, 0)) moved = true
        }
        if (moved) onEvent(ArenaGameEvent.PieceMoved)
        return moved
    }

    fun rotate(): Boolean {
        if (!isPlayableInputActive) return false
        val rotated = WallKick.tryRotate(grid, piece)
        if (rotated) onEvent(ArenaGameEvent.PieceRotated)
        return rotated
    }

    fun softDropStep(): Boolean {
        if (!isPlayableInputActive) return false
        return movePieceDown(emitLockEvent = true)
    }

    fun hardDrop(): Int {
        if (!isPlayableInputActive) return 0
        var rowsDropped = 0
        gravity.resetProgress()
        while (tryMove(0, 1)) {
            rowsDropped++
        }
        screenShakeMs = 110f
        onEvent(ArenaGameEvent.HardDropped)
        handlePieceLanding(emitLockEvent = false)
        return rowsDropped
    }

    fun togglePause() {
        if (isGameOver || isVictory) return
        isPaused = !isPaused
    }

    fun setPaused(paused: Boolean) {
        if ((isGameOver || isVictory) && paused) return
        isPaused = paused
    }

    fun restart() {
        grid.clear()
        campaignLevel?.let { lvl ->
            if (lvl.garbageRows > 0) {
                grid.seedGarbageRows(lvl.garbageRows, lvl.garbageSeed)
            }
        }
        gravity.reset(campaignLevel?.initialGravityMultiplier ?: 1.0)
        comboTracker.reset()
        randomizer.reset()
        spawnAnimation = null
        armReturnAnimation = null
        bayAnimation = null
        bayQueue.clear()
        activePopup = null
        screenShakeMs = 0f
        flashAlpha = 0f
        score = 0
        lines = 0
        multiLineClears = 0
        level = 1
        elapsedMs = 0f
        isNewHighScore = false
        isGameOver = false
        isVictory = false
        isTimeoutDefeat = false
        earnedStars = 0
        isPaused = false
        piece = Piece(randomizer.nextShapeId())
        nextShapeId = randomizer.nextShapeId()
    }

    fun ghostY(): Int = grid.computeGhostY(piece)

    private fun tryMove(dx: Int, dy: Int): Boolean {
        val fits = grid.canFitShape(piece.shape, piece.x + dx, piece.y + dy)
        if (fits) piece.move(dx, dy)
        return fits
    }

    private fun movePieceDown(emitLockEvent: Boolean): Boolean {
        gravity.resetProgress()
        val moved = tryMove(0, 1)
        if (!moved) {
            handlePieceLanding(emitLockEvent = emitLockEvent)
        }
        return moved
    }

    private fun handlePieceLanding(emitLockEvent: Boolean) {
        grid.lockPiece(piece)

        val clearedRows = grid.clearCompleteLines()
        if (clearedRows.isNotEmpty()) {
            val count = clearedRows.size
            lines += count
            if (count >= 2) multiLineClears++
            level = 1 + lines / 10

            val baseScore = LINE_SCORES[count.coerceAtMost(4)]
            val breakdown = comboTracker.onLinesCleared(count, baseScore, level)
            score += breakdown.pointsAwarded

            if (score > highScore && mode is GameMode.FreePlay) {
                highScore = score
                isNewHighScore = true
                onEvent(ArenaGameEvent.NewHighScore(highScore))
            }

            activePopup = ScorePopup(
                headline = breakdown.popupHeadline,
                subtitle = breakdown.popupSubtitle,
                isBig = count >= 2 || breakdown.comboTier.level >= 3,
                isOverdrive = breakdown.comboTier == ComboTier.OVERDRIVE || count >= 4,
            )
            if (count >= 2) {
                screenShakeMs = if (count >= 4) 280f else 170f
                flashAlpha = if (count >= 4) 0.55f else 0.25f
            }

            bayQueue.addLast(clearedRows)
            startNextBayAnimation()
            onEvent(ArenaGameEvent.LinesCleared(breakdown))
            if (breakdown.didTierIncrease && breakdown.comboTier.level >= 2) {
                onEvent(ArenaGameEvent.ComboTierUp(breakdown.comboTier))
            }
        } else if (emitLockEvent) {
            onEvent(ArenaGameEvent.PieceLocked)
        }

        // Check campaign objective victory right after landing
        val lvl = campaignLevel
        if (lvl != null &&
            lines >= lvl.targetLines &&
            score >= lvl.targetScore &&
            multiLineClears >= lvl.minMultiLineClears
        ) {
            isVictory = true
            earnedStars = lvl.evaluateStars(score)
            onEvent(ArenaGameEvent.LevelVictory(earnedStars))
            return
        }

        val nextPiece = Piece(nextShapeId)
        if (grid.canFitShape(nextPiece.shape, nextPiece.x, nextPiece.y)) {
            spawnAnimation = SpawnAnimation(
                piece = nextPiece,
                shapeId = nextPiece.shapeId,
                progressMs = 0f,
                durationMs = 520f,
            )
            armReturnAnimation = null
        } else {
            isGameOver = true
            onEvent(ArenaGameEvent.GameOver)
        }
    }

    private fun completeSpawnAnimation() {
        val animation = spawnAnimation ?: return
        piece = animation.piece
        nextShapeId = randomizer.nextShapeId()
        spawnAnimation = null
        armReturnAnimation = ArmReturnAnimation(
            fromPieceX = animation.piece.x,
            fromPieceY = animation.piece.y,
            fromShapeWidthCols = animation.piece.widthCols,
            fromShapeHeightRows = animation.piece.heightRows,
            progressMs = 0f,
            durationMs = 380f,
        )
        onEvent(ArenaGameEvent.SpawnReleased(animation.piece.x + animation.piece.widthCols / 2f, animation.piece.y))
    }

    private fun updateArmReturnAnimation(dtMs: Float) {
        val animation = armReturnAnimation ?: return
        animation.progressMs += dtMs
        if (animation.isComplete) armReturnAnimation = null
    }

    private fun startNextBayAnimation() {
        if (bayAnimation == null && bayQueue.isNotEmpty()) {
            bayAnimation = BayAnimation(rows = bayQueue.removeFirst())
        }
    }

    private fun updateBayAnimation(dtMs: Float) {
        val animation = bayAnimation ?: return
        animation.progressMs += dtMs
        if (animation.isComplete) {
            bayAnimation = null
            startNextBayAnimation()
        }
    }
}
