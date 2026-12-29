package com.lorenzoa2103.tecnoblocks.engine

/**
 * Active falling tetromino and its board position.
 */
class Piece(
    val shapeId: Int,
    var shape: Array<IntArray> = TetrominoShape.copyMatrix(shapeId),
    var x: Int = (Grid.COLS - shape[0].size) / 2,
    var y: Int = 0,
) {
    val widthCols: Int get() = shape[0].size
    val heightRows: Int get() = shape.size

    fun move(dx: Int, dy: Int) {
        x += dx
        y += dy
    }

    /**
     * Returns a new matrix rotated 90 degrees clockwise (matching src/piece.py).
     */
    fun rotatedClockwise(): Array<IntArray> {
        val rows = shape.size
        val cols = shape[0].size
        return Array(cols) { j ->
            IntArray(rows) { i ->
                shape[rows - 1 - i][j]
            }
        }
    }

    fun copy(): Piece = Piece(
        shapeId = shapeId,
        shape = shape.map { it.copyOf() }.toTypedArray(),
        x = x,
        y = y,
    )
}
