from src.piece import Piece
from src.config import GRID_COLS, GRID_ROWS

EMPTY_BLOCK = -1    #an empty block is represented by -1


class Grid:
    """Locked board state plus collision and line-clear logic."""

    def __init__(self):
        """Create an empty board matrix."""
        self.matrix = [[EMPTY_BLOCK] * GRID_COLS for _ in range(GRID_ROWS)]

    def can_fit_shape(self, shape, x, y):
        """Return True if the shape can occupy the board at coordinates (x, y)."""
        for i, row in enumerate(shape):
            for j, is_solid in enumerate(row):  #iterates through every solid cell in the shape
                if not is_solid: #if the cell of the matrix is 0, that is not a solid cell, go to next one
                    continue

                grid_x, grid_y = x + j, y + i

                if grid_x < 0 or grid_x >= GRID_COLS:
                    return False
                if grid_y >= GRID_ROWS:
                    return False

                if self.matrix[grid_y][grid_x] != EMPTY_BLOCK:
                    return False

        return True

    def lock_piece(self, piece: Piece):
        """Copy the active piece into the locked board matrix, given its current coordinates"""
        for i, row in enumerate(piece.shape):
            for j, is_solid in enumerate(row):
                if is_solid:
                    self.matrix[i + piece.y][j + piece.x] = piece.shape_id

    def clear_complete_lines(self):
        """Remove filled rows, collapse the board, and return the line count."""
        cleared_lines = 0 

        #scan the board looking for completely filled lines, meaning every cell is not EMPTY_BLOCK
        for i in reversed(range(len(self.matrix))):
            if all(block != EMPTY_BLOCK for block in self.matrix[i]):
                cleared_lines += 1
            elif cleared_lines > 0:     #now shifts that row downward by the number of cleared lines below it
                self.matrix[i + cleared_lines] = self.matrix[i][:]

        #fills the top cleared_lines rows with empty blocks
        for i in range(cleared_lines):
            self.matrix[i] = [EMPTY_BLOCK] * GRID_COLS

        return cleared_lines
