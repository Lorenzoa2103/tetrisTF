from src.gravity import Gravity
from src.grid import Grid
from src.piece import Piece


class GameState:
    """Mutable model for a single game session. 
    It is a structured state object so the controller and view can share the same game data 
    without passing many separate variables around."""

    def __init__(self, grid: Grid, piece: Piece, gravity: Gravity, next_shape_id: int):
        """Store the board, active piece, gravity controller, and next piece id."""
        self.is_game_over = False
        self.score = 0
        self.lines = 0
        self.level = 1

        self.grid = grid
        self.piece = piece
        self.gravity = gravity
        self.next_shape_id = next_shape_id
