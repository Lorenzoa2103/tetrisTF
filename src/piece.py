import random
from src.config import GRID_COLS
from src.shapes import SHAPES


class Piece:
    """Active tetromino plus its board position."""

    def __init__(self, shape_id):
        """Load the selected shape and spawn it at a random valid column."""
        self.shape_id = shape_id
        self.shape = SHAPES[shape_id]
        self.x = random.randint(0, GRID_COLS - len(self.shape[0])) #spawn in between the valid interval for its width
        self.y = 0 

    def move(self, move_x, move_y):
        """Translate the piece by the given delta."""
        self.x += move_x
        self.y += move_y

    def rotate(self):
        """Return (a new matrix:) the shape rotated 90 degrees clockwise. 
        Rows become columns in reverse order"""
        rows = len(self.shape)
        cols = len(self.shape[0])

        return [[self.shape[rows - 1 - i][j] for i in range(rows)] for j in range(cols)]


