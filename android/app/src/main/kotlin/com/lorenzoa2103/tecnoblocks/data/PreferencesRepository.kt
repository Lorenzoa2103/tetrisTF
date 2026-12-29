package com.lorenzoa2103.tecnoblocks.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Lightweight SharedPreferences storage for local high score, audio/haptics preferences,
 * and first-launch gesture onboarding state.
 */
class PreferencesRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var highScore: Int
        get() = prefs.getInt(KEY_HIGH_SCORE, 0)
        set(value) {
            prefs.edit().putInt(KEY_HIGH_SCORE, value).apply()
        }

    var hapticsEnabled: Boolean
        get() = prefs.getBoolean(KEY_HAPTICS_ENABLED, true)
        set(value) {
            prefs.edit().putBoolean(KEY_HAPTICS_ENABLED, value).apply()
        }

    var musicEnabled: Boolean
        get() = prefs.getBoolean(KEY_MUSIC_ENABLED, true)
        set(value) {
            prefs.edit().putBoolean(KEY_MUSIC_ENABLED, value).apply()
        }

    var sfxEnabled: Boolean
        get() = prefs.getBoolean(KEY_SFX_ENABLED, true)
        set(value) {
            prefs.edit().putBoolean(KEY_SFX_ENABLED, value).apply()
        }

    var hasSeenGestureGuide: Boolean
        get() = prefs.getBoolean(KEY_HAS_SEEN_GUIDE, false)
        set(value) {
            prefs.edit().putBoolean(KEY_HAS_SEEN_GUIDE, value).apply()
        }

    companion object {
        private const val PREFS_NAME = "tecnoblocks_prefs"
        private const val KEY_HIGH_SCORE = "high_score"
        private const val KEY_HAPTICS_ENABLED = "haptics_enabled"
        private const val KEY_MUSIC_ENABLED = "music_enabled"
        private const val KEY_SFX_ENABLED = "sfx_enabled"
        private const val KEY_HAS_SEEN_GUIDE = "has_seen_gesture_guide"
    }
}
