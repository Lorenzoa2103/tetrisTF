from math import acos, atan2, cos, hypot, pi, sin
from pathlib import Path
import sys
import os

import pygame

from src.game_state import GameState
from src.grid import EMPTY_BLOCK
from src.config import (
    ALPHA_GAME_OVER_OVERLAY,
    BLOCK_SIZE,
    COLOR_BACKGROUND,
    COLOR_EMPTY_BLOCK,
    COLOR_FONT,
    COLOR_GAME_OVER_OVERLAY,
    COLOR_SIDEBAR_BORDER,
    GRID_COLS,
    GRID_ROWS,
    TOP_PANEL_HEIGHT,
    SHAPE_COLORS,
    SIDEBAR_BORDER,
    SIDEBAR_WIDTH_BLOCKS,
)
from src.shapes import SHAPES

GRID_WIDTH = GRID_COLS * BLOCK_SIZE
GRID_HEIGHT = GRID_ROWS * BLOCK_SIZE
PLAYFIELD_TOP = TOP_PANEL_HEIGHT

SIDEBAR_WIDTH = SIDEBAR_WIDTH_BLOCKS * BLOCK_SIZE
SIDEBAR_CONTENT_X = GRID_WIDTH + SIDEBAR_BORDER + BLOCK_SIZE
SIDEBAR_CONTENT_Y = PLAYFIELD_TOP + BLOCK_SIZE

GAME_WIDTH = GRID_WIDTH + SIDEBAR_BORDER + SIDEBAR_WIDTH
GAME_HEIGHT = PLAYFIELD_TOP + GRID_HEIGHT

if getattr(sys, "frozen", False) and hasattr(sys, "_MEIPASS"):
    # When running as a PyInstaller one-file bundle, resources are extracted
    # to a temporary folder accessible via sys._MEIPASS.
    ASSETS_DIR = Path(sys._MEIPASS) / "assets"
else:
    ASSETS_DIR = Path(__file__).resolve().parents[1] / "assets"

LOGO_PATH = ASSETS_DIR / "tf_logo_1.png"

BANNER_PADDING = BLOCK_SIZE // 2
LOGO_BOX = pygame.Rect(BANNER_PADDING, BANNER_PADDING, GRID_WIDTH - BANNER_PADDING * 2, TOP_PANEL_HEIGHT - BANNER_PADDING * 2)
PREVIEW_BOX = pygame.Rect(
    GRID_WIDTH + SIDEBAR_BORDER + BANNER_PADDING,
    BANNER_PADDING,
    SIDEBAR_WIDTH - BANNER_PADDING * 2,
    TOP_PANEL_HEIGHT - BANNER_PADDING * 2,
)

ARM_BASE_POINT = (GRID_WIDTH * 0.42, TOP_PANEL_HEIGHT * 0.72)
ARM_UPPER_LENGTH = 112
ARM_FORE_LENGTH = 104
ARM_GRIPPER_LENGTH = 14
TEXT_FILL_COLOR = pygame.Color("#FDFDFD")
TEXT_OUTLINE_COLOR = pygame.Color("#A4002A")
GHOST_COLOR = pygame.Color("#FF4D4D")
GHOST_DOT_RADIUS = 1
GHOST_DOT_GAP = 4


