package com.lorenzoa2103.tecnoblocks.advanced.ui.render

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.lorenzoa2103.tecnoblocks.advanced.model.ArenaThemeId
import kotlin.math.sin

data class ArenaVisualColors(
    val bannerBg: Color,
    val accentBar: Color,
    val gridEmpty: Color,
    val gridBorder: Color,
    val bayBg: Color,
    val hazardStripe: Color,
    val cardBg: Color,
    val cardBorder: Color,
)

fun arenaColorsFor(theme: ArenaThemeId): ArenaVisualColors = when (theme) {
    ArenaThemeId.PALLET_BAY -> ArenaVisualColors(
        bannerBg = Color(0xFF1F2024), accentBar = Color(0xFFA4002A),
        gridEmpty = Color(0xFF31333A), gridBorder = Color(0xFF16171B),
        bayBg = Color(0xFF1B1C20), hazardStripe = Color(0xFFE0A800),
        cardBg = Color(0xFF282A31), cardBorder = Color(0xFF424652),
    )
    ArenaThemeId.DIGITAL_PRINT_LAB -> ArenaVisualColors(
        bannerBg = Color(0xFF162028), accentBar = Color(0xFF00B8D4),
        gridEmpty = Color(0xFF23323E), gridBorder = Color(0xFF101920),
        bayBg = Color(0xFF141E26), hazardStripe = Color(0xFF00E5FF),
        cardBg = Color(0xFF1D2A35), cardBorder = Color(0xFF2E495C),
    )
    ArenaThemeId.AGV_WAREHOUSE -> ArenaVisualColors(
        bannerBg = Color(0xFF121828), accentBar = Color(0xFF3D7BFF),
        gridEmpty = Color(0xFF1E2942), gridBorder = Color(0xFF0B101C),
        bayBg = Color(0xFF0F1626), hazardStripe = Color(0xFF4FC3F7),
        cardBg = Color(0xFF182238), cardBorder = Color(0xFF2E416B),
    )
    ArenaThemeId.HOLO_CELL -> ArenaVisualColors(
        bannerBg = Color(0xFF1D1B22), accentBar = Color(0xFFFFB300),
        gridEmpty = Color(0xFF2B2834), gridBorder = Color(0xFF121017),
        bayBg = Color(0xFF17151C), hazardStripe = Color(0xFFFFCA28),
        cardBg = Color(0xFF24212C), cardBorder = Color(0xFF5A4C2C),
    )
    ArenaThemeId.BLAST_FURNACE -> ArenaVisualColors(
        bannerBg = Color(0xFF251513), accentBar = Color(0xFFFF6D00),
        gridEmpty = Color(0xFF36211D), gridBorder = Color(0xFF180C0A),
        bayBg = Color(0xFF1D100E), hazardStripe = Color(0xFFFF9100),
        cardBg = Color(0xFF2E1A16), cardBorder = Color(0xFF663222),
    )
    ArenaThemeId.LAVA_THRONE -> ArenaVisualColors(
        bannerBg = Color(0xFF240E0C), accentBar = Color(0xFFFFAB00),
        gridEmpty = Color(0xFF2C1614), gridBorder = Color(0xFF4D1A0E),
        bayBg = Color(0xFF1C0907), hazardStripe = Color(0xFFFF5722),
        cardBg = Color(0xFF2A1210), cardBorder = Color(0xFF8C3B14),
    )
}

/**
 * Draws the distinct industrial arena backdrop including animated lava rivers on LAVA_THRONE.
 */
