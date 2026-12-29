package com.lorenzoa2103.tecnoblocks.engine

/**
 * Pure Kotlin game controller coordinating board state, 7-bag piece generation,
 * wall-kick rotations, gravity, scoring, forklift queue, and robotic arm animations.
 */
class GameEngine(
    initialHighScore: Int = 0,
    private val randomizer: BagRandomizer = BagRandomizer(),
    private val onEvent: (GameEvent) -> Unit = {},
) {
    companion object {
        val LINE_SCORES = intArrayOf(0, 100, 300, 500, 800)
    }

    val grid: Grid = Grid()
    val gravity: Gravity = Gravity()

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
    var level: Int = 1
        private set
    var isPaused: Boolean = false
        private set
    var isGameOver: Boolean = false
        private set

    var spawnAnimation: SpawnAnimation? = null
        private set
    var armReturnAnimation: ArmReturnAnimation? = null
        private set
    var forkliftAnimation: ForkliftAnimation? = null
        private set
    val forkliftQueue: ArrayDeque<List<IntArray>> = ArrayDeque()

    /**
     * Advances the simulation and animations by [dtMs] milliseconds.
     */
    fun update(dtMs: Float) {
        if (isPaused || dtMs <= 0f) return

        updateForkliftAnimation(dtMs)
        updateArmReturnAnimation(dtMs)

        val activeSpawn = spawnAnimation
        if (activeSpawn != null) {
            activeSpawn.progressMs += dtMs
            if (activeSpawn.isComplete) {
                completeSpawnAnimation()
            }
            return
        }

        if (isGameOver) return

        if (gravity.updateProgress(dtMs.toDouble())) {
            movePieceDown(emitLockEvent = true)
        }
    }

    val isPlayableInputActive: Boolean
        get() = !isPaused && !isGameOver && spawnAnimation == null

    fun moveHorizontal(dx: Int): Boolean {
        if (!isPlayableInputActive || dx == 0) return false
        val step = if (dx > 0) 1 else -1
        var moved = false
        val count = kotlin.math.abs(dx)
        repeat(count) {
            if (tryMove(step, 0)) {
                moved = true
            }
        }
        if (moved) {
            onEvent(GameEvent.PieceMoved)
        }
        return moved
    }

    fun rotate(): Boolean {
        if (!isPlayableInputActive) return false
        val rotated = WallKick.tryRotate(grid, piece)
        if (rotated) {
            onEvent(GameEvent.PieceRotated)
        }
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
        onEvent(GameEvent.HardDropped)
        handlePieceLanding(emitLockEvent = false)
        return rowsDropped
    }

    fun togglePause() {
        if (isGameOver) return
        isPaused = !isPaused
    }

    fun setPaused(paused: Boolean) {
        if (isGameOver && paused) return
        isPaused = paused
    }

    fun restart() {
        grid.clear()
        gravity.reset()
        randomizer.reset()
        spawnAnimation = null
        armReturnAnimation = null
        forkliftAnimation = null
        forkliftQueue.clear()
        score = 0
        lines = 0
        level = 1
        isNewHighScore = false
        isGameOver = false
        isPaused = false
        piece = Piece(randomizer.nextShapeId())
        nextShapeId = randomizer.nextShapeId()
    }

    /**
     * Test/helper method to inspect ghost row of active piece.
     */
    fun ghostY(): Int = grid.computeGhostY(piece)

    private fun tryMove(dx: Int, dy: Int): Boolean {
        val fits = grid.canFitShape(piece.shape, piece.x + dx, piece.y + dy)
        if (fits) {
            piece.move(dx, dy)
        }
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
            level = 1 + lines / 10
            score += LINE_SCORES[count.coerceAtMost(4)]
            if (score > highScore) {
                highScore = score
                isNewHighScore = true
                onEvent(GameEvent.NewHighScore(highScore))
            }
            forkliftQueue.addLast(clearedRows)
            startNextForklift()
            onEvent(GameEvent.LinesCleared(count))
        } else if (emitLockEvent) {
            onEvent(GameEvent.PieceLocked)
        }

        val nextPiece = Piece(nextShapeId)
        if (grid.canFitShape(nextPiece.shape, nextPiece.x, nextPiece.y)) {
            startSpawnAnimation(nextPiece)
        } else {
            isGameOver = true
            onEvent(GameEvent.GameOver)
        }
    }

    private fun startSpawnAnimation(nextPiece: Piece) {
        armReturnAnimation = null
        spawnAnimation = SpawnAnimation(
            piece = nextPiece,
            shapeId = nextPiece.shapeId,
            progressMs = 0f,
            durationMs = 520f,
        )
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
    }

    private fun updateArmReturnAnimation(dtMs: Float) {
        val animation = armReturnAnimation ?: return
        animation.progressMs += dtMs
        if (animation.isComplete) {
            armReturnAnimation = null
        }
    }

    private fun startNextForklift() {
        if (forkliftAnimation == null && forkliftQueue.isNotEmpty()) {
            forkliftAnimation = ForkliftAnimation(
                rows = forkliftQueue.removeFirst(),
                progressMs = 0f,
                durationMs = 2400f,
            )
        }
    }

    private fun updateForkliftAnimation(dtMs: Float) {
        val animation = forkliftAnimation ?: return
        animation.progressMs += dtMs
        if (animation.isComplete) {
            forkliftAnimation = null
            startNextForklift()
        }
    }
}
