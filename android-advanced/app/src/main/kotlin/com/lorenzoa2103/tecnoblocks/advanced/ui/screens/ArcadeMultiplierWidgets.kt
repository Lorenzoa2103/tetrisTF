package com.lorenzoa2103.tecnoblocks.advanced.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lorenzoa2103.tecnoblocks.advanced.engine.ComboTier
import com.lorenzoa2103.tecnoblocks.advanced.ui.theme.ArenaPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

fun comboAccentColor(tier: ComboTier): Color = when (tier) {
    ComboTier.NONE -> ArenaPalette.TextMuted
    ComboTier.TIER_1 -> Color(0xFF00E5FF)   // Cyan
    ComboTier.TIER_2 -> Color(0xFF2ED573)   // Neon green
    ComboTier.TIER_3 -> Color(0xFFFFD600)   // Gold
    ComboTier.TIER_4 -> Color(0xFFFF6D00)   // Blazing orange
    ComboTier.TIER_5 -> Color(0xFFD500F9)   // Electric purple
    ComboTier.OVERDRIVE -> Color(0xFFFF4081) // Hot magenta/gold
}

/**
 * Compact radial countdown combo medallion docked cleanly at top-left of the grid frame.
 */
@Composable
fun CompactComboRingBadge(
    tier: ComboTier,
    fraction: Float,
    remainingSeconds: Float,
    timeMs: Float,
    modifier: Modifier = Modifier,
) {
    val ringColor = comboAccentColor(tier)
    val pulse = if (tier.level >= 5) 1f + 0.08f * sin(timeMs * 0.022f) else 1f

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(56.dp)
            .graphicsLayer {
                scaleX = pulse
                scaleY = pulse
            }
            .background(Color(0xE00A1424), CircleShape),
    ) {
        Canvas(modifier = Modifier.size(56.dp)) {
            val pad = 3.5.dp.toPx()
            val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
            // Track circle
            drawArc(
                color = Color(0xFF23344A),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = arcSize,
                style = Stroke(width = 5.dp.toPx()),
            )
            // Glowing progress ring
            drawArc(
                color = ringColor.copy(alpha = 0.35f),
                startAngle = -90f,
                sweepAngle = 360f * fraction.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = arcSize,
                style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round),
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * fraction.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = arcSize,
                style = Stroke(width = 4.8.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            OutlinedArcadeText(
                text = tier.label,
                fontSize = if (tier == ComboTier.TIER_2) 12.sp else 13.sp,
                fillColor = if (tier == ComboTier.OVERDRIVE) ArenaPalette.GoldBright else ringColor,
                strokeWidthPx = 5f,
            )
            Text(
                text = "${remainingSeconds.roundToInt()}s",
                color = Color.White,
                fontSize = 8.sp,
                fontWeight = FontWeight.Black,
            )
        }
    }
}

/**
 * Compact, high-impact arcade multiplier callout inspired by Dice Dreams' "x10 / ULTRA MOVE"
 * (tilted -5°, starburst/lightning backdrop, triple-layer neon glow + thick dark stroke + gradient fill).
 * Sits in the upper playfield band so active falling pieces below remain unobstructed.
 */
@Composable
fun ArcadeMultiplierCallout(
    headline: String,
    subtitle: String,
    isBig: Boolean,
    isOverdrive: Boolean,
    normalizedAge: Float,
    modifier: Modifier = Modifier,
) {
    val t = normalizedAge.coerceIn(0f, 1f)
    val popScale = when {
        t < 0.16f -> 0.45f + (t / 0.16f) * 0.80f
        t < 0.30f -> 1.25f - ((t - 0.16f) / 0.14f) * 0.25f
        else -> 1.0f
    }
    val popAlpha = if (t > 0.68f) (1f - (t - 0.68f) / 0.32f).coerceIn(0f, 1f) else 1f
    val mainGlow = when {
        isOverdrive -> Color(0xFFFFD600)
        isBig -> Color(0xFFD500F9)
        else -> Color(0xFF00E5FF)
    }
    val secondaryGlow = when {
        isOverdrive -> Color(0xFFFF3D00)
        isBig -> Color(0xFFFF4081)
        else -> Color(0xFF2979FF)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.graphicsLayer {
            scaleX = popScale
            scaleY = popScale
            alpha = popAlpha
            rotationZ = if (isBig) -5f else -2f
            translationY = -t * 36f
        },
    ) {
        // Stylized starburst / comic lightning burst behind the text
        if (isBig || isOverdrive) {
            Canvas(modifier = Modifier.size(width = 210.dp, height = 84.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                drawOval(
                    brush = Brush.radialGradient(
                        listOf(mainGlow.copy(alpha = 0.55f), secondaryGlow.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = size.width * 0.52f,
                    ),
                    topLeft = Offset(0f, 0f),
                    size = size,
                )
                val starPath = Path()
                val spikes = 12
                for (i in 0 until spikes * 2) {
                    val a = i * (PI / spikes)
                    val rX = if (i % 2 == 0) size.width * 0.44f else size.width * 0.24f
                    val rY = if (i % 2 == 0) size.height * 0.46f else size.height * 0.24f
                    val px = cx + (cos(a) * rX).toFloat()
                    val py = cy + (sin(a) * rY).toFloat()
                    if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
                }
                starPath.close()
                drawPath(starPath, Color.White.copy(alpha = 0.20f))
                drawPath(starPath, mainGlow.copy(alpha = 0.75f), style = Stroke(width = 2.2f))
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Triple-layer gradient arcade headline
            Box(contentAlignment = Alignment.Center) {
                // Soft outer neon shadow
                Text(
                    text = headline,
                    color = secondaryGlow.copy(alpha = 0.85f),
                    fontSize = if (isOverdrive) 27.sp else if (isBig) 24.sp else 19.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.offset(y = 2.5.dp),
                    style = TextStyle(drawStyle = Stroke(width = 13f, join = StrokeJoin.Round)),
                )
                // Thick crisp dark outline
                Text(
                    text = headline,
                    color = ArenaPalette.OutlineDark,
                    fontSize = if (isOverdrive) 27.sp else if (isBig) 24.sp else 19.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp,
                    textAlign = TextAlign.Center,
                    style = TextStyle(drawStyle = Stroke(width = 11f, join = StrokeJoin.Round)),
                )
                // Vibrant gradient fill
                Text(
                    text = headline,
                    fontSize = if (isOverdrive) 27.sp else if (isBig) 24.sp else 19.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp,
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        brush = Brush.verticalGradient(
                            if (isOverdrive) listOf(Color(0xFFFFFFFF), Color(0xFFFFEA00), Color(0xFFFF6D00))
                            else if (isBig) listOf(Color(0xFFFFFFFF), Color(0xFFF5A9FF), Color(0xFFD500F9))
                            else listOf(Color(0xFFFFFFFF), Color(0xFF84FFFF)),
                        ),
                    ),
                )
            }

            // Subtitle badge pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .background(ArenaPalette.OutlineDark.copy(alpha = 0.85f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 2.dp),
            ) {
                Text(
                    text = subtitle,
                    color = ArenaPalette.GoldBright,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                )
            }
        }
    }
}
