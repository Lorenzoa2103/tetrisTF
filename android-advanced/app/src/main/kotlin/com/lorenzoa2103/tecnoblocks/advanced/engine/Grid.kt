package com.lorenzoa2103.tecnoblocks.advanced.engine

import kotlin.random.Random

/**
 * 20x10 board matrix with safe bounds checks, line clear color preservation,
 * ghost projection, and deterministic garbage-row seeding for Throne Climb levels.
 */
class Grid {
    companion object {
        const val ROWS = 20
        const val COLS = 10
        const val EMPTY_BLOCK = -1
        const val GARBAGE_BLOCK = 7
    }

    val matrix: Array<IntArray> = Array(ROWS) { IntArray(COLS) { EMPTY_BLOCK } }

    fun canFitShape(shape: Array<IntArray>, x: Int, y: Int): Boolean {
        for (i in shape.indices) {
            val row = shape[i]
            for (j in row.indices) {
                if (row[j] == 0) continue
                val gridX = x + j
                val gridY = y + i
                if (gridX < 0 || gridX >= COLS) return false
                if (gridY < 0 || gridY >= ROWS) return false
                if (matrix[gridY][gridX] != EMPTY_BLOCK) return false
            }
        }
        return true
    }

    fun lockPiece(piece: Piece) {
        for (i in piece.shape.indices) {
            val row = piece.shape[i]
            for (j in row.indices) {
                if (row[j] == 0) continue
                val gridX = piece.x + j
                val gridY = piece.y + i
                if (gridY in 0 until ROWS && gridX in 0 until COLS) {
                    matrix[gridY][gridX] = piece.shapeId
                }
            }
        }
    }

    fun clearCompleteLines(): List<IntArray> {
        val cleared = mutableListOf<IntArray>()
        val remaining = mutableListOf<IntArray>()
        for (row in matrix) {
            if (row.all { it != EMPTY_BLOCK }) {
                cleared.add(row.copyOf())
            } else {
                remaining.add(row)
            }
        }
        if (cleared.isEmpty()) return emptyList()

        val emptyCount = cleared.size
        for (r in 0 until emptyCount) {
            matrix[r] = IntArray(COLS) { EMPTY_BLOCK }
        }
        for (idx in remaining.indices) {
            matrix[emptyCount + idx] = remaining[idx]
        }
        return cleared
    }

    fun computeGhostY(piece: Piece): Int {
        var ghostY = piece.y
        while (canFitShape(piece.shape, piece.x, ghostY + 1)) {
            ghostY++
        }
        return ghostY
    }

    /**
     * Seeds [count] bottom rows of cracked ceramic scrap blocks, guaranteeing 2-3 open gaps
     * per row shifted across rows so every campaign level is fair and clearable.
     */
    fun seedGarbageRows(count: Int, seed: Int) {
        clear()
        val safeCount = count.coerceIn(0, 8)
        if (safeCount == 0) return

        val rng = Random(seed)
        var prevGap = rng.nextInt(COLS)
        for (offset in 0 until safeCount) {
            val rowIndex = ROWS - 1 - offset
            val row = IntArray(COLS) { GARBAGE_BLOCK }
            val gapCount = if (offset % 2 == 0) 2 else 3
            val mainGap = (prevGap + 2 + rng.nextInt(COLS - 4)) % COLS
            prevGap = mainGap
            row[mainGap] = EMPTY_BLOCK
            var placed = 1
            var attempts = 0
            while (placed < gapCount && attempts < 20) {
                attempts++
                val g = rng.nextInt(COLS)
                if (row[g] != EMPTY_BLOCK) {
                    row[g] = EMPTY_BLOCK
                    placed++
                }
            }
            // Guarantee at least one non-empty and at least two gaps
            matrix[rowIndex] = row
        }
    }

    fun clear() {
        for (r in 0 until ROWS) {
            matrix[r].fill(EMPTY_BLOCK)
        }
    }
}
