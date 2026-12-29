package com.lorenzoa2103.tecnoblocks.advanced.engine

object TetrominoShape {
    val MATRICES: List<Array<IntArray>> = listOf(
        arrayOf(intArrayOf(0, 0, 0, 0), intArrayOf(1, 1, 1, 1), intArrayOf(0, 0, 0, 0), intArrayOf(0, 0, 0, 0)), // I
        arrayOf(intArrayOf(1, 0, 0), intArrayOf(1, 1, 1), intArrayOf(0, 0, 0)),                               // J
        arrayOf(intArrayOf(0, 0, 1), intArrayOf(1, 1, 1), intArrayOf(0, 0, 0)),                               // L
        arrayOf(intArrayOf(1, 1), intArrayOf(1, 1)),                                                          // O
        arrayOf(intArrayOf(0, 1, 1), intArrayOf(1, 1, 0), intArrayOf(0, 0, 0)),                               // S
        arrayOf(intArrayOf(1, 1, 1), intArrayOf(0, 1, 0), intArrayOf(0, 0, 0)),                               // T
        arrayOf(intArrayOf(1, 1, 0), intArrayOf(0, 1, 1), intArrayOf(0, 0, 0)),                               // Z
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
