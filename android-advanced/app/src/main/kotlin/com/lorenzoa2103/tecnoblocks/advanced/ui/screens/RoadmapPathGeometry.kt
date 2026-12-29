package com.lorenzoa2103.tecnoblocks.advanced.ui.screens

import com.lorenzoa2103.tecnoblocks.advanced.model.CampaignLevels
import kotlin.math.sin

data class RoadmapNodePoint(
    val levelNumber: Int,
    val xFraction: Float, // guaranteed safe margin [0.22..0.78]
    val yDp: Float,       // ascending from bottom (level 1) toward summit (level 18)
)

/**
 * Pure Kotlin winding S-curve geometry for the 18-level illustrated Throne Climb map.
 */
object RoadmapPathGeometry {
    const val TOTAL_MAP_HEIGHT_DP = 2480f
    const val TOP_SUMMIT_SPACE_DP = 260f
    const val BOTTOM_START_PAD_DP = 175f

    fun nodePositions(): List<RoadmapNodePoint> {
        val count = CampaignLevels.TOTAL_LEVELS
        val usableSpan = TOTAL_MAP_HEIGHT_DP - TOP_SUMMIT_SPACE_DP - BOTTOM_START_PAD_DP
        val stepY = usableSpan / (count - 1).coerceAtLeast(1)

        return (1..count).map { lvl ->
            val t = (lvl - 1).toFloat()
            val yDp = (TOTAL_MAP_HEIGHT_DP - BOTTOM_START_PAD_DP) - t * stepY
            // Smooth winding S-curve staying well inside screen horizontal margins
            val xFrac = (0.50f + 0.25f * sin(t * 0.88f + 0.55f)).coerceIn(0.22f, 0.78f)
            RoadmapNodePoint(levelNumber = lvl, xFraction = xFrac, yDp = yDp)
        }
    }
}
