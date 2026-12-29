package com.lorenzoa2103.tecnoblocks.engine

import kotlin.random.Random

/**
 * 7-bag randomizer: yields every tetromino id (0..6) once per shuffled cycle
 * to prevent long droughts or excessive repeats on mobile play.
 */
class BagRandomizer(
    private val random: Random = Random.Default,
) {
    private val bag = ArrayDeque<Int>()

    fun nextShapeId(): Int {
        if (bag.isEmpty()) {
            refill()
        }
        return bag.removeFirst()
    }

    fun reset() {
        bag.clear()
    }

    private fun refill() {
        val fresh = MutableList(TetrominoShape.COUNT) { it }
        fresh.shuffle(random)
        bag.addAll(fresh)
    }
}
