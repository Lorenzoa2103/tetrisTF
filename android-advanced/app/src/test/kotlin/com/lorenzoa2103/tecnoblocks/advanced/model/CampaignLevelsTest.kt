package com.lorenzoa2103.tecnoblocks.advanced.model

import com.lorenzoa2103.tecnoblocks.advanced.engine.Grid
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CampaignLevelsTest {
    @Test
    fun all18LevelsCover6ArenasWithIncreasingProgressionAndValidStars() {
        assertEquals(18, CampaignLevels.ALL.size)
        for (arena in 1..6) {
            assertEquals("Arena $arena must have 3 levels", 3, CampaignLevels.levelsForArena(arena).size)
        }
        CampaignLevels.ALL.forEachIndexed { idx, lvl ->
            assertEquals(idx + 1, lvl.number)
            assertTrue(lvl.star2Score >= lvl.targetScore)
            assertTrue(lvl.star3Score > lvl.star2Score)
            assertTrue(lvl.firstClearBonusTiles > 0)
        }
    }

    @Test
    fun garbageRows_alwaysHaveOpenGapsAndNeverFillCompleteLines() {
        val grid = Grid()
        for (lvl in CampaignLevels.ALL) {
            if (lvl.garbageRows == 0) continue
            grid.seedGarbageRows(lvl.garbageRows, lvl.garbageSeed)
            for (offset in 0 until lvl.garbageRows) {
                val row = grid.matrix[Grid.ROWS - 1 - offset]
                val emptyCount = row.count { it == Grid.EMPTY_BLOCK }
                assertTrue("Level ${lvl.number} row $offset must leave at least 2 gaps", emptyCount >= 2)
                assertTrue("Level ${lvl.number} row $offset must contain garbage blocks", emptyCount < Grid.COLS)
            }
        }
    }

    @Test
    fun levelUnlocking_isSequential() {
        val start = PlayerProgressState()
        assertTrue(start.isLevelUnlocked(1))
        assertFalse(start.isLevelUnlocked(2))
        assertEquals(1, start.highestUnlockedLevel())

        val cleared1 = start.copy(levelStars = mapOf(1 to 2))
        assertTrue(cleared1.isLevelUnlocked(2))
        assertFalse(cleared1.isLevelUnlocked(3))
        assertEquals(2, cleared1.highestUnlockedLevel())
    }
}
