package com.lorenzoa2103.tecnoblocks.advanced.ui.render

import androidx.compose.ui.geometry.CornerRadius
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
        bannerBg = Color(0xFF1F222A), accentBar = Color(0xFFA4002A),
        gridEmpty = Color(0xFF2D313B), gridBorder = Color(0xFF13151A),
        bayBg = Color(0xFF181A20), hazardStripe = Color(0xFFE0A800),
        cardBg = Color(0xFF262A34), cardBorder = Color(0xFF42495C),
    )
    ArenaThemeId.DIGITAL_PRINT_LAB -> ArenaVisualColors(
        bannerBg = Color(0xFF13222C), accentBar = Color(0xFF00E5FF),
        gridEmpty = Color(0xFF1E3240), gridBorder = Color(0xFF0D171F),
        bayBg = Color(0xFF101D26), hazardStripe = Color(0xFF00E5FF),
        cardBg = Color(0xFF192B38), cardBorder = Color(0xFF2D556E),
    )
    ArenaThemeId.AGV_WAREHOUSE -> ArenaVisualColors(
        bannerBg = Color(0xFF10192D), accentBar = Color(0xFF42A5F5),
        gridEmpty = Color(0xFF1C2947), gridBorder = Color(0xFF090F1E),
        bayBg = Color(0xFF0D1529), hazardStripe = Color(0xFF4FC3F7),
        cardBg = Color(0xFF162240), cardBorder = Color(0xFF2F4A80),
    )
    ArenaThemeId.HOLO_CELL -> ArenaVisualColors(
        bannerBg = Color(0xFF1B1925), accentBar = Color(0xFFFFB300),
        gridEmpty = Color(0xFF292638), gridBorder = Color(0xFF110F18),
        bayBg = Color(0xFF15131E), hazardStripe = Color(0xFFFFCA28),
        cardBg = Color(0xFF232030), cardBorder = Color(0xFF66532B),
    )
    ArenaThemeId.BLAST_FURNACE -> ArenaVisualColors(
        bannerBg = Color(0xFF281410), accentBar = Color(0xFFFF6D00),
        gridEmpty = Color(0xFF3A1F1A), gridBorder = Color(0xFF180A08),
        bayBg = Color(0xFF1E0E0B), hazardStripe = Color(0xFFFF9100),
        cardBg = Color(0xFF321A15), cardBorder = Color(0xFF7A3820),
    )
    ArenaThemeId.LAVA_THRONE -> ArenaVisualColors(
        bannerBg = Color(0xFF260D09), accentBar = Color(0xFFFFAB00),
        gridEmpty = Color(0xFF2E1411), gridBorder = Color(0xFF5C1A0B),
        bayBg = Color(0xFF1C0806), hazardStripe = Color(0xFFFF5722),
        cardBg = Color(0xFF2D120E), cardBorder = Color(0xFFA64212),
    )
}

