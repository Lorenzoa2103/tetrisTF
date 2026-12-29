package com.lorenzoa2103.tecnoblocks.advanced.engine

import kotlin.random.Random

class BagRandomizer(private val random: Random = Random.Default) {
    private val bag = ArrayDeque<Int>()

    fun nextShapeId(): Int {
        if (bag.isEmpty()) {
            val fresh = MutableList(TetrominoShape.COUNT) { it }
            fresh.shuffle(random)
            bag.addAll(fresh)
        }
        return bag.removeFirst()
    }

    fun reset() {
        bag.clear()
    }
}
