from copy import deepcopy
import random
import pygame

from src.game_state import GameState
from src.game_view import GameView
from src.gravity import Gravity
from src.grid import Grid
from src.piece import Piece
from src.shapes import SHAPES


class Game:
    """Main controller for input handling, simulation, and state updates."""

    def __init__(self):
        """Build the initial game state and renderer."""
        self.state = self.get_initial_state() 
        self.view = GameView()

    def get_random_shape_id(self):
        """Return a random tetromino id."""
        return random.randint(0, len(SHAPES) - 1)

    def get_initial_state(self):
        """Create a fresh board, piece, gravity controller, and preview piece."""
        return GameState(
            grid=Grid(),
            piece=Piece(self.get_random_shape_id()),
            gravity=Gravity(),
            next_shape_id=self.get_random_shape_id(),
        )

    def move_piece(self, move_x, move_y):
        """Try to translate the active piece and apply the move if it fits."""
        piece = self.state.piece

        can_move = self.state.grid.can_fit_shape(
            piece.shape, piece.x + move_x, piece.y + move_y
        )

        if can_move:
            piece.move(move_x, move_y)

        return can_move

    def rotate_piece(self):
        """Try to rotate the active piece in place."""
        piece = self.state.piece

        new_shape = piece.rotate()
        can_rotate = self.state.grid.can_fit_shape(new_shape, piece.x, piece.y)

        if can_rotate:
            piece.shape = new_shape

        return can_rotate

    def handle_piece_landing(self):
        """Lock the current piece, clear lines, and spawn the next piece."""
        state = self.state
        state.grid.lock_piece(state.piece)

        cleared_lines = state.grid.clear_complete_lines()
        state.score += cleared_lines

        new_piece = Piece(state.next_shape_id)

        if state.grid.can_fit_shape(new_piece.shape, new_piece.x, new_piece.y):
            state.piece = new_piece
            state.next_shape_id = self.get_random_shape_id()
        else:
            state.is_game_over = True

    def move_piece_down(self):
        """Advance the active piece by one row or land it if blocked."""
        self.state.gravity.reset_progress()

        did_move = self.move_piece(0, 1)
        if not did_move:
            self.handle_piece_landing()

        return did_move

    def update(self, inputs, dt):
        """Advance one frame using the current input set and elapsed time."""
        if self.state.is_game_over:
            if pygame.K_r in inputs:
                self.state = self.get_initial_state()

            return

        if pygame.K_LEFT in inputs:
            self.move_piece(-1, 0)

        if pygame.K_RIGHT in inputs:
            self.move_piece(1, 0)

        if pygame.K_UP in inputs:
            self.rotate_piece()

        if pygame.K_DOWN in inputs:
            self.move_piece_down()

        if pygame.K_SPACE in inputs:
            while self.move_piece_down():
                pass

        should_drop = self.state.gravity.update_progress(dt)
        if should_drop:
            self.move_piece_down()

    def start(self):
        """Initialize Pygame and run the main event/update/render loop."""
        pygame.init()
        pygame.display.set_caption("Tetris")
        pygame.key.set_repeat(400, 10)
        clock = pygame.time.Clock()

        self.view.init_display()

        inputs = set()

        is_running = True
        while is_running:
            dt = clock.tick(60)

            inputs.clear()
            for event in pygame.event.get():
                if event.type == pygame.QUIT:
                    is_running = False
                elif event.type == pygame.KEYDOWN:
                    inputs.add(event.key)

            self.update(inputs, dt)
            self.view.render(self.state)

        pygame.quit()
