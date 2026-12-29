package com.lorenzoa2103.tecnoblocks.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import com.lorenzoa2103.tecnoblocks.R
import com.lorenzoa2103.tecnoblocks.engine.GameEvent
import kotlin.concurrent.thread

/**
 * Manages low-latency game SFX via [SoundPool] and gapless looping background music
 * via a static [AudioTrack] fed by [ChiptuneSynth]. All audio operations are guarded
 * so missing audio hardware never crashes gameplay.
 */
class SoundManager(
    context: Context,
    initialMusicEnabled: Boolean,
    initialSfxEnabled: Boolean,
) {
    private val appContext = context.applicationContext
    private val lock = Any()

    @Volatile
    private var musicEnabled = initialMusicEnabled

    @Volatile
    private var sfxEnabled = initialSfxEnabled

    @Volatile
    private var inBackground = false

    @Volatile
    private var ducked = false

    @Volatile
    private var released = false

    private var bgmTrack: AudioTrack? = null
    private val soundPool: SoundPool?
    private val sfxMove: Int
    private val sfxRotate: Int
    private val sfxLock: Int
    private val sfxHardDrop: Int
    private val sfxLineClear: Int
    private val sfxQuadClear: Int
    private val sfxNewRecord: Int
    private val sfxGameOver: Int

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val pool = runCatching {
            SoundPool.Builder()
                .setMaxStreams(6)
                .setAudioAttributes(attrs)
                .build()
        }.getOrNull()

        soundPool = pool
        sfxMove = pool?.load(appContext, R.raw.sfx_move, 1) ?: 0
        sfxRotate = pool?.load(appContext, R.raw.sfx_rotate, 1) ?: 0
        sfxLock = pool?.load(appContext, R.raw.sfx_lock, 1) ?: 0
        sfxHardDrop = pool?.load(appContext, R.raw.sfx_hard_drop, 1) ?: 0
        sfxLineClear = pool?.load(appContext, R.raw.sfx_line_clear, 1) ?: 0
        sfxQuadClear = pool?.load(appContext, R.raw.sfx_quad_clear, 1) ?: 0
        sfxNewRecord = pool?.load(appContext, R.raw.sfx_new_record, 1) ?: 0
        sfxGameOver = pool?.load(appContext, R.raw.sfx_game_over, 1) ?: 0

        // Synthesize BGM PCM off the main thread so startup stays instant
        thread(start = true, isDaemon = true, name = "tecnoblocks-bgm-init") {
            initBgmTrack()
        }
    }

    private fun initBgmTrack() {
        val pcm = runCatching { ChiptuneSynth.generateBgmLoopPcm() }.getOrNull() ?: return
        val byteCount = pcm.size * 2

        val track = runCatching {
            val musicAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            val format = AudioFormat.Builder()
                .setSampleRate(ChiptuneSynth.SAMPLE_RATE)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()

            AudioTrack.Builder()
                .setAudioAttributes(musicAttrs)
                .setAudioFormat(format)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(byteCount)
                .build()
                .apply {
                    write(pcm, 0, pcm.size)
                    setLoopPoints(0, pcm.size, -1)
                }
        }.getOrNull() ?: return

        synchronized(lock) {
            if (released) {
                runCatching { track.release() }
                return
            }
            bgmTrack = track
            syncBgmLocked()
        }
    }

    fun setMusicEnabled(enabled: Boolean) {
        synchronized(lock) {
            musicEnabled = enabled
            syncBgmLocked()
        }
    }

    fun setSfxEnabled(enabled: Boolean) {
        sfxEnabled = enabled
    }

    fun setDucked(isDucked: Boolean) {
        synchronized(lock) {
            ducked = isDucked
            syncBgmLocked()
        }
    }

    fun onAppBackground() {
        synchronized(lock) {
            inBackground = true
            syncBgmLocked()
        }
    }

    fun onAppForeground() {
        synchronized(lock) {
            inBackground = false
            syncBgmLocked()
        }
    }

    fun playEvent(event: GameEvent) {
        if (!sfxEnabled || released || inBackground) return
        val pool = soundPool ?: return

        val (soundId, volume) = when (event) {
            GameEvent.PieceMoved -> sfxMove to 0.45f
            GameEvent.PieceRotated -> sfxRotate to 0.60f
            GameEvent.PieceLocked -> sfxLock to 0.65f
            GameEvent.HardDropped -> sfxHardDrop to 0.85f
            is GameEvent.LinesCleared -> if (event.count >= 4) {
                sfxQuadClear to 0.95f
            } else {
                sfxLineClear to 0.85f
            }
            is GameEvent.NewHighScore -> sfxNewRecord to 0.80f
            GameEvent.GameOver -> sfxGameOver to 0.85f
        }

        if (soundId != 0) {
            runCatching { pool.play(soundId, volume, volume, 1, 0, 1.0f) }
        }
    }

    fun release() {
        synchronized(lock) {
            if (released) return
            released = true
            bgmTrack?.let { track ->
                runCatching {
                    if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                        track.pause()
                    }
                    track.release()
                }
            }
            bgmTrack = null
        }
        runCatching { soundPool?.release() }
    }

    private fun syncBgmLocked() {
        val track = bgmTrack ?: return
        if (released) return
        val volume = if (ducked) VOLUME_DUCKED else VOLUME_ACTIVE
        runCatching { track.setVolume(volume) }

        val shouldPlay = musicEnabled && !inBackground
        runCatching {
            if (shouldPlay) {
                if (track.playState != AudioTrack.PLAYSTATE_PLAYING) {
                    track.play()
                }
            } else {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.pause()
                }
            }
        }
    }

    companion object {
        private const val VOLUME_ACTIVE = 0.58f
        private const val VOLUME_DUCKED = 0.22f
    }
}
