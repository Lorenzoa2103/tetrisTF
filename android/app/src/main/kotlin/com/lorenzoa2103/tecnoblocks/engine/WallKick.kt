package com.lorenzoa2103.tecnoblocks.engine

/**
 * Light wall-kick offset table for responsive touch rotation near walls and stacks.
 */
object WallKick {
    data class Offset(val dx: Int, val dy: Int)

    val OFFSETS: List<Offset> = listOf(
        Offset(0, 0),
        Offset(-1, 0),
        Offset(1, 0),
        Offset(-2, 0),
        Offset(2, 0),
        Offset(0, -1),
    )

    /**
     * Attempts to rotate [piece] 90 degrees clockwise on [grid] using [OFFSETS].
     * Returns true if a valid placement was found and applied.
     */
    fun tryRotate(grid: Grid, piece: Piece): Boolean {
        val rotated = piece.rotatedClockwise()
        for (offset in OFFSETS) {
            val candidateX = piece.x + offset.dx
            val candidateY = piece.y + offset.dy
            if (grid.canFitShape(rotated, candidateX, candidateY)) {
                piece.shape = rotated
                piece.x = candidateX
                piece.y = candidateY
                return true
            }
        }
        return false
    }
}
