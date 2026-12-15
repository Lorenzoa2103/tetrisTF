from math import acos, atan2, cos, hypot, pi, sin
from pathlib import Path
import sys

import pygame

from src.game_state import GameState
from src.grid import EMPTY_BLOCK
from src.config import (
    ALPHA_GAME_OVER_OVERLAY,
    BLOCK_SIZE,
    BOTTOM_BAY_HEIGHT,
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
    px,
)
from src.shapes import SHAPES

GRID_WIDTH = GRID_COLS * BLOCK_SIZE
GRID_HEIGHT = GRID_ROWS * BLOCK_SIZE
PLAYFIELD_TOP = TOP_PANEL_HEIGHT

SIDEBAR_WIDTH = SIDEBAR_WIDTH_BLOCKS * BLOCK_SIZE

GAME_WIDTH = GRID_WIDTH + SIDEBAR_BORDER + SIDEBAR_WIDTH
GAME_HEIGHT = PLAYFIELD_TOP + GRID_HEIGHT + BOTTOM_BAY_HEIGHT

if getattr(sys, "frozen", False) and hasattr(sys, "_MEIPASS"):
    # When running as a PyInstaller one-file bundle, resources are extracted
    # to a temporary folder accessible via sys._MEIPASS.
    ASSETS_DIR = Path(sys._MEIPASS) / "assets"
else:
    ASSETS_DIR = Path(__file__).resolve().parents[1] / "assets"

LOGO_PATH = ASSETS_DIR / "tf_logo_1.png"

BANNER_PADDING = BLOCK_SIZE // 2
LOGO_WIDTH = px(175)
PREVIEW_BOX = pygame.Rect(
    GRID_WIDTH + SIDEBAR_BORDER + BANNER_PADDING,
    BANNER_PADDING,
    SIDEBAR_WIDTH - BANNER_PADDING * 2,
    TOP_PANEL_HEIGHT - BANNER_PADDING * 2,
)

ARM_BASE_POINT = (GRID_WIDTH - px(28), TOP_PANEL_HEIGHT - px(8))
ARM_UPPER_LENGTH = px(92)
ARM_FORE_LENGTH = px(88)
ARM_GRIPPER_LENGTH = px(12)
ACCENT_COLOR = pygame.Color("#A4002A")

CONTROLS = [("left", "Sinistra"), ("right", "Destra"), ("up", "Ruota"), ("down", "Giù"), ("SPAZIO", "Caduta")]
ARROW_POINTS = {
    "up": ((0, -1), (-1, 1), (1, 1)),
    "down": ((0, 1), (-1, -1), (1, -1)),
    "left": ((-1, 0), (1, -1), (1, 1)),
    "right": ((1, 0), (-1, -1), (-1, 1)),
}


