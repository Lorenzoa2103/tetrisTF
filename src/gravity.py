from src.config import GRAVITY_ACCELERATION, GRAVITY_SPEED, GRAVITY_THRESHOLD


class Gravity:
    """Time-based drop accumulator for the active piece."""

    def __init__(self):
        """Initialize the current fall speed and accumulated progress."""
        self.speed = GRAVITY_SPEED
        self.progress = 0 #progress accumulates movement over time until enough has built up to drop a row.

    def reset_progress(self):
        """Clear accumulated drop progress after a row movement."""
        self.progress = 0

    def update_progress(self, dt):
        """Advance gravity by dt and report when a drop should occur."""
        self.speed += GRAVITY_ACCELERATION * dt
        self.progress += self.speed * dt

        #If progress has reached or exceeded GRAVITY_THRESHOLD, returns True to indicate the piece should drop one row.
        if self.progress >= GRAVITY_THRESHOLD:
            return True

        return False
