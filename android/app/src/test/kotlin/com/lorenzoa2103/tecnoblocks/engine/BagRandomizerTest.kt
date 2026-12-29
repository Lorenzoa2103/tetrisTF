package com.lorenzoa2103.tecnoblocks.engine

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Test

class BagRandomizerTest {
    @Test
    fun everyBatchOfSevenContainsEachTetrominoExactlyOnce() {
        val randomizer = BagRandomizer(Random(42))
        val expected = (0 until TetrominoShape.COUNT).toSet()

        repeat(15) { cycle ->
            val drawn = List(TetrominoShape.COUNT) { randomizer.nextShapeId() }
            assertEquals("Cycle $cycle must contain all 7 unique tetrominoes", expected, drawn.toSet())
        }
    }

    @Test
    fun reset_restartsCleanBag() {
        val randomizer = BagRandomizer(Random(7))
        // Draw 3 items then reset
        repeat(3) { randomizer.nextShapeId() }
        randomizer.reset()

        val fullBag = List(TetrominoShape.COUNT) { randomizer.nextShapeId() }
        assertEquals((0 until TetrominoShape.COUNT).toSet(), fullBag.toSet())
    }
}
