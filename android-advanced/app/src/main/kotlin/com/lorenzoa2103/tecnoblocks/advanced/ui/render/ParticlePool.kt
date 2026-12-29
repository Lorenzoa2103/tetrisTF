package com.lorenzoa2103.tecnoblocks.advanced.ui.render

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Zero-allocation fixed-capacity particle pool using primitive arrays
 * (per jetpack-compose-performance) for steam puffs, sparks, lava embers, and clear bursts.
 */
class ParticlePool(private val capacity: Int = 96) {
    companion object {
        const val TYPE_STEAM = 0
        const val TYPE_SPARK = 1
        const val TYPE_EMBER = 2
        const val TYPE_BURST = 3
    }

    private val active = BooleanArray(capacity)
    private val types = IntArray(capacity)
    private val xs = FloatArray(capacity)
    private val ys = FloatArray(capacity)
    private val vxs = FloatArray(capacity)
    private val vys = FloatArray(capacity)
    private val ages = FloatArray(capacity)
    private val maxAges = FloatArray(capacity)
    private val sizes = FloatArray(capacity)
    private val colorArbs = LongArray(capacity)
    private var cursor = 0
    private val rng = Random(42)

    fun spawnSteamPuff(x: Float, y: Float, vx: Float, vy: Float, radius: Float, darkSmoke: Boolean = false) {
        val color = if (darkSmoke) 0xFF3A3538L else 0xFFDDE2E8L
        spawn(TYPE_STEAM, x, y, vx, vy, radius, 650f + rng.nextFloat() * 450f, color)
    }

    fun spawnSparks(x: Float, y: Float, count: Int, colorArgb: Long = 0xFFFFD54FL, speedScale: Float = 1f) {
        repeat(count) {
            val angle = -rng.nextFloat() * 3.14159f
            val speed = (60f + rng.nextFloat() * 140f) * speedScale
            spawn(
                type = TYPE_SPARK,
                x = x,
                y = y,
                vx = cos(angle) * speed,
                vy = sin(angle) * speed - 25f,
                size = 2.5f + rng.nextFloat() * 2.5f,
                lifeMs = 280f + rng.nextFloat() * 280f,
                colorArgb = colorArgb,
            )
        }
    }

    fun spawnLavaEmber(x: Float, y: Float, speedScale: Float = 1f) {
        val col = if (rng.nextBoolean()) 0xFFFFAB40L else 0xFFFF5722L
        spawn(
            type = TYPE_EMBER,
            x = x,
            y = y,
            vx = (rng.nextFloat() - 0.5f) * 32f * speedScale,
            vy = -(38f + rng.nextFloat() * 68f) * speedScale,
            size = 2.2f + rng.nextFloat() * 3.2f,
            lifeMs = 950f + rng.nextFloat() * 900f,
            colorArgb = col,
        )
    }

    fun spawnLineBurst(x: Float, y: Float, width: Float, count: Int, colorArgb: Long) {
        repeat(count) {
            val px = x + rng.nextFloat() * width
            val vx = (rng.nextFloat() - 0.5f) * 200f
            val vy = -(40f + rng.nextFloat() * 160f)
            spawn(
                type = TYPE_BURST,
                x = px,
                y = y,
                vx = vx,
                vy = vy,
                size = 3.5f + rng.nextFloat() * 4f,
                lifeMs = 420f + rng.nextFloat() * 320f,
                colorArgb = colorArgb,
            )
        }
    }

    private fun spawn(type: Int, x: Float, y: Float, vx: Float, vy: Float, size: Float, lifeMs: Float, colorArgb: Long) {
        val idx = cursor
        cursor = (cursor + 1) % capacity
        active[idx] = true
        types[idx] = type
        xs[idx] = x
        ys[idx] = y
        vxs[idx] = vx
        vys[idx] = vy
        ages[idx] = 0f
        maxAges[idx] = lifeMs
        sizes[idx] = size
        colorArbs[idx] = colorArgb
    }

    fun update(dtMs: Float) {
        val dtSec = (dtMs / 1000f).coerceAtMost(0.05f)
        for (i in 0 until capacity) {
            if (!active[i]) continue
            ages[i] += dtMs
            if (ages[i] >= maxAges[i]) {
                active[i] = false
                continue
            }
            xs[i] += vxs[i] * dtSec
            ys[i] += vys[i] * dtSec
            when (types[i]) {
                TYPE_STEAM -> {
                    vxs[i] *= 0.96f
                    vys[i] -= 18f * dtSec
                }
                TYPE_SPARK, TYPE_BURST -> {
                    vys[i] += 360f * dtSec
                }
                TYPE_EMBER -> {
                    vxs[i] += sin(ages[i] * 0.008f + i) * 14f * dtSec
                }
            }
        }
    }

    fun draw(scope: DrawScope, density: Float) {
        for (i in 0 until capacity) {
            if (!active[i]) continue
            val t = (ages[i] / maxAges[i]).coerceIn(0f, 1f)
            val baseColor = Color(colorArbs[i])
            val alpha: Float
            val radius: Float
            when (types[i]) {
                TYPE_STEAM -> {
                    alpha = (1f - t) * 0.42f
                    radius = sizes[i] * (0.8f + t * 1.45f) * density
                }
                TYPE_EMBER -> {
                    alpha = (1f - t) * (0.55f + 0.45f * sin(ages[i] * 0.02f).coerceAtLeast(0f))
                    radius = sizes[i] * (1f - t * 0.45f) * density
                }
                else -> {
                    alpha = (1f - t) * 0.95f
                    radius = sizes[i] * (1f - t * 0.5f) * density
                }
            }
            if (alpha > 0.02f && radius > 0.5f) {
                scope.drawCircle(
                    color = baseColor.copy(alpha = alpha),
                    radius = radius,
                    center = Offset(xs[i], ys[i]),
                )
            }
        }
    }

    fun clear() {
        active.fill(false)
    }
}
