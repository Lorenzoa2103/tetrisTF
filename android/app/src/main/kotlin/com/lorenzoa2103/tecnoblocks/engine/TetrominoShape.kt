package com.lorenzoa2103.tecnoblocks.engine

/**
 * The seven classic tetromino definitions matching src/shapes.py and src/config.py.
 */
object TetrominoShape {
    val MATRICES: List<Array<IntArray>> = listOf(
        // 0: I
        arrayOf(
            intArrayOf(0, 0, 0, 0),
            intArrayOf(1, 1, 1, 1),
            intArrayOf(0, 0, 0, 0),
            intArrayOf(0, 0, 0, 0),
        ),
        // 1: J
        arrayOf(
            intArrayOf(1, 0, 0),
            intArrayOf(1, 1, 1),
            intArrayOf(0, 0, 0),
        ),
        // 2: L
        arrayOf(
            intArrayOf(0, 0, 1),
            intArrayOf(1, 1, 1),
            intArrayOf(0, 0, 0),
        ),
        // 3: O
        arrayOf(
            intArrayOf(1, 1),
            intArrayOf(1, 1),
        ),
        // 4: S
        arrayOf(
            intArrayOf(0, 1, 1),
            intArrayOf(1, 1, 0),
            intArrayOf(0, 0, 0),
        ),
        // 5: T
        arrayOf(
            intArrayOf(1, 1, 1),
            intArrayOf(0, 1, 0),
            intArrayOf(0, 0, 0),
        ),
        // 6: Z
        arrayOf(
            intArrayOf(1, 1, 0),
            intArrayOf(0, 1, 1),
            intArrayOf(0, 0, 0),
        ),
    )

    val COLORS_ARGB: LongArray = longArrayOf(
        0xFF00BCD4L, // I
        0xFF485FE5L, // J
        0xFFFF9800L, // L
        0xFFFFEB3BL, // O
        0xFF4CAF50L, // S
        0xFFA629BCL, // T
        0xFFF44336L, // Z
    )

    val COUNT: Int get() = MATRICES.size

    fun copyMatrix(shapeId: Int): Array<IntArray> =
        MATRICES[shapeId].map { it.copyOf() }.toTypedArray()
}