/**
 * Rich multi-layered industrial backdrops with overhead roof trusses, hanging lamp light cones,
 * warehouse pallet racks, holographic radar rings, refractory furnace arches, and
 * animated volcanic lava rivers with floating crust slabs & popping bubbles.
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
    val spanH = (bayTop - bannerBottom).coerceAtLeast(80f)
    when (theme) {
        ArenaThemeId.PALLET_BAY -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF262A34), Color(0xFF1B1E25))))
            // Architectural steel columns + warm factory ceiling lamp cones
            val colStep = (width / 5f).coerceAtLeast(52f)
            var x = colStep * 0.5f
            while (x < width) {
                drawRect(Color(0xFF303542), Offset(x, bannerBottom), Size(5f, spanH))
                drawRect(Color(0xFF191C22), Offset(x + 5f, bannerBottom), Size(2f, spanH))
                x += colStep
            }
            for (lx in floatArrayOf(width * 0.16f, width * 0.84f)) {
                lavaPath.rewind()
                lavaPath.moveTo(lx - 10f, bannerBottom + 4f)
                lavaPath.lineTo(lx + 10f, bannerBottom + 4f)
                lavaPath.lineTo(lx + width * 0.14f, bayTop)
                lavaPath.lineTo(lx - width * 0.14f, bayTop)
                lavaPath.close()
                drawPath(lavaPath, Brush.verticalGradient(listOf(Color(0x28FFE082), Color.Transparent), bannerBottom, bayTop))
            }
        }
        ArenaThemeId.DIGITAL_PRINT_LAB -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF172733), Color(0xFF0E1821))))
            // Telemetry side panels
            val pw = width * 0.11f
            for (px in floatArrayOf(4f, width - pw - 4f)) {
                drawRoundRect(Color(0xFF10202C), Offset(px, bannerBottom + 24f), Size(pw, spanH * 0.62f), CornerRadius(6f))
                for (i in 0..5) {
                    val ly = bannerBottom + 42f + i * (spanH * 0.085f)
                    val pulse = 0.35f + 0.65f * sin(timeMs * 0.004f + i).coerceAtLeast(0f)
                    val led = if (i % 2 == 0) Color(0xFF00E5FF) else Color(0xFF2ED573)
                    drawRect(led.copy(alpha = 0.25f + 0.5f * pulse), Offset(px + 6f, ly), Size(pw - 12f, 4f))
                }
            }
            // Dual sweeping UV scan beams
            val scanY = bannerBottom + ((timeMs * 0.065f) % spanH)
            drawRect(
                brush = Brush.verticalGradient(listOf(Color.Transparent, Color(0x3600E5FF), Color.Transparent), scanY - 28f, scanY + 28f),
                topLeft = Offset(0f, scanY - 28f), size = Size(width, 56f),
            )
        }
        ArenaThemeId.AGV_WAREHOUSE -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF111C35), Color(0xFF091020))))
            val rackW = width * 0.10f
            for (sideX in floatArrayOf(0f, width - rackW)) {
                drawRect(Color(0xFF162444), Offset(sideX, bannerBottom), Size(rackW, spanH))
                // Multi-tier shelving + stacked pallet boxes
                val tiers = 6
                for (t in 0 until tiers) {
                    val ty = bannerBottom + 18f + t * (spanH / tiers)
                    drawRect(Color(0xFF394F7A), Offset(sideX, ty), Size(rackW, 4f))
                    val boxCol = when ((t + sideX.toInt()) % 3) {
                        0 -> Color(0xFF26406B)
                        1 -> Color(0xFF3A4A63)
                        else -> Color(0xFF1E3256)
                    }
                    drawRect(boxCol, Offset(sideX + 4f, ty - 22f), Size((rackW - 8f).coerceAtLeast(6f), 20f))
                    val blink = if (((timeMs / 600f).toInt() + t) % 4 == 0) 0.85f else 0.25f
                    drawCircle(Color(0xFF4FC3F7).copy(alpha = blink), 2.2f, Offset(if (sideX == 0f) rackW - 6f else sideX + 6f, ty - 12f))
                }
            }
        }
        ArenaThemeId.HOLO_CELL -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF211C2D), Color(0xFF13111B))))
            val gridStep = (width / 9f).coerceAtLeast(32f)
            val lineCol = Color(0x28FFB300)
            var y = bannerBottom
            while (y < bayTop) {
                drawLine(lineCol, Offset(0f, y), Offset(width, y), 1f); y += gridStep
            }
            var x = 0f
            while (x < width) {
                drawLine(lineCol, Offset(x, bannerBottom), Offset(x, bayTop), 1f); x += gridStep
            }
            // Rotating holographic radar ring behind grid
            val c = Offset(width * 0.5f, bannerBottom + spanH * 0.45f)
            val r = width * 0.46f
            drawCircle(Color(0x26FFB300), r, c, style = Stroke(2f))
            drawCircle(Color(0x1E00E5FF), r * 0.72f, c, style = Stroke(1.5f))
            val sweepAngle = (timeMs * 0.08f) % 360f
            drawArc(Color(0x38FFB300), sweepAngle, 55f, false, Offset(c.x - r, c.y - r), Size(r * 2f, r * 2f), style = Stroke(3.5f))
        }
        ArenaThemeId.BLAST_FURNACE -> {
            val pulse = 0.84f + 0.16f * sin(timeMs * 0.005f)
            drawRect(Brush.verticalGradient(listOf(Color(0xFF24130F), Color(0xFF3E180F), Color(0xFF6B200B))))
            // Refractory brick arch silhouette + glowing vent slits
            val archW = width * 0.92f
            val archX = (width - archW) / 2f
            drawArc(
                color = Color(0xFF4D2117),
                startAngle = 180f, sweepAngle = 180f, useCenter = false,
                topLeft = Offset(archX, bannerBottom + 8f),
                size = Size(archW, spanH * 0.36f),
                style = Stroke(width = 16f),
            )
            // Side glowing heat grates
            for (gx in floatArrayOf(6f, width - 16f)) {
                for (i in 0..4) {
                    val gy = bannerBottom + spanH * (0.28f + i * 0.14f)
                    drawRoundRect(Color(0xFFFF6D00).copy(alpha = 0.42f * pulse), Offset(gx, gy), Size(10f, 18f), CornerRadius(3f))
                }
            }
            drawRect(
                brush = Brush.verticalGradient(listOf(Color.Transparent, Color(0xFFFF6D00).copy(alpha = 0.30f * pulse)), bayTop - height * 0.32f, bayTop),
                topLeft = Offset(0f, bayTop - height * 0.32f), size = Size(width, height * 0.32f),
            )
        }
        ArenaThemeId.LAVA_THRONE -> {
            val pulse = 0.78f + 0.22f * sin(timeMs * 0.0052f)
            drawRect(Brush.verticalGradient(listOf(Color(0xFF1A0706), Color(0xFF42120A), Color(0xFF8A2206), Color(0xFFD84300))))

            // Molten lava waterfalls down the left & right cavern cliffs
            val fallW = width * 0.055f
            for (fx in floatArrayOf(width * 0.03f, width * 0.915f)) {
                drawRect(
                    Brush.verticalGradient(listOf(Color(0xFFFF6D00).copy(alpha = 0.18f), Color(0xFFFFAB00).copy(alpha = 0.72f * pulse), Color(0xFFFF3D00))),
                    Offset(fx, bannerBottom), Size(fallW, spanH),
                )
            }

            // Animated magma lake waves rising at playfield base
            val waveBase = bayTop - height * 0.115f
            lavaPath.rewind()
            lavaPath.moveTo(0f, height)
            val segments = 18
            for (i in 0..segments) {
                val wx = (width * i) / segments
                val wy = waveBase + sin(timeMs * 0.0038f + i * 0.72f) * 10f + sin(timeMs * 0.0072f - i * 0.45f) * 4.5f
                lavaPath.lineTo(wx, wy)
            }
            lavaPath.lineTo(width, height)
            lavaPath.close()
            drawPath(
                lavaPath,
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFFFD54F).copy(alpha = 0.90f * pulse), Color(0xFFFF5722), Color(0xFF7F0000)),
                    startY = waveBase - 14f, endY = bayTop + 42f,
                ),
            )
            // Floating dark obsidian crust plates bobbing on magma
            for (cIdx in 0..3) {
                val cx = width * (0.14f + cIdx * 0.23f) + sin(timeMs * 0.0012f + cIdx) * 8f
                val cy = waveBase + 10f + sin(timeMs * 0.0038f + cIdx * 1.4f) * 5f
                drawRoundRect(Color(0xFF28120D), Offset(cx - 22f, cy), Size(44f, 9f), CornerRadius(4f))
                drawLine(Color(0xFFFFAB00).copy(alpha = 0.65f * pulse), Offset(cx - 18f, cy + 1f), Offset(cx + 18f, cy + 1f), 1.5f)
            }
            // Popping incandescent lava bubbles
            for (b in 0..2) {
                val phase = ((timeMs * 0.0009f + b * 0.37f) % 1f)
                val bx = width * (0.20f + b * 0.30f)
                val by = waveBase + 4f - phase * 18f
                drawCircle(Color(0xFFFFE57F).copy(alpha = (1f - phase) * 0.75f), 2.5f + phase * 6f, Offset(bx, by), style = Stroke(1.8f))
            }
            drawPath(lavaPath, Color(0xFFFFE57F).copy(alpha = 0.55f * pulse), style = Stroke(2.5f))
        }
    }
}
