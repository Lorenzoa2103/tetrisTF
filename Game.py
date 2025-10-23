from copy import deepcopy
import random
import pygame

from GameState import GameState
from GameView import GameView
from Gravity import Gravity
from Grid import Grid
from Piece import Piece
from shapes import SHAPES


class Game:
    def __init__(self):
        self.state = self.get_initial_state()
        self.view = GameView()

    def get_random_shape_id(self):
        return random.randint(0, len(SHAPES) - 1)

    def get_initial_state(self):
        return GameState(
            grid=Grid(),
            piece=Piece(self.get_random_shape_id()),
            gravity=Gravity(),
            next_shape_id=self.get_random_shape_id(),
        )

    def move_piece(self, move_x, move_y):
        piece = self.state.piece

        can_move = self.state.grid.can_fit_shape(
            piece.shape, piece.x + move_x, piece.y + move_y
        )

        if can_move:
            piece.move(move_x, move_y)

        return can_move

    def rotate_piece(self):
        piece = self.state.piece

        new_shape = piece.rotate()
        can_rotate = self.state.grid.can_fit_shape(new_shape, piece.x, piece.y)

        if can_rotate:
            piece.shape = new_shape

        return can_rotate

    def handle_piece_landing(self):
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
        self.state.gravity.reset_progress()

        did_move = self.move_piece(0, 1)
        if not did_move:
            self.handle_piece_landing()

        return did_move

    def update(self, keys, dt):
        if self.state.is_game_over:
            if keys[pygame.K_r]:
                self.state = self.get_initial_state()

            return

        if keys[pygame.K_LEFT]:
            self.move_piece(-1, 0)

        if keys[pygame.K_RIGHT]:
            self.move_piece(1, 0)

        if keys[pygame.K_UP]:
            self.rotate_piece()

        if keys[pygame.K_DOWN]:
            self.move_piece_down()

        if keys[pygame.K_SPACE]:
            while self.move_piece_down():
                pass

        should_drop = self.state.gravity.update_progress(dt)
        if should_drop:
            self.move_piece_down()

    def start(self):
        pygame.init()
        pygame.display.set_caption("Tetris")

        is_running = True
        clock = pygame.time.Clock()

        self.view.init_display()

        while is_running:
            dt = clock.tick(60)

            for event in pygame.event.get():
                if event.type == pygame.QUIT:
                    is_running = False

            keys = pygame.key.get_pressed()

            self.update(keys, dt)
            self.view.render(self.state)

        pygame.quit()
