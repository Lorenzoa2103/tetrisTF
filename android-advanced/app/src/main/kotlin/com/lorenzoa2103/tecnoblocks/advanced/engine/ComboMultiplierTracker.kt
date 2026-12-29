package com.lorenzoa2103.tecnoblocks.advanced.engine

import kotlin.math.roundToInt

/**
 * Two-layer score multiplier system:
 *  - Instant Multi-Line multiplier: 1 line = x1, 2 = x2, 3 = x3, 4 = x4!
 *  - Escalating Timed Combo Tier: clearing rows before the timer runs out climbs tiers
 *    with stronger multipliers and shorter countdown windows:
 *    x1.1 (15s) -> x1.25 (12s) -> x1.5 (10s) -> x2.0 (7s) -> x2.5 (5s) -> x3.0 Overdrive (4s).
 */
enum class ComboTier(
    val level: Int,
    val multiplier: Float,
    val durationMs: Float,
    val label: String,
) {
    NONE(0, 1.0f, 0f, ""),
    TIER_1(1, 1.1f, 15_000f, "×1.1"),
    TIER_2(2, 1.25f, 12_000f, "×1.25"),
    TIER_3(3, 1.5f, 10_000f, "×1.5"),
    TIER_4(4, 2.0f, 7_000f, "×2.0"),
    TIER_5(5, 2.5f, 5_000f, "×2.5"),
    OVERDRIVE(6, 3.0f, 4_000f, "×3.0"),
    ;

    companion object {
        fun fromLevel(level: Int): ComboTier =
            entries[level.coerceIn(0, entries.lastIndex)]
    }
}

data class ScoreClearBreakdown(
    val pointsAwarded: Int,
    val linesCleared: Int,
    val lineMultiplier: Int,
    val comboMultiplier: Float,
    val comboTier: ComboTier,
    val didTierIncrease: Boolean,
    val timerDurationMs: Float,
) {
    val popupHeadline: String
        get() = when (linesCleared) {
            4 -> "TECNO-QUAD! ×4"
            3 -> "TRIPLA! ×3"
            2 -> "DOPPIA! ×2"
            else -> if (comboTier.level >= 2) "COMBO ${comboTier.label}" else "+$pointsAwarded"
        }

    val popupSubtitle: String
        get() = if (comboTier.level >= 1) {
            "+$pointsAwarded pt · ${comboTier.label}"
        } else {
            "+$pointsAwarded pt"
        }
}

class ComboMultiplierTracker {
    var currentTier: ComboTier = ComboTier.NONE
        private set

    var remainingMs: Float = 0f
        private set

    val timerFraction: Float
        get() = if (currentTier == ComboTier.NONE || currentTier.durationMs <= 0f) {
            0f
        } else {
            (remainingMs / currentTier.durationMs).coerceIn(0f, 1f)
        }

    val remainingSeconds: Float
        get() = (remainingMs / 1000f).coerceAtLeast(0f)

    fun update(dtMs: Float) {
        if (currentTier == ComboTier.NONE || dtMs <= 0f) return
        remainingMs -= dtMs
        if (remainingMs <= 0f) {
            reset()
        }
    }

    fun onLinesCleared(
        linesCleared: Int,
        baseLineScore: Int,
        speedLevel: Int,
    ): ScoreClearBreakdown {
        val safeLines = linesCleared.coerceIn(1, 4)
        val lineMultiplier = safeLines
        val prevLevel = currentTier.level

        val nextLevel = if (prevLevel == 0 || remainingMs <= 0f) {
            safeLines.coerceIn(1, ComboTier.OVERDRIVE.level)
        } else {
            (prevLevel + safeLines).coerceIn(1, ComboTier.OVERDRIVE.level)
        }

        currentTier = ComboTier.fromLevel(nextLevel)
        remainingMs = currentTier.durationMs

        val awarded = (baseLineScore * speedLevel.coerceAtLeast(1) * lineMultiplier * currentTier.multiplier).roundToInt()
        return ScoreClearBreakdown(
            pointsAwarded = awarded,
            linesCleared = safeLines,
            lineMultiplier = lineMultiplier,
            comboMultiplier = currentTier.multiplier,
            comboTier = currentTier,
            didTierIncrease = currentTier.level > prevLevel,
            timerDurationMs = currentTier.durationMs,
        )
    }

    fun reset() {
        currentTier = ComboTier.NONE
        remainingMs = 0f
    }
}
