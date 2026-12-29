package com.lorenzoa2103.tecnoblocks.ui

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import com.lorenzoa2103.tecnoblocks.engine.GameEvent

/**
 * Zero-permission haptic feedback driver backed by [View.performHapticFeedback].
 */
class HapticController(
    private val view: View,
    private val isEnabledProvider: () -> Boolean,
) {
    fun onEvent(event: GameEvent) {
        if (!isEnabledProvider()) return

        when (event) {
            GameEvent.PieceMoved -> perform(HapticFeedbackConstants.CLOCK_TICK)
            GameEvent.PieceRotated -> perform(HapticFeedbackConstants.KEYBOARD_TAP)
            GameEvent.PieceLocked -> perform(HapticFeedbackConstants.CLOCK_TICK)
            GameEvent.HardDropped -> performStrongConfirm()
            is GameEvent.LinesCleared -> performStrongConfirm()
            is GameEvent.NewHighScore -> Unit
            GameEvent.GameOver -> performReject()
        }
    }

    private fun perform(constant: Int) {
        view.performHapticFeedback(constant)
    }

    private fun performStrongConfirm() {
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        perform(constant)
    }

    private fun performReject() {
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.REJECT
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        perform(constant)
    }
}
