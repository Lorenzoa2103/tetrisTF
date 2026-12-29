package com.lorenzoa2103.tecnoblocks.advanced.engine

import com.lorenzoa2103.tecnoblocks.advanced.model.CampaignLevels
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.ArenaLayoutMetrics
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.Point2D
import com.lorenzoa2103.tecnoblocks.advanced.ui.render.solveTwoJointArm
import kotlin.math.hypot
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArenaEngineAndIkTest {
    @Test
    fun bagRandomizer_yieldsAllSevenUniquePerCycle() {
        val bag = BagRandomizer(Random(42))
        val expected = (0 until TetrominoShape.COUNT).toSet()
        repeat(10) {
            assertEquals(expected, List(7) { bag.nextShapeId() }.toSet())
        }
    }

    @Test
    fun campaignLevel_triggersVictoryWhenObjectivesAreMet() {
        val events = mutableListOf<ArenaGameEvent>()
        val lvl = CampaignLevels.byNumber(1).copy(targetLines = 1, targetScore = 50, minMultiLineClears = 0)
        val engine = ArenaGameEngine(
            mode = GameMode.Campaign(lvl),
            randomizer = BagRandomizer(Random(123)),
            onEvent = { events.add(it) },
        )

        // Prepare bottom row so hardDrop completes it immediately
        val p = engine.piece
        val gy = engine.ghostY()
        val solidOffsets = mutableListOf<Pair<Int, Int>>()
        for (i in p.shape.indices) for (j in p.shape[i].indices) if (p.shape[i][j] != 0) solidOffsets.add(i to j)
        val targetRow = gy + solidOffsets.maxOf { it.first }
        for (c in 0 until Grid.COLS) engine.grid.matrix[targetRow][c] = 1
        for ((i, j) in solidOffsets) if (gy + i == targetRow) engine.grid.matrix[targetRow][p.x + j] = Grid.EMPTY_BLOCK

        engine.hardDrop()

        assertTrue(engine.isVictory)
        assertTrue(engine.earnedStars in 1..3)
        assertTrue(events.any { it is ArenaGameEvent.LevelVictory })
    }

    @Test
    fun armIk_isFiniteAndReachesAcrossCommonPhoneRatios() {
        val phones = listOf(Triple(360f, 640f, 2f), Triple(393f, 852f, 3f), Triple(412f, 915f, 2.75f))
        for ((wDp, hDp, d) in phones) {
            val layout = ArenaLayoutMetrics.calculate(wDp * d, hDp * d, d, 28f * d, 16f * d)
            val joints = solveTwoJointArm(layout.armBasePoint, layout.previewAnchor, layout.armUpperLength, layout.armForeLength, layout.armGripperLength)
            assertTrue(joints.elbow.x.isFinite() && joints.elbow.y.isFinite())
            assertTrue(joints.hand.x.isFinite() && joints.hand.y.isFinite())
            val maxReach = layout.armUpperLength + layout.armForeLength - layout.armGripperLength
            val dist = hypot(layout.previewAnchor.x - layout.armBasePoint.x, layout.previewAnchor.y - layout.armBasePoint.y)
            assertTrue("Arm reach too short on ${wDp}x${hDp}", maxReach >= dist)
        }
        // Extreme zero-distance edge case
        val degenerate = solveTwoJointArm(Point2D(100f, 100f), Point2D(100f, 100f), 90f, 85f, 10f)
        assertTrue(degenerate.elbow.x.isFinite() && degenerate.hand.y.isFinite())
    }
}
