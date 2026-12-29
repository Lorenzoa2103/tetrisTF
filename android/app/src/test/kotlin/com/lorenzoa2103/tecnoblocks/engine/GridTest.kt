package com.lorenzoa2103.tecnoblocks.engine

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GridTest {
    @Test
    fun canFitShape_respectsBoardBoundsIncludingNegativeY() {
        val grid = Grid()
        val oShape = TetrominoShape.copyMatrix(3)

        assertTrue(grid.canFitShape(oShape, 0, 0))
        assertTrue(grid.canFitShape(oShape, Grid.COLS - 2, Grid.ROWS - 2))
        assertFalse(grid.canFitShape(oShape, -1, 0))
        assertFalse(grid.canFitShape(oShape, Grid.COLS - 1, 0))
        assertFalse(grid.canFitShape(oShape, 0, -1))
        assertFalse(grid.canFitShape(oShape, 0, Grid.ROWS - 1))
    }

    @Test
    fun lockPiece_and_collisionDetection() {
        val grid = Grid()
        val oPiece = Piece(shapeId = 3, x = 4, y = 18)
        grid.lockPiece(oPiece)

        assertEquals(3, grid.matrix[18][4])
        assertEquals(3, grid.matrix[18][5])
        assertEquals(3, grid.matrix[19][4])
        assertEquals(3, grid.matrix[19][5])
        assertFalse(grid.canFitShape(oPiece.shape, 4, 18))
        assertTrue(grid.canFitShape(oPiece.shape, 4, 16))
    }

    @Test
    fun clearCompleteLines_preservesClearedColorsAndCollapsesBoard() {
        val grid = Grid()
        // Fill bottom 2 rows with distinct shapeIds
        for (c in 0 until Grid.COLS) {
            grid.matrix[19][c] = c % TetrominoShape.COUNT
            grid.matrix[18][c] = (c + 2) % TetrominoShape.COUNT
        }
        // Leave row 17 incomplete with a marker block
        grid.matrix[17][3] = 5

        val expectedRow18 = grid.matrix[18].copyOf()
        val expectedRow19 = grid.matrix[19].copyOf()

        val cleared = grid.clearCompleteLines()

        assertEquals(2, cleared.size)
        assertArrayEquals(expectedRow18, cleared[0])
        assertArrayEquals(expectedRow19, cleared[1])
        // Marker block moved down by 2 rows (17 -> 19)
        assertEquals(5, grid.matrix[19][3])
        // Top rows cleared
        assertTrue(grid.matrix[0].all { it == Grid.EMPTY_BLOCK })
        assertTrue(grid.matrix[1].all { it == Grid.EMPTY_BLOCK })
    }

    @Test
    fun computeGhostY_stopsOnFloorOrStack() {
        val grid = Grid()
        val iPiece = Piece(shapeId = 0, x = 3, y = 0)
        // I-piece matrix has solid cells on row index 1 -> lowest y is 18
        assertEquals(18, grid.computeGhostY(iPiece))

        // Place obstacle at row 12 col 5
        grid.matrix[12][5] = 1
        assertEquals(10, grid.computeGhostY(iPiece))
    }
}
