package com.lorenzoa2103.tecnoblocks.engine

/**
 * Locked 20x10 board matrix plus collision detection, line clearing, and ghost projection.
 */
class Grid {
    companion object {
        const val ROWS = 20
        const val COLS = 10
        const val EMPTY_BLOCK = -1
    }

    val matrix: Array<IntArray> = Array(ROWS) { IntArray(COLS) { EMPTY_BLOCK } }

    /**
     * Returns true if [shape] fits completely within the board and does not overlap locked blocks.
     * Guards against negative Y so upward wall-kicks never cause index errors.
     */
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

    /**
     * Copies the active piece's solid cells into the locked board matrix.
     */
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

    /**
     * Removes filled rows, collapses the board downward, and returns copies of cleared rows
     * preserving their shapeId colors for the forklift bay animation.
     */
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

    /**
     * Computes the lowest valid Y row where [piece] would land if dropped straight down.
     */
    fun computeGhostY(piece: Piece): Int {
        var ghostY = piece.y
        while (canFitShape(piece.shape, piece.x, ghostY + 1)) {
            ghostY++
        }
        return ghostY
    }

    fun clear() {
        for (r in 0 until ROWS) {
            matrix[r].fill(EMPTY_BLOCK)
        }
    }
}