class GameView:
    """Pygame rendering layer for the board, piece, and sidebar."""

    def init_display(self):
        """Create the window and font used by the renderer."""
        self.screen = pygame.display.set_mode((GAME_WIDTH, GAME_HEIGHT))
        self.font = pygame.font.SysFont("Monaco", 32, bold=True)
        self.small_font = pygame.font.SysFont("Monaco", 18, bold=True)
        self.logo_surface = self.load_logo_surface()

    def load_logo_surface(self):
        """Load the banner logo PNG, with a text fallback if the asset is absent."""
        tried = []
        # Try the expected asset path first
        tried.append(LOGO_PATH)

        # When frozen, also try a couple common extraction locations
        if getattr(sys, "frozen", False) and hasattr(sys, "_MEIPASS"):
            tried.append(Path(sys._MEIPASS) / "tf_logo_1.png")
            tried.append(Path(sys._MEIPASS) / "assets" / "tf_logo_1.png")

        logo_surface = None
        for p in tried:
            try:
                if p.exists():
                    logo_surface = pygame.image.load(p.as_posix()).convert_alpha()
                    break
            except Exception:
                # try next
                pass

        if logo_surface is not None:
            target_width = LOGO_BOX.width
            target_height = TOP_PANEL_HEIGHT - 10
            return pygame.transform.smoothscale(logo_surface, (target_width, target_height))

        # Fallback: render text logo
        # As a last resort, try loading an embedded base64 logo module if present
        try:
            from src import _logo_b64
            import io

            img_bytes = _logo_b64.get_logo_bytes()
            logo_surface = pygame.image.load(io.BytesIO(img_bytes)).convert_alpha()
            logo_surface = pygame.transform.smoothscale(logo_surface, (LOGO_BOX.width, TOP_PANEL_HEIGHT - 10))
            return logo_surface
        except Exception:
            pass

        logo_surface = pygame.Surface((520, 120), pygame.SRCALPHA)
        font = pygame.font.SysFont("Monaco", 72, bold=True)
        text_surface = font.render("TECNOFERRARI", True, COLOR_FONT)
        logo_surface.blit(text_surface, text_surface.get_rect(center=logo_surface.get_rect().center))
        return logo_surface

    def render_outlined_text(self, text, font, fill_color, outline_color, outline_width=2, outline_gap=1):
        """Render text with a colored outline built from offset blits."""
        text_surface = font.render(text, True, fill_color)
        outline_surface = font.render(text, True, outline_color)

        padding = outline_width + outline_gap
        width = text_surface.get_width() + padding * 2
        height = text_surface.get_height() + padding * 2
        surface = pygame.Surface((width, height), pygame.SRCALPHA)

        for offset_x in range(-outline_width, outline_width + 1):
            for offset_y in range(-outline_width, outline_width + 1):
                if offset_x == 0 and offset_y == 0:
                    continue
                surface.blit(outline_surface, (offset_x + padding, offset_y + padding))

        surface.blit(text_surface, (padding, padding))
        return surface

    def draw_block(self, color, x, y, block_size=BLOCK_SIZE):
        """Draw one grid-aligned block at pixel coordinates x, y."""
        self.screen.fill(color, (x, y, block_size - 1, block_size - 1))

    def draw_shape(self, shape, shape_id, x, y, block_size=BLOCK_SIZE):
        """Draw a shape matrix at the given pixel offset."""
        for i, row in enumerate(shape):
            for j, is_solid in enumerate(row):
                if is_solid:
                    self.draw_block(
                        SHAPE_COLORS[shape_id],
                        x + j * block_size,
                        y + i * block_size,
                        block_size=block_size,
                    )

    def draw_shape_centered(self, shape, shape_id, center_x, center_y, block_size=BLOCK_SIZE):
        """Draw a shape matrix centered on the given point."""
        shape_width = len(shape[0]) * block_size
        shape_height = len(shape) * block_size
        self.draw_shape(
            shape,
            shape_id,
            center_x - shape_width / 2,
            center_y - shape_height / 2,
            block_size=block_size,
        )

    def get_shape_center(self, shape, block_size=BLOCK_SIZE):
        """Return the width and height of a shape rendered at a given block size."""
        return len(shape[0]) * block_size, len(shape) * block_size

    def get_preview_piece_anchor(self, shape):
        """Return the center point used for the next-piece preview in the banner."""
        preview_inner = PREVIEW_BOX.inflate(-BLOCK_SIZE, -BLOCK_SIZE)
        return preview_inner.centerx, preview_inner.centery

    def get_spawn_target_anchor(self, piece):
        """Return the center point where the active piece should appear on the board."""
        return (
            piece.x * BLOCK_SIZE + len(piece.shape[0]) * BLOCK_SIZE / 2,
            PLAYFIELD_TOP + piece.y * BLOCK_SIZE + len(piece.shape) * BLOCK_SIZE / 2,
        )

    def get_animation_point(self, animation):
        """Interpolate the carried piece between the preview slot and spawn position."""
        progress = min(1.0, animation["progress"] / animation["duration"])
        eased = progress * progress * (3 - 2 * progress)

        start_x, start_y = animation["start_point"]
        end_x, end_y = animation["target_point"]
        control_x = (start_x + end_x) / 2
        control_y = TOP_PANEL_HEIGHT * 0.18

        point_x = (
            (1 - eased) * (1 - eased) * start_x
            + 2 * (1 - eased) * eased * control_x
            + eased * eased * end_x
        )
        point_y = (
            (1 - eased) * (1 - eased) * start_y
            + 2 * (1 - eased) * eased * control_y
            + eased * eased * end_y
        )

        return point_x, point_y

    def get_ghost_piece_y(self, state):
        """Return the final landing row for the active piece."""
        ghost_y = state.piece.y

        while state.grid.can_fit_shape(state.piece.shape, state.piece.x, ghost_y + 1):
            ghost_y += 1

        return ghost_y

    def draw_dotted_line(self, start_pos, end_pos, dot_radius=GHOST_DOT_RADIUS, gap_length=GHOST_DOT_GAP):
        """Draw a line segment as separated dots."""
        distance = hypot(end_pos[0] - start_pos[0], end_pos[1] - start_pos[1])
        if distance == 0:
            return

        step = (dot_radius * 2) + gap_length
        dot_count = int(distance // step) + 1

        for index in range(dot_count):
            ratio = (index * step) / distance
            if ratio >= 1.0:
                break

            center_x = start_pos[0] + (end_pos[0] - start_pos[0]) * ratio
            center_y = start_pos[1] + (end_pos[1] - start_pos[1]) * ratio
            pygame.draw.circle(self.screen, GHOST_COLOR, (int(center_x), int(center_y)), dot_radius)

    def draw_ghost_block(self, x, y, block_size=BLOCK_SIZE):
        """Draw a dashed outline for one block of the ghost piece."""
        left = x
        top = y
        right = x + block_size - 1
        bottom = y + block_size - 1

        self.draw_dotted_line((left, top), (right, top))
        self.draw_dotted_line((right, top), (right, bottom))
        self.draw_dotted_line((right, bottom), (left, bottom))
        self.draw_dotted_line((left, bottom), (left, top))

    def draw_ghost_shape(self, shape, x, y, block_size=BLOCK_SIZE):
        """Draw the dashed landing silhouette for the given shape."""
        for i, row in enumerate(shape):
            for j, is_solid in enumerate(row):
                if is_solid:
                    self.draw_ghost_block(
                        x + j * block_size,
                        y + i * block_size,
                        block_size=block_size,
                    )

    def solve_two_joint_arm(self, target_x, target_y):
        """Solve a two-segment arm so the gripper can point at the target."""
        base_x, base_y = ARM_BASE_POINT
        dx = target_x - base_x
        dy = target_y - base_y

        distance = hypot(dx, dy)
        if distance == 0:
            distance = 0.001

        max_reach = ARM_UPPER_LENGTH + ARM_FORE_LENGTH - ARM_GRIPPER_LENGTH
        min_reach = abs(ARM_UPPER_LENGTH - ARM_FORE_LENGTH) + ARM_GRIPPER_LENGTH
        distance = max(min(distance, max_reach), min_reach)

        direction = atan2(dy, dx)

        shoulder_ratio = (ARM_UPPER_LENGTH**2 + distance**2 - ARM_FORE_LENGTH**2) / (2 * ARM_UPPER_LENGTH * distance)
        shoulder_ratio = max(-1.0, min(1.0, shoulder_ratio))
        shoulder_angle = direction - acos(shoulder_ratio)

        elbow_ratio = (ARM_UPPER_LENGTH**2 + ARM_FORE_LENGTH**2 - distance**2) / (2 * ARM_UPPER_LENGTH * ARM_FORE_LENGTH)
        elbow_ratio = max(-1.0, min(1.0, elbow_ratio))
        elbow_angle = pi - acos(elbow_ratio)

        elbow_x = base_x + cos(shoulder_angle) * ARM_UPPER_LENGTH
        elbow_y = base_y + sin(shoulder_angle) * ARM_UPPER_LENGTH

        hand_x = elbow_x + cos(shoulder_angle + elbow_angle) * ARM_FORE_LENGTH
        hand_y = elbow_y + sin(shoulder_angle + elbow_angle) * ARM_FORE_LENGTH

        return (base_x, base_y), (elbow_x, elbow_y), (hand_x, hand_y)

    def draw_robot_arm(self, target_point):
        """Draw the two-joint robot arm in the banner."""
        base_point, elbow_point, hand_point = self.solve_two_joint_arm(*target_point)

        pygame.draw.line(self.screen, pygame.Color("#8E8E8E"), base_point, elbow_point, 12)
        pygame.draw.line(self.screen, pygame.Color("#BEBEBE"), elbow_point, hand_point, 10)

        pygame.draw.circle(self.screen, pygame.Color("#5E5E5E"), (int(base_point[0]), int(base_point[1])), 16)
        pygame.draw.circle(self.screen, pygame.Color("#7D7D7D"), (int(elbow_point[0]), int(elbow_point[1])), 13)
        pygame.draw.circle(self.screen, pygame.Color("#D8D8D8"), (int(hand_point[0]), int(hand_point[1])), 9)

        claw_color = pygame.Color("#ECECEC")
        claw_dx = 12
        claw_dy = 10
        pygame.draw.line(self.screen, claw_color, hand_point, (hand_point[0] + claw_dx, hand_point[1] - claw_dy), 4)
        pygame.draw.line(self.screen, claw_color, hand_point, (hand_point[0] + claw_dx, hand_point[1] + claw_dy), 4)

    def draw_grid(self, grid):
        """Draw all locked cells from the board matrix."""
        for i, row in enumerate(grid.matrix):
            for j, shape_id in enumerate(row):
                color = (
                    COLOR_EMPTY_BLOCK
                    if shape_id == EMPTY_BLOCK
                    else SHAPE_COLORS[shape_id]
                )
                self.draw_block(color, j * BLOCK_SIZE, PLAYFIELD_TOP + i * BLOCK_SIZE)

    def draw_game_over_screen(self):
        """Overlay the playfield with a translucent game-over message."""
        overlay = pygame.Surface((GRID_WIDTH, GRID_HEIGHT))
        overlay.set_alpha(ALPHA_GAME_OVER_OVERLAY)
        overlay.fill(COLOR_GAME_OVER_OVERLAY)
        self.screen.blit(overlay, (0, PLAYFIELD_TOP))

        text_surface = self.font.render("Game over", True, COLOR_FONT)
        text_center = text_surface.get_rect().centerx
        self.screen.blit(
            text_surface,
            (GRID_WIDTH / 2 - text_center, PLAYFIELD_TOP + BLOCK_SIZE * 5),
        )
        
        prompt_surface = self.small_font.render("premi SPAZIO per iniziare", True, COLOR_FONT)
        prompt_rect = prompt_surface.get_rect(midtop=(GRID_WIDTH / 2, PLAYFIELD_TOP + BLOCK_SIZE * 7))
        self.screen.blit(prompt_surface, prompt_rect)

    def draw_banner(self, next_shape_id, spawn_animation):
        """Draw the title banner, preview box, and robot arm transfer."""
        self.screen.fill(pygame.Color("#202020"), (0, 0, GAME_WIDTH, TOP_PANEL_HEIGHT))
        self.screen.fill(COLOR_SIDEBAR_BORDER, (0, TOP_PANEL_HEIGHT - 4, GAME_WIDTH, 4))

        logo_rect = self.logo_surface.get_rect(midleft=(BANNER_PADDING, TOP_PANEL_HEIGHT / 2))
        self.screen.blit(self.logo_surface, logo_rect)

        preview_border = pygame.Rect(PREVIEW_BOX)
        pygame.draw.rect(self.screen, pygame.Color("#454545"), preview_border, border_radius=16)
        pygame.draw.rect(self.screen, pygame.Color("#2A2A2A"), preview_border.inflate(-8, -8), border_radius=14)

        label_surface = self.render_outlined_text(
            "PROSSIMO",
            self.small_font,
            TEXT_FILL_COLOR,
            TEXT_OUTLINE_COLOR,
            outline_width=2,
        )
        label_rect = label_surface.get_rect(midbottom=(preview_border.centerx, preview_border.top - 1))
        self.screen.blit(label_surface, label_rect)

        if spawn_animation is None:
            preview_piece_center = self.get_preview_piece_anchor(SHAPES[next_shape_id])
            self.draw_shape_centered(
                SHAPES[next_shape_id],
                next_shape_id,
                preview_piece_center[0],
                preview_piece_center[1],
                block_size=int(BLOCK_SIZE * 0.72),
            )
        else:
            arm_target = self.get_animation_point(spawn_animation)
            carried_piece = spawn_animation["piece"]
            self.draw_shape_centered(
                carried_piece.shape,
                carried_piece.shape_id,
                arm_target[0],
                arm_target[1],
                block_size=int(BLOCK_SIZE * 0.72),
            )
            self.draw_robot_arm(arm_target)

    def draw_sidebar(self, score):
        """Draw the score panel."""
        self.screen.fill(
            COLOR_SIDEBAR_BORDER, (GRID_WIDTH, 0, SIDEBAR_BORDER, GAME_HEIGHT)
        )

        score_surface = self.render_outlined_text(
            "Punteggio:",
            self.font,
            TEXT_FILL_COLOR,
            TEXT_OUTLINE_COLOR,
            outline_width=2,
        )
        self.screen.blit(score_surface, (SIDEBAR_CONTENT_X, SIDEBAR_CONTENT_Y))

        score_surface = self.render_outlined_text(
            f"{score:06}",
            self.font,
            TEXT_FILL_COLOR,
            TEXT_OUTLINE_COLOR,
            outline_width=2,
        )
        self.screen.blit(score_surface, (SIDEBAR_CONTENT_X, SIDEBAR_CONTENT_Y + BLOCK_SIZE))

    def render(self, state: GameState, spawn_animation=None):
        """Render one complete frame from the current game state."""
        self.screen.fill(COLOR_BACKGROUND)

        self.draw_banner(state.next_shape_id, spawn_animation)
        self.draw_grid(state.grid)
        if spawn_animation is None:
            ghost_y = self.get_ghost_piece_y(state)
            self.draw_ghost_shape(
                state.piece.shape,
                state.piece.x * BLOCK_SIZE,
                PLAYFIELD_TOP + ghost_y * BLOCK_SIZE,
            )
            self.draw_shape(
                state.piece.shape,
                state.piece.shape_id,
                state.piece.x * BLOCK_SIZE,
                PLAYFIELD_TOP + state.piece.y * BLOCK_SIZE,
            )

        self.draw_sidebar(score=state.score)

        if state.is_game_over:
            self.draw_game_over_screen()

        pygame.display.flip()
