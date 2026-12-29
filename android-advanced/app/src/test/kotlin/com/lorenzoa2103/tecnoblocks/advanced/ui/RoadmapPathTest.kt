package com.lorenzoa2103.tecnoblocks.advanced.ui

import com.lorenzoa2103.tecnoblocks.advanced.ui.screens.RoadmapPathGeometry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoadmapPathTest {
    @Test
    fun nodePositions_areEighteenAscendingWithinSafeBounds() {
        val nodes = RoadmapPathGeometry.nodePositions()
        assertEquals(18, nodes.size)
        assertEquals((1..18).toList(), nodes.map { it.levelNumber })

        val minY = RoadmapPathGeometry.TOP_SUMMIT_SPACE_DP - 1f
        val maxY = RoadmapPathGeometry.TOTAL_MAP_HEIGHT_DP - RoadmapPathGeometry.BOTTOM_START_PAD_DP + 1f

        for (i in nodes.indices) {
            val node = nodes[i]
            assertTrue(
                "Level ${node.levelNumber} xFraction (${node.xFraction}) out of safe margin [0.18, 0.82]",
                node.xFraction in 0.18f..0.82f,
            )
            assertTrue(
                "Level ${node.levelNumber} yDp (${node.yDp}) out of vertical bounds ($minY..$maxY)",
                node.yDp in minY..maxY,
            )
            if (i > 0) {
                assertTrue(
                    "Level ${node.levelNumber} yDp (${node.yDp}) should be strictly above previous (${nodes[i - 1].yDp})",
                    node.yDp < nodes[i - 1].yDp,
                )
            }
        }
    }
}
