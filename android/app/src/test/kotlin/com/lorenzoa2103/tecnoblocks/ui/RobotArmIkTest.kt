package com.lorenzoa2103.tecnoblocks.ui

import kotlin.math.hypot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RobotArmIkTest {
    @Test
    fun solveTwoJointArm_neverProducesNaNAndPreservesLinkLengths() {
        val base = Point2D(250f, 120f)
        val upper = 92f
        val fore = 88f
        val gripper = 12f

        val targets = listOf(
            base, // zero distance
            Point2D(base.x + 1f, base.y + 1f), // ultra-close inside min reach
            Point2D(base.x + 80f, base.y - 40f), // comfortable preview target
            Point2D(base.x - 100f, base.y + 30f), // spawn target
            Point2D(base.x + 1000f, base.y - 1000f), // far out of reach
        )

        for (target in targets) {
            val joints = solveTwoJointArm(base, target, upper, fore, gripper)
            assertTrue(joints.elbow.x.isFinite() && joints.elbow.y.isFinite())
            assertTrue(joints.hand.x.isFinite() && joints.hand.y.isFinite())

            val actualUpper = hypot(joints.elbow.x - joints.base.x, joints.elbow.y - joints.base.y)
            val actualFore = hypot(joints.hand.x - joints.elbow.x, joints.hand.y - joints.elbow.y)
            assertEquals("Upper link length drifted for target $target", upper, actualUpper, 0.1f)
            assertEquals("Fore link length drifted for target $target", fore, actualFore, 0.1f)
        }
    }

    @Test
    fun layoutMetrics_guaranteeArmReachesBothPreviewAndSpawn() {
        val phones = listOf(
            Triple(360f, 640f, 2f),
            Triple(393f, 852f, 3f),
            Triple(412f, 915f, 2.75f),
        )
        for ((wDp, hDp, d) in phones) {
            val layout = GameLayoutMetrics.calculate(
                width = wDp * d,
                height = hDp * d,
                density = d,
                topInsetPx = 28f * d,
                bottomInsetPx = 16f * d,
            )
            val maxReach = layout.armUpperLength + layout.armForeLength - layout.armGripperLength
            val distPreview = hypot(
                layout.previewAnchor.x - layout.armBasePoint.x,
                layout.previewAnchor.y - layout.armBasePoint.y,
            )
            val spawnCenter = layout.spawnTargetAnchor(3, 0, 4, 4)
            val distSpawn = hypot(
                spawnCenter.x - layout.armBasePoint.x,
                spawnCenter.y - layout.armBasePoint.y,
            )

            assertTrue("Arm cannot reach preview on ${wDp}x${hDp}", maxReach >= distPreview)
            assertTrue("Arm cannot reach spawn on ${wDp}x${hDp}", maxReach >= distSpawn)
            assertTrue("Grid overflows width on ${wDp}x${hDp}", layout.gridLeft >= 0f && layout.gridLeft + layout.gridWidth <= layout.width)
            assertTrue("Grid overlaps bay on ${wDp}x${hDp}", layout.gridTop + layout.gridHeight <= layout.bayTop + 0.5f)
        }
    }
}
