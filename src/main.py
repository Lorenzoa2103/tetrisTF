"""Application entrypoint that creates and starts the game."""
import os
import sys


if __package__ is None or __package__ == "":
	sys.path.insert(0, os.path.dirname(os.path.dirname(__file__)))

from src.game import Game


game = Game()
game.start()
