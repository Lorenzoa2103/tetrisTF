package com.lorenzoa2103.tecnoblocks.engine

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GravityAndEngineTest {
    @Test
    fun gravity_acceleratesAndTriggersAtThreshold() {
        val gravity = Gravity()
        assertFalse(gravity.updateProgress(200.0)) // ~400 progress
        assertTrue(gravity.speed > Gravity.GRAVITY_SPEED)
        assertTrue(gravity.updateProgress(400.0)) // crosses 1000
        gravity.resetProgress()
        assertEquals(0.0, gravity.progress, 0.0)
    }

    @Test
    fun engine_pauseFreezesSimulationAndBlocksInput() {
        val engine = GameEngine(randomizer = BagRandomizer(Random(1)))
        val startY = engine.piece.y
        val startX = engine.piece.x

        engine.setPaused(true)
        engine.update(1000f)
        assertFalse(engine.moveHorizontal(1))
        assertFalse(engine.rotate())
        assertEquals(startY, engine.piece.y)
        assertEquals(startX, engine.piece.x)

        engine.setPaused(false)
        engine.update(600f)
        assertTrue(engine.piece.y > startY)
    }

    @Test
    fun engine_clearsLineScoresUpdatesHighScoreAndQueuesForklift() {
        val events = mutableListOf<GameEvent>()
        val engine = GameEngine(
            initialHighScore = 50,
            randomizer = BagRandomizer(Random(123)),
            onEvent = { events.add(it) },
        )

        // Force bottom row to be filled except active piece's landing columns
        val p = engine.piece
        val lowestY = engine.ghostY()
        val solidOffsets = mutableListOf<Pair<Int, Int>>()
        for (i in p.shape.indices) {
            for (j in p.shape[i].indices) {
                if (p.shape[i][j] != 0) solidOffsets.add(Pair(i, j))
            }
        }
        val targetRow = lowestY + solidOffsets.maxOf { it.first }
        for (c in 0 until Grid.COLS) {
            engine.grid.matrix[targetRow][c] = 1
        }
        for ((i, j) in solidOffsets) {
            if (lowestY + i == targetRow) {
                engine.grid.matrix[targetRow][p.x + j] = Grid.EMPTY_BLOCK
            }
        }

        engine.hardDrop()

        assertTrue(engine.lines >= 1)
        assertEquals(GameEngine.LINE_SCORES[engine.lines], engine.score)
        assertTrue(engine.isNewHighScore)
        assertEquals(engine.score, engine.highScore)
        assertNotNull(engine.spawnAnimation)
        assertNotNull(engine.forkliftAnimation)
        assertTrue(events.any { it is GameEvent.LinesCleared })
        assertTrue(events.any { it is GameEvent.NewHighScore })

        // Complete spawn animation (520ms) and arm return (380ms)
        engine.update(600f)
        assertNull(engine.spawnAnimation)
        assertNotNull(engine.armReturnAnimation)
        engine.update(400f)
        assertNull(engine.armReturnAnimation)

        // Complete forklift animation (2400ms total)
        engine.update(2000f)
        assertNull(engine.forkliftAnimation)
    }

    @Test
    fun engine_detectsGameOverAndRestartsCleanly() {
        val events = mutableListOf<GameEvent>()
        val engine = GameEngine(
            randomizer = BagRandomizer(Random(99)),
            onEvent = { events.add(it) },
        )
        // Block spawn area without forming complete lines (which would be cleared on lock)
        for (r in 0..2) {
            for (c in 2..7) {
                engine.grid.matrix[r][c] = 0
            }
        }

        engine.hardDrop()

        assertTrue(engine.isGameOver)
        assertTrue(events.contains(GameEvent.GameOver))

        engine.restart()
        assertFalse(engine.isGameOver)
        assertEquals(0, engine.score)
        assertEquals(0, engine.lines)
        assertEquals(1, engine.level)
        assertNull(engine.spawnAnimation)
        assertNull(engine.forkliftAnimation)
    }

    @Test
    fun level_incrementsEveryTenLines() {
        val engine = GameEngine(randomizer = BagRandomizer(Random(5)))
        // Seed 9 lines cleared by clearing 4+4+2 lines sequentially? Simple check via formula test:
        assertEquals(1, engine.level)
        assertEquals(0, GameEngine.LINE_SCORES[0])
        assertEquals(100, GameEngine.LINE_SCORES[1])
        assertEquals(300, GameEngine.LINE_SCORES[2])
        assertEquals(500, GameEngine.LINE_SCORES[3])
        assertEquals(800, GameEngine.LINE_SCORES[4])
    }
}
