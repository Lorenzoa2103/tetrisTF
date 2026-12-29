package com.lorenzoa2103.tecnoblocks.advanced.engine

class Gravity(
    private val initialMultiplier: Double = 1.0,
    var speed: Double = GRAVITY_SPEED * initialMultiplier,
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

    fun reset(multiplier: Double = initialMultiplier) {
        speed = GRAVITY_SPEED * multiplier.coerceAtLeast(0.5)
        progress = 0.0
    }

    fun updateProgress(dtMs: Double): Boolean {
        if (dtMs <= 0.0) return false
        speed += GRAVITY_ACCELERATION * dtMs
        progress += speed * dtMs
        return progress >= GRAVITY_THRESHOLD
    }
}