class GameView:
    """Pygame rendering layer for the board, piece, and sidebar."""

    def init_display(self):
        """Create the window and font used by the renderer."""
        self.screen = pygame.display.set_mode((GAME_WIDTH, GAME_HEIGHT))
        self.font = pygame.font.SysFont("bahnschrift,segoeui,arial", px(34), bold=True)
        self.small_font = pygame.font.SysFont("bahnschrift,segoeui,arial", px(15), bold=True)
        self.tiny_font = pygame.font.SysFont("bahnschrift,segoeui,arial", px(12), bold=True)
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

        def fit_logo(surface):
            cropped = surface.subsurface(surface.get_bounding_rect()).copy()
            return pygame.transform.smoothscale_by(cropped, LOGO_WIDTH / cropped.get_width())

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
            return fit_logo(logo_surface)

        # Fallback: render text logo
        # As a last resort, try loading an embedded base64 logo module if present
        try:
            from src import _logo_b64
            import io

            img_bytes = _logo_b64.get_logo_bytes()
            logo_surface = pygame.image.load(io.BytesIO(img_bytes)).convert_alpha()
            return fit_logo(logo_surface)
        except Exception:
            pass

        return self.font.render("TECNOFERRARI", True, COLOR_FONT)

    def draw_block(self, color, x, y, block_size=BLOCK_SIZE, surface=None):
        """Draw one grid-aligned block at pixel coordinates x, y."""
        target = self.screen if surface is None else surface
        w = h = block_size - 1
        if color == COLOR_EMPTY_BLOCK:
            target.fill(color, (x, y, w, h))
            return

        c = pygame.Color(color)
        b = max(2, block_size // 10)
        target.fill(c.lerp((0, 0, 0), 0.3), (x, y, w, h))
        target.fill(c.lerp((255, 255, 255), 0.35), (x, y, w - b, h - b))
        target.fill(c, (x + b, y + b, w - 2 * b, h - 2 * b))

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
        return preview_inner.centerx, preview_inner.centery + px(8)

    def get_spawn_target_anchor(self, piece):
        """Return the center point where the active piece should appear on the board."""
        return (
            piece.x * BLOCK_SIZE + len(piece.shape[0]) * BLOCK_SIZE / 2,
            PLAYFIELD_TOP + piece.y * BLOCK_SIZE + len(piece.shape) * BLOCK_SIZE / 2,
        )

    def _bezier_arc(self, start, end, eased, control_y_ratio):
        """Interpolate along a quadratic Bezier arc in the banner."""
        sx, sy = start
        ex, ey = end
        cx, cy = (sx + ex) / 2, TOP_PANEL_HEIGHT * control_y_ratio
        inv = 1.0 - eased
        return (
            inv * inv * sx + 2 * inv * eased * cx + eased * eased * ex,
            inv * inv * sy + 2 * inv * eased * cy + eased * eased * ey,
        )

    def get_spawn_arm_state(self, animation):
        """Return (point, grip_open) for the grab-carry-release spawn cycle."""
        t = min(1.0, animation["progress"] / animation["duration"])
        start, target = animation["start_point"], animation["target_point"]
        if t < 0.18:
            return start, 1.0 - 0.85 * (t / 0.18)
        if t < 0.86:
            u = (t - 0.18) / 0.68
            eased = u * u * (3 - 2 * u)
            return self._bezier_arc(start, target, eased, 0.15), 0.15
        u = (t - 0.86) / 0.14
        return target, 0.15 + 0.85 * u

    def get_return_arm_point(self, animation):
        """Return the arm wrist target while returning to the rest pose."""
        t = min(1.0, animation["progress"] / animation["duration"])
        eased = t * t * (3 - 2 * t)
        return self._bezier_arc(animation["start_point"], animation["target_point"], eased, 0.28)

    def get_ghost_piece_y(self, state):
        """Return the final landing row for the active piece."""
        ghost_y = state.piece.y

        while state.grid.can_fit_shape(state.piece.shape, state.piece.x, ghost_y + 1):
            ghost_y += 1

        return ghost_y

    def draw_ghost_block(self, color, x, y, block_size=BLOCK_SIZE):
        """Draw a translucent silhouette for one block of the ghost piece."""
        size = block_size - 1
        c = pygame.Color(color)
        surf = pygame.Surface((size, size), pygame.SRCALPHA)
        surf.fill((c.r, c.g, c.b, 45))
        pygame.draw.rect(surf, (c.r, c.g, c.b, 170), surf.get_rect(), width=max(1, px(2)))
        self.screen.blit(surf, (x, y))

    def draw_ghost_shape(self, shape, shape_id, x, y, block_size=BLOCK_SIZE):
        """Draw the translucent landing silhouette for the given shape."""
        color = SHAPE_COLORS[shape_id]
        for i, row in enumerate(shape):
            for j, is_solid in enumerate(row):
                if is_solid:
                    self.draw_ghost_block(
                        color,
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

    def _draw_tapered_link(self, p1, p2, w1, w2):
        """Draw a tapered red Tecnoferrari arm link with highlight and outline."""
        dx, dy = p2[0] - p1[0], p2[1] - p1[1]
        length = hypot(dx, dy) or 1.0
        nx, ny = -dy / length, dx / length
        pts = [
            (p1[0] + nx * w1 / 2, p1[1] + ny * w1 / 2),
            (p2[0] + nx * w2 / 2, p2[1] + ny * w2 / 2),
            (p2[0] - nx * w2 / 2, p2[1] - ny * w2 / 2),
            (p1[0] - nx * w1 / 2, p1[1] - ny * w1 / 2),
        ]
        pygame.draw.polygon(self.screen, ACCENT_COLOR, pts)
        hi_pts = [
            (p1[0] + nx * w1 * 0.28, p1[1] + ny * w1 * 0.28),
            (p2[0] + nx * w2 * 0.28, p2[1] + ny * w2 * 0.28),
            (p2[0] + nx * w2 * 0.04, p2[1] + ny * w2 * 0.04),
            (p1[0] + nx * w1 * 0.04, p1[1] + ny * w1 * 0.04),
        ]
        pygame.draw.polygon(self.screen, pygame.Color("#C91843"), hi_pts)
        pygame.draw.polygon(self.screen, pygame.Color("#4A0013"), pts, max(1, px(2)))

    def _draw_joint(self, point, radius):
        """Draw a 3-ring industrial mechanical joint."""
        pos = (int(point[0]), int(point[1]))
        pygame.draw.circle(self.screen, pygame.Color("#383838"), pos, radius)
        pygame.draw.circle(self.screen, pygame.Color("#9E9E9E"), pos, max(2, int(radius * 0.68)))
        pygame.draw.circle(self.screen, pygame.Color("#222222"), pos, max(1, int(radius * 0.32)))

    def draw_robot_arm(self, target_point, grip_open=1.0):
        """Draw the Tecnoferrari palletizer arm with articulated gripper."""
        base_point, elbow_point, hand_point = self.solve_two_joint_arm(*target_point)
        bx, by = base_point

        pygame.draw.rect(self.screen, pygame.Color("#444444"), (bx - px(15), by - px(4), px(30), px(9)), border_radius=px(3))
        pygame.draw.rect(self.screen, pygame.Color("#2E2E2E"), (bx - px(20), by + px(1), px(40), px(8)), border_radius=px(3))
        for bolt_dx in (-px(14), px(14)):
            pygame.draw.circle(self.screen, pygame.Color("#8A8A8A"), (int(bx + bolt_dx), int(by + px(5))), max(1, px(2)))

        self._draw_tapered_link(base_point, elbow_point, px(16), px(11))
        self._draw_tapered_link(elbow_point, hand_point, px(11), px(7))

        self._draw_joint(base_point, px(14))
        self._draw_joint(elbow_point, px(11))
        self._draw_joint(hand_point, px(7))

        angle = atan2(hand_point[1] - elbow_point[1], hand_point[0] - elbow_point[0])
        spread = 0.35 + 0.55 * grip_open
        for sign in (-1, 1):
            knuckle = (
                hand_point[0] + cos(angle + sign * spread) * px(9),
                hand_point[1] + sin(angle + sign * spread) * px(9),
            )
            tip = (
                knuckle[0] + cos(angle + sign * spread * 0.25) * px(8),
                knuckle[1] + sin(angle + sign * spread * 0.25) * px(8),
            )
            pygame.draw.lines(self.screen, pygame.Color("#D8D8D8"), False, [hand_point, knuckle, tip], max(2, px(3)))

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

    def draw_banner(self):
        """Draw the title banner and next-piece preview box."""
        self.screen.fill(pygame.Color("#202020"), (0, 0, GAME_WIDTH, TOP_PANEL_HEIGHT))
        self.screen.fill(ACCENT_COLOR, (0, TOP_PANEL_HEIGHT - px(4), GAME_WIDTH, px(4)))

        logo_rect = self.logo_surface.get_rect(midleft=(BANNER_PADDING + px(8), TOP_PANEL_HEIGHT / 2))
        plate = logo_rect.inflate(px(16), px(12))
        pygame.draw.rect(self.screen, pygame.Color("#F2F2F2"), plate, border_radius=px(10))
        self.screen.blit(self.logo_surface, logo_rect)

        preview_border = pygame.Rect(PREVIEW_BOX)
        pygame.draw.rect(self.screen, pygame.Color("#454545"), preview_border, border_radius=px(16))
        pygame.draw.rect(self.screen, pygame.Color("#2A2A2A"), preview_border.inflate(-px(8), -px(8)), border_radius=px(14))

        label_surface = self.small_font.render("PROSSIMO", True, pygame.Color("#BBBBBB"))
        label_rect = label_surface.get_rect(midtop=(preview_border.centerx, preview_border.top + px(8)))
        self.screen.blit(label_surface, label_rect)

    def draw_controls(self, top):
        """Draw the keyboard controls legend below the score panel."""
        box = pygame.Rect(PREVIEW_BOX.x, top, PREVIEW_BOX.width, px(40) + len(CONTROLS) * px(30))
        pygame.draw.rect(self.screen, pygame.Color("#454545"), box, border_radius=px(16))
        pygame.draw.rect(self.screen, pygame.Color("#2A2A2A"), box.inflate(-px(8), -px(8)), border_radius=px(14))

        title = self.small_font.render("COMANDI", True, pygame.Color("#BBBBBB"))
        self.screen.blit(title, title.get_rect(midtop=(box.centerx, top + px(10))))

        for i, (key, label) in enumerate(CONTROLS):
            y = top + px(36) + i * px(30)
            key_rect = pygame.Rect(box.x + px(14), y, px(62) if key == "SPAZIO" else px(26), px(24))
            pygame.draw.rect(self.screen, pygame.Color("#454545"), key_rect, border_radius=px(5))
            if key in ARROW_POINTS:
                cx, cy = key_rect.center
                pts = [(cx + dx * px(6), cy + dy * px(6)) for dx, dy in ARROW_POINTS[key]]
                pygame.draw.polygon(self.screen, pygame.Color("#EEEEEE"), pts)
            else:
                key_text = self.small_font.render(key, True, pygame.Color("#EEEEEE"))
                self.screen.blit(key_text, key_text.get_rect(center=key_rect.center))

            label_surf = self.small_font.render(label, True, pygame.Color("#DDDDDD"))
            self.screen.blit(label_surf, label_surf.get_rect(midleft=(box.x + px(84), key_rect.centery)))

    def draw_sidebar(self, score, lines, level):
        """Draw the score, lines, level, and controls panels."""
        self.screen.fill(
            COLOR_SIDEBAR_BORDER, (GRID_WIDTH, 0, SIDEBAR_BORDER, PLAYFIELD_TOP + GRID_HEIGHT)
        )

        score_box = pygame.Rect(PREVIEW_BOX.x, PLAYFIELD_TOP + BANNER_PADDING, PREVIEW_BOX.width, px(108))
        pygame.draw.rect(self.screen, pygame.Color("#454545"), score_box, border_radius=px(16))
        pygame.draw.rect(self.screen, pygame.Color("#2A2A2A"), score_box.inflate(-px(8), -px(8)), border_radius=px(14))

        title_surface = self.small_font.render("PUNTEGGIO", True, pygame.Color("#BBBBBB"))
        self.screen.blit(title_surface, title_surface.get_rect(midtop=(score_box.centerx, score_box.top + px(8))))

        score_surface = self.font.render(f"{score:06}", True, COLOR_FONT)
        self.screen.blit(score_surface, score_surface.get_rect(midtop=(score_box.centerx, score_box.top + px(27))))

        divider_y = score_box.top + px(68)
        pygame.draw.line(
            self.screen,
            pygame.Color("#3A3A3A"),
            (score_box.left + px(12), divider_y),
            (score_box.right - px(12), divider_y),
            max(1, px(1)),
        )

        lines_surf = self.tiny_font.render(f"RIGHE {lines}", True, pygame.Color("#CCCCCC"))
        self.screen.blit(lines_surf, lines_surf.get_rect(midbottom=(score_box.left + score_box.width * 0.29, score_box.bottom - px(11))))

        level_surf = self.tiny_font.render(f"LIVELLO {level}", True, pygame.Color("#E85D75"))
        self.screen.blit(level_surf, level_surf.get_rect(midbottom=(score_box.left + score_box.width * 0.73, score_box.bottom - px(11))))

        self.draw_controls(score_box.bottom + px(12))

    def _draw_forklift(self, surface, mast_x, floor_y, lift, cargo_w, progress):
        """Draw the Tecnoferrari forklift facing left on the bay surface."""
        fork_y = floor_y - px(4) - lift
        pygame.draw.rect(surface, pygame.Color("#C8C8C8"), (mast_x - cargo_w - px(4), fork_y, cargo_w + px(4), px(4)))
        pygame.draw.rect(surface, pygame.Color("#B0B0B0"), (mast_x - px(4), fork_y - px(16), px(4), px(20)))

        pygame.draw.rect(surface, pygame.Color("#6E6E6E"), (mast_x, floor_y - px(58), px(4), px(54)))
        pygame.draw.rect(surface, pygame.Color("#A4A4A4"), (mast_x + px(1), floor_y - px(56), px(2), px(50)))

        fx = mast_x + px(4)
        body_y = floor_y - px(27)
        pygame.draw.rect(surface, ACCENT_COLOR, (fx, body_y, px(54), px(20)), border_radius=px(4))
        pygame.draw.rect(surface, pygame.Color("#73001D"), (fx + px(38), body_y + px(2), px(16), px(16)), border_radius=px(5))
        pygame.draw.rect(surface, pygame.Color("#262626"), (fx + px(2), body_y + px(13), px(50), px(5)))

        cab_top = floor_y - px(54)
        pygame.draw.lines(
            surface,
            pygame.Color("#4A4A4A"),
            False,
            [(fx + px(6), body_y), (fx + px(10), cab_top), (fx + px(36), cab_top), (fx + px(42), body_y)],
            max(2, px(3)),
        )
        pygame.draw.rect(surface, pygame.Color("#222222"), (fx + px(18), body_y - px(6), px(12), px(6)), border_radius=px(2))

        pulse = 0.5 + 0.5 * sin(progress * 0.025)
        beacon = (int(fx + px(24)), int(cab_top - px(3)))
        glow_r = px(9)
        glow = pygame.Surface((glow_r * 2, glow_r * 2), pygame.SRCALPHA)
        pygame.draw.circle(glow, (255, 213, 79, int(55 + 110 * pulse)), (glow_r, glow_r), glow_r)
        surface.blit(glow, (beacon[0] - glow_r, beacon[1] - glow_r))
        pygame.draw.circle(surface, pygame.Color("#FF9800"), beacon, max(2, px(3)))

        for wx, wr in ((fx + px(10), px(9)), (fx + px(44), px(8))):
            center = (int(wx), int(floor_y - wr))
            pygame.draw.circle(surface, pygame.Color("#181818"), center, wr)
            pygame.draw.circle(surface, pygame.Color("#9E9E9E"), center, max(2, int(wr * 0.55)))
            rot = -mast_x / max(1, wr)
            for offset in (0.0, pi / 2):
                a = rot + offset
                dx, dy = cos(a) * wr * 0.55, sin(a) * wr * 0.55
                pygame.draw.line(surface, pygame.Color("#333333"), (center[0] - dx, center[1] - dy), (center[0] + dx, center[1] + dy), max(1, px(2)))

    def draw_bottom_bay(self, forklift_animation):
        """Draw the bottom loading bay and the animated forklift removing cleared rows."""
        bay_y = PLAYFIELD_TOP + GRID_HEIGHT
        self.screen.fill(pygame.Color("#1B1B1B"), (0, bay_y, GAME_WIDTH, BOTTOM_BAY_HEIGHT))

        stripe_h = px(8)
        self.screen.set_clip((0, bay_y, GAME_WIDTH, stripe_h))
        self.screen.fill(pygame.Color("#222222"), (0, bay_y, GAME_WIDTH, stripe_h))
        step = px(18)
        for x in range(-stripe_h, GAME_WIDTH + step, step):
            pts = [(x, bay_y + stripe_h), (x + stripe_h, bay_y), (x + px(9) + stripe_h, bay_y), (x + px(9), bay_y + stripe_h)]
            pygame.draw.polygon(self.screen, pygame.Color("#E0A800"), pts)
        self.screen.set_clip(None)

        floor_y = BOTTOM_BAY_HEIGHT - px(10)
        self.screen.fill(pygame.Color("#383838"), (0, bay_y + floor_y, GAME_WIDTH, max(1, px(2))))

        if forklift_animation is None:
            return

        bay_surf = pygame.Surface((GAME_WIDTH, BOTTOM_BAY_HEIGHT), pygame.SRCALPHA)
        t = min(1.0, forklift_animation["progress"] / forklift_animation["duration"])
        rows = forklift_animation["rows"]
        cb = max(8, int(BLOCK_SIZE * 0.54))
        cargo_w = GRID_COLS * cb
        cargo_rest_x = (GRID_WIDTH - cargo_w) / 2
        cargo_rest_bottom = floor_y - px(4)
        stop_mast_x = cargo_rest_x + cargo_w + px(3)
        enter_start_x = GAME_WIDTH + cargo_w + px(16)
        exit_end_x = -px(85)

        show_forklift = True
        alpha = 255
        if t < 0.14:
            u = 1.0 - (1.0 - t / 0.14) ** 2
            cargo_x, cargo_bottom = cargo_rest_x, stripe_h + (cargo_rest_bottom - stripe_h) * u
            mast_x, lift = enter_start_x, 0
            show_forklift = False
        elif t < 0.42:
            u = (t - 0.14) / 0.28
            eased = u * u * (3 - 2 * u)
            cargo_x, cargo_bottom = cargo_rest_x, cargo_rest_bottom
            mast_x, lift = enter_start_x + (stop_mast_x - enter_start_x) * eased, 0
        elif t < 0.56:
            u = (t - 0.42) / 0.14
            lift = px(14) * u * u * (3 - 2 * u)
            cargo_x, cargo_bottom = cargo_rest_x, cargo_rest_bottom - lift
            mast_x = stop_mast_x
        else:
            u = (t - 0.56) / 0.44
            eased = u * u
            mast_x = stop_mast_x + (exit_end_x - stop_mast_x) * eased
            lift = px(14)
            cargo_x, cargo_bottom = cargo_rest_x + (mast_x - stop_mast_x), cargo_rest_bottom - lift
            alpha = int(255 * max(0.0, 1.0 - max(0.0, (u - 0.35) / 0.65)))

        if show_forklift:
            self._draw_forklift(bay_surf, mast_x, floor_y, lift, cargo_w, forklift_animation["progress"])

        cargo_top = cargo_bottom - len(rows) * cb
        for i, row in enumerate(rows):
            for j, shape_id in enumerate(row):
                if shape_id != EMPTY_BLOCK:
                    self.draw_block(SHAPE_COLORS[shape_id], cargo_x + j * cb, cargo_top + i * cb, block_size=cb, surface=bay_surf)

        bay_surf.set_alpha(alpha)
        self.screen.blit(bay_surf, (0, bay_y))

    def render(self, state: GameState, spawn_animation=None, arm_return_animation=None, forklift_animation=None):
        """Render one complete frame from the current game state."""
        self.screen.fill(COLOR_BACKGROUND)

        self.draw_banner()
        self.draw_grid(state.grid)
        self.draw_sidebar(score=state.score, lines=state.lines, level=state.level)
        self.draw_bottom_bay(forklift_animation)

        if spawn_animation is not None:
            arm_target, grip_open = self.get_spawn_arm_state(spawn_animation)
        elif arm_return_animation is not None:
            arm_target, grip_open = self.get_return_arm_point(arm_return_animation), 1.0
        else:
            arm_target, grip_open = self.get_preview_piece_anchor(SHAPES[state.next_shape_id]), 1.0
        self.draw_robot_arm(arm_target, grip_open=grip_open)

        if spawn_animation is None:
            ghost_y = self.get_ghost_piece_y(state)
            self.draw_ghost_shape(
                state.piece.shape,
                state.piece.shape_id,
                state.piece.x * BLOCK_SIZE,
                PLAYFIELD_TOP + ghost_y * BLOCK_SIZE,
            )
            self.draw_shape(
                state.piece.shape,
                state.piece.shape_id,
                state.piece.x * BLOCK_SIZE,
                PLAYFIELD_TOP + state.piece.y * BLOCK_SIZE,
            )
            preview_center = self.get_preview_piece_anchor(SHAPES[state.next_shape_id])
            self.draw_shape_centered(
                SHAPES[state.next_shape_id],
                state.next_shape_id,
                preview_center[0],
                preview_center[1],
                block_size=int(BLOCK_SIZE * 0.72),
            )
        else:
            carried_piece = spawn_animation["piece"]
            self.draw_shape_centered(
                carried_piece.shape,
                carried_piece.shape_id,
                arm_target[0],
                arm_target[1],
                block_size=int(BLOCK_SIZE * 0.72),
            )

        if state.is_game_over:
            self.draw_game_over_screen()

        pygame.display.flip()
