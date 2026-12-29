package com.lorenzoa2103.tecnoblocks.advanced.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ComboMultiplierTrackerTest {
    @Test
    fun timedMultiplierTiers_followExactDurationsAndEscalation() {
        val tracker = ComboMultiplierTracker()
        assertEquals(ComboTier.NONE, tracker.currentTier)

        // First single clear -> Tier 1 (x1.1, 15s)
        val b1 = tracker.onLinesCleared(1, 100, speedLevel = 1)
        assertEquals(ComboTier.TIER_1, b1.comboTier)
        assertEquals(15_000f, tracker.remainingMs, 0.01f)
        assertEquals(110, b1.pointsAwarded)

        // Double clear while active -> jumps +2 tiers -> Tier 3 (x1.5, 10s), lineMultiplier=2
        val b2 = tracker.onLinesCleared(2, 300, speedLevel = 1)
        assertEquals(ComboTier.TIER_3, b2.comboTier)
        assertEquals(2, b2.lineMultiplier)
        assertEquals(10_000f, tracker.remainingMs, 0.01f)
        assertEquals(900, b2.pointsAwarded) // 300 * 1 * 2 * 1.5

        // Triple clear -> caps at Overdrive (x3.0, 4s)
        val b3 = tracker.onLinesCleared(3, 500, speedLevel = 1)
        assertEquals(ComboTier.OVERDRIVE, b3.comboTier)
        assertEquals(4_000f, tracker.remainingMs, 0.01f)
        assertEquals(4500, b3.pointsAwarded) // 500 * 1 * 3 * 3.0
    }

    @Test
    fun timerExpiration_resetsComboBackToIdle() {
        val tracker = ComboMultiplierTracker()
        tracker.onLinesCleared(1, 100, 1)
        tracker.update(14_000f)
        assertEquals(ComboTier.TIER_1, tracker.currentTier)
        assertTrue(tracker.timerFraction > 0f && tracker.timerFraction < 0.1f)

        tracker.update(1_500f)
        assertEquals(ComboTier.NONE, tracker.currentTier)
        assertEquals(0f, tracker.remainingMs, 0.01f)
    }
}
