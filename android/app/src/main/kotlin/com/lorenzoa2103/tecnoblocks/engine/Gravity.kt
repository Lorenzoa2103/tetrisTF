package com.lorenzoa2103.tecnoblocks.engine

/**
 * Time-based drop accumulator matching src/gravity.py constants and progression.
 */
class Gravity(
    var speed: Double = GRAVITY_SPEED,
    var progress: Double = 0.0,
) {
    companion object {
        const val GRAVITY_SPEED = 2.0
        const val GRAVITY_ACCELERATION = 0.00001
        const val GRAVITY_THRESHOLD = 1000.0
    }

    fun resetProgress() {
        progress = 0.0
    }

    fun reset() {
        speed = GRAVITY_SPEED
        progress = 0.0
    }

    /**
     * Advances gravity by [dtMs] milliseconds and returns true when a row drop should occur.
     */
    fun updateProgress(dtMs: Double): Boolean {
        if (dtMs <= 0.0) return false
        speed += GRAVITY_ACCELERATION * dtMs
        progress += speed * dtMs
        return progress >= GRAVITY_THRESHOLD
    }
}
