"""Central constants for board size, colors, rendering, and gravity tuning."""

import ctypes
import sys

import pygame

# shortcut: system DPI only, per-monitor DPI changes not handled
UI_SCALE = 1.0
if sys.platform == "win32":
    # Without DPI awareness Windows bitmap-stretches the window and it looks blurry.
    try:
        ctypes.windll.shcore.SetProcessDpiAwareness(1)
        UI_SCALE = ctypes.windll.user32.GetDpiForSystem() / 96
    except (AttributeError, OSError):
        pass


def px(value):
    """Scale a design-pixel value (designed at 100% DPI) to real screen pixels."""
    return round(value * UI_SCALE)




SHAPE_COLORS = [
    pygame.Color("#00BCD4"),
    pygame.Color("#485FE5"),
    pygame.Color("#FF9800"),
    pygame.Color("#FFEB3B"),
    pygame.Color("#4CAF50"),
    pygame.Color("#A629BC"),
    pygame.Color("#F44336"),
]

COLOR_SIDEBAR_BORDER = pygame.Color("#1A1A1A")
COLOR_EMPTY_BLOCK = pygame.Color("#343434")
COLOR_FONT = pygame.Color("#FFFFFF")
COLOR_BACKGROUND = pygame.Color("#292929")
COLOR_GAME_OVER_OVERLAY = pygame.Color("#000000")
ALPHA_GAME_OVER_OVERLAY = 200


# Board dimensions.
GRID_ROWS = 20
GRID_COLS = 10

# Gravity constants.
GRAVITY_SPEED = 2
GRAVITY_ACCELERATION = 0.00001
GRAVITY_THRESHOLD = 1000

# Scoring table (1-4 lines).
LINE_SCORES = (0, 100, 300, 500, 800)

# Layout geometry.
BLOCK_SIZE = px(26)
SIDEBAR_BORDER = px(16)
SIDEBAR_WIDTH_BLOCKS = 7
TOP_PANEL_HEIGHT = BLOCK_SIZE * 3 + px(40)
BOTTOM_BAY_HEIGHT = px(94)
