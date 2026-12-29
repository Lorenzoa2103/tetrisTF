package com.lorenzoa2103.tecnoblocks.engine

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PieceAndWallKickTest {
    @Test
    fun fourClockwiseRotations_restoreOriginalShapeForAllTetrominoes() {
        for (shapeId in 0 until TetrominoShape.COUNT) {
            val original = TetrominoShape.copyMatrix(shapeId)
            val piece = Piece(shapeId)
            repeat(4) {
                piece.shape = piece.rotatedClockwise()
            }
            assertEquals("Row count mismatch for shape $shapeId", original.size, piece.shape.size)
            for (r in original.indices) {
                assertArrayEquals("Row $r mismatch for shape $shapeId", original[r], piece.shape[r])
            }
        }
    }

    @Test
    fun wallKick_shiftsPieceInwardFromLeftAndRightWalls() {
        val grid = Grid()
        // Vertical I-piece placed tightly against left wall
        val iLeft = Piece(shapeId = 0)
        iLeft.shape = iLeft.rotatedClockwise() // solid cells at col 2 of 4x4
        iLeft.x = -2
        iLeft.y = 5

        assertTrue(WallKick.tryRotate(grid, iLeft))
        assertTrue(iLeft.x >= 0)
        assertTrue(grid.canFitShape(iLeft.shape, iLeft.x, iLeft.y))

        // Vertical I-piece placed tightly against right wall
        val iRight = Piece(shapeId = 0)
        iRight.shape = iRight.rotatedClockwise()
        iRight.x = Grid.COLS - 3
        iRight.y = 5

        assertTrue(WallKick.tryRotate(grid, iRight))
        assertTrue(grid.canFitShape(iRight.shape, iRight.x, iRight.y))
    }

    @Test
    fun wallKick_kicksAwayFromLockedBlock() {
        val grid = Grid()
        val tPiece = Piece(shapeId = 5, x = 4, y = 10)
        // Rotate once to vertical, then block the cell to its right
        assertTrue(WallKick.tryRotate(grid, tPiece))
        grid.matrix[11][6] = 2

        // Rotating back should succeed via offset kick
        assertTrue(WallKick.tryRotate(grid, tPiece))
        assertTrue(grid.canFitShape(tPiece.shape, tPiece.x, tPiece.y))
    }
}
