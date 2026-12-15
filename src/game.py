import os
import random
import pygame

from src.config import LINE_SCORES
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
        self.spawn_animation = None
        self.arm_return_animation = None
        self.forklift_queue = []
        self.forklift_animation = None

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

    def start_spawn_animation(self, piece):
        """Begin the transfer animation for the next active piece."""
        self.arm_return_animation = None
        preview_point = self.view.get_preview_piece_anchor(piece.shape)
        target_point = self.view.get_spawn_target_anchor(piece)

        self.spawn_animation = {
            "piece": piece,
            "shape_id": piece.shape_id,
            "progress": 0.0,
            "duration": 520.0,
            "start_point": preview_point,
            "target_point": target_point,
        }

    def complete_spawn_animation(self):
        """Promote the animated preview piece and return the arm to rest."""
        animation = self.spawn_animation
        if animation is None:
            return

        state = self.state
        state.piece = animation["piece"]
        state.next_shape_id = self.get_random_shape_id()
        self.spawn_animation = None
        self.arm_return_animation = {
            "progress": 0.0,
            "duration": 380.0,
            "start_point": animation["target_point"],
            "target_point": self.view.get_preview_piece_anchor(SHAPES[state.next_shape_id]),
        }

    def update_spawn_animation(self, dt):
        """Advance the current piece-transfer animation."""
        animation = self.spawn_animation
        if animation is None:
            return

        animation["progress"] += dt
        if animation["progress"] >= animation["duration"]:
            self.complete_spawn_animation()

    def update_arm_return_animation(self, dt):
        """Advance the non-blocking arm return animation."""
        if self.arm_return_animation is None:
            return

        self.arm_return_animation["progress"] += dt
        if self.arm_return_animation["progress"] >= self.arm_return_animation["duration"]:
            self.arm_return_animation = None

    def start_next_forklift(self):
        """Start the next queued forklift bay animation if idle."""
        if self.forklift_animation is None and self.forklift_queue:
            self.forklift_animation = {
                "rows": self.forklift_queue.pop(0),
                "progress": 0.0,
                "duration": 2400.0,
            }

    def update_forklift_animation(self, dt):
        """Advance the active forklift bay animation."""
        if self.forklift_animation is None:
            return

        self.forklift_animation["progress"] += dt
        if self.forklift_animation["progress"] >= self.forklift_animation["duration"]:
            self.forklift_animation = None
            self.start_next_forklift()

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

        cleared_rows = state.grid.clear_complete_lines()
        if cleared_rows:
            count = len(cleared_rows)
            state.lines += count
            state.level = 1 + state.lines // 10
            state.score += LINE_SCORES[min(count, 4)]
            self.forklift_queue.append(cleared_rows)
            self.start_next_forklift()

        new_piece = Piece(state.next_shape_id)

        if state.grid.can_fit_shape(new_piece.shape, new_piece.x, new_piece.y):
            self.start_spawn_animation(new_piece)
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
        self.update_forklift_animation(dt)
        self.update_arm_return_animation(dt)

        if self.spawn_animation is not None:
            self.update_spawn_animation(dt)
            return

        if self.state.is_game_over:
            if pygame.K_r in inputs or pygame.K_SPACE in inputs:
                self.spawn_animation = None
                self.arm_return_animation = None
                self.forklift_animation = None
                self.forklift_queue.clear()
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
        os.environ.setdefault("SDL_VIDEO_CENTERED", "1")
        pygame.init()
        pygame.display.set_caption("tetris tecnoFerrari")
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
            self.view.render(
                self.state,
                self.spawn_animation,
                self.arm_return_animation,
                self.forklift_animation,
            )

        pygame.quit()
