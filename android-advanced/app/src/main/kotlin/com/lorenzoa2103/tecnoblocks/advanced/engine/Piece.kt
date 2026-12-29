package com.lorenzoa2103.tecnoblocks.advanced.engine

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

    fun rotatedClockwise(): Array<IntArray> {
        val rows = shape.size
        val cols = shape[0].size
        return Array(cols) { j ->
            IntArray(rows) { i ->
                shape[rows - 1 - i][j]
            }
        }
    }
}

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