fun DrawScope.drawArenaBackdrop(
    theme: ArenaThemeId,
    width: Float,
    height: Float,
    bannerBottom: Float,
    bayTop: Float,
    timeMs: Float,
    lavaPath: Path,
) {
    when (theme) {
        ArenaThemeId.PALLET_BAY -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF26272D), Color(0xFF1D1E23))))
            // Subtle architectural steel wall ribs
            val step = (width / 6f).coerceAtLeast(48f)
            var x = step * 0.5f
            while (x < width) {
                drawRect(Color(0xFF2F313A), Offset(x, bannerBottom), Size(3f, bayTop - bannerBottom))
                x += step
            }
        }
        ArenaThemeId.DIGITAL_PRINT_LAB -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF18252E), Color(0xFF121C24))))
            // Sweeping UV cyan scanner bar
            val scanY = bannerBottom + ((timeMs * 0.06f) % (bayTop - bannerBottom).coerceAtLeast(100f))
            drawRect(
                brush = Brush.verticalGradient(listOf(Color.Transparent, Color(0x2800E5FF), Color.Transparent), scanY - 26f, scanY + 26f),
                topLeft = Offset(0f, scanY - 26f), size = Size(width, 52f),
            )
        }
        ArenaThemeId.AGV_WAREHOUSE -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF121B30), Color(0xFF0B1120))))
            // Vertical high-bay shelving silhouettes
            val rackW = width * 0.09f
            drawRect(Color(0xFF192746), Offset(0f, bannerBottom), Size(rackW, bayTop - bannerBottom))
            drawRect(Color(0xFF192746), Offset(width - rackW, bannerBottom), Size(rackW, bayTop - bannerBottom))
            val lightPulse = 0.25f + 0.20f * sin(timeMs * 0.004f)
            drawRect(Color(0xFF4FC3F7).copy(alpha = lightPulse), Offset(rackW - 2f, bannerBottom), Size(2f, bayTop - bannerBottom))
            drawRect(Color(0xFF4FC3F7).copy(alpha = lightPulse), Offset(width - rackW, bannerBottom), Size(2f, bayTop - bannerBottom))
        }
        ArenaThemeId.HOLO_CELL -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF211E29), Color(0xFF15131B))))
            val gridStep = (width / 10f).coerceAtLeast(32f)
            val lineCol = Color(0x24FFB300)
            var y = bannerBottom
            while (y < bayTop) {
                drawLine(lineCol, Offset(0f, y), Offset(width, y), 1f)
                y += gridStep
            }
            var x = 0f
            while (x < width) {
                drawLine(lineCol, Offset(x, bannerBottom), Offset(x, bayTop), 1f)
                x += gridStep
            }
        }
        ArenaThemeId.BLAST_FURNACE -> {
            val pulse = 0.85f + 0.15f * sin(timeMs * 0.0045f)
            drawRect(Brush.verticalGradient(listOf(Color(0xFF241411), Color(0xFF3A160E), Color(0xFF5A1B0A))))
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color.Transparent, Color(0xFFFF6D00).copy(alpha = 0.24f * pulse)),
                    startY = bayTop - height * 0.30f, endY = bayTop,
                ),
                topLeft = Offset(0f, bayTop - height * 0.30f), size = Size(width, height * 0.30f),
            )
        }
        ArenaThemeId.LAVA_THRONE -> {
            val pulse = 0.78f + 0.22f * sin(timeMs * 0.005f)
            // Deep volcanic cavern + intense magma glow rising from bottom
            drawRect(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A0908), Color(0xFF3B120C), Color(0xFF6F1B07), Color(0xFFC43400)),
                ),
            )
            // Animated molten magma waves behind the playfield base
            val waveBase = bayTop - height * 0.10f
            lavaPath.rewind()
            lavaPath.moveTo(0f, height)
            val segments = 16
            for (i in 0..segments) {
                val wx = (width * i) / segments
                val wy = waveBase + sin(timeMs * 0.0038f + i * 0.75f) * 9f + sin(timeMs * 0.007f - i * 0.4f) * 4f
                lavaPath.lineTo(wx, wy)
            }
            lavaPath.lineTo(width, height)
            lavaPath.close()
            drawPath(
                lavaPath,
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFFFAB00).copy(alpha = 0.85f * pulse), Color(0xFFFF3D00), Color(0xFF8C1400)),
                    startY = waveBase - 12f, endY = bayTop + 40f,
                ),
            )
            // Glowing magma crust edge along sides
            drawRect(
                brush = Brush.horizontalGradient(listOf(Color(0xFFFF6D00).copy(alpha = 0.32f * pulse), Color.Transparent)),
                topLeft = Offset(0f, bannerBottom), size = Size(width * 0.14f, bayTop - bannerBottom),
            )
            drawRect(
                brush = Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFFFF6D00).copy(alpha = 0.32f * pulse))),
                topLeft = Offset(width * 0.86f, bannerBottom), size = Size(width * 0.14f, bayTop - bannerBottom),
            )
            // Faint pulsing lava crest stroke
            drawPath(lavaPath, color = Color(0xFFFFE57F).copy(alpha = 0.45f * pulse), style = Stroke(width = 2.5f))
        }
    }
}
