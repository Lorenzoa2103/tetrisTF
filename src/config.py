"""Central constants for board size, colors, rendering, and gravity tuning."""

import pygame




SHAPE_COLORS = [
    pygame.Color("#00BCD4"),
    pygame.Color("#485FE5"),
    pygame.Color("#FF9800"),
    pygame.Color("#FFEB3B"),
    pygame.Color("#4CAF50"),
    pygame.Color("#A629BC"),
    pygame.Color("#F44336"),
]

COLOR_SIDEBAR_BORDER = pygame.Color("#DDDDDD")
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

# Layout geometry.
BLOCK_SIZE = 30
SIDEBAR_BORDER = 20
SIDEBAR_WIDTH_BLOCKS = 6
TOP_PANEL_HEIGHT = BLOCK_SIZE * 3 + 36
