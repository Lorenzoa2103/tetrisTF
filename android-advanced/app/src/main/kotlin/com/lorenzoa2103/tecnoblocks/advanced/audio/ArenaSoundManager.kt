package com.lorenzoa2103.tecnoblocks.advanced.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import com.lorenzoa2103.tecnoblocks.advanced.R
import com.lorenzoa2103.tecnoblocks.advanced.engine.ArenaGameEvent
import com.lorenzoa2103.tecnoblocks.advanced.model.MusicTrackId
import kotlin.concurrent.thread

/**
 * Handles 11 low-latency SFX via [SoundPool] and hot-swappable gapless looping BGM
 * via a single active static [AudioTrack] generated on-demand by [MultiTrackSynth].
 */
class ArenaSoundManager(
    context: Context,
    initialTrack: MusicTrackId,
    initialMusicEnabled: Boolean,
    initialSfxEnabled: Boolean,
) {
    private val appContext = context.applicationContext
    private val lock = Any()

    @Volatile private var currentTrackId: MusicTrackId = initialTrack
    @Volatile private var musicEnabled: Boolean = initialMusicEnabled
    @Volatile private var sfxEnabled: Boolean = initialSfxEnabled
    @Volatile private var inBackground: Boolean = false
    @Volatile private var ducked: Boolean = false
    @Volatile private var released: Boolean = false
    @Volatile private var loadGeneration: Int = 0

    private var bgmTrack: AudioTrack? = null
    private val soundPool: SoundPool?
    private val sfxMove: Int
    private val sfxRotate: Int
    private val sfxLock: Int
    private val sfxHardDrop: Int
    private val sfxLineClear: Int
    private val sfxQuadClear: Int
    private val sfxComboUp: Int
    private val sfxNewRecord: Int
    private val sfxVictory: Int
    private val sfxPurchase: Int
    private val sfxGameOver: Int

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val pool = runCatching {
            SoundPool.Builder()
                .setMaxStreams(8)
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
        sfxComboUp = pool?.load(appContext, R.raw.sfx_combo_up, 1) ?: 0
        sfxNewRecord = pool?.load(appContext, R.raw.sfx_new_record, 1) ?: 0
        sfxVictory = pool?.load(appContext, R.raw.sfx_victory, 1) ?: 0
        sfxPurchase = pool?.load(appContext, R.raw.sfx_purchase, 1) ?: 0
        sfxGameOver = pool?.load(appContext, R.raw.sfx_game_over, 1) ?: 0

        loadTrackAsync(initialTrack)
    }

    fun selectTrack(trackId: MusicTrackId) {
        synchronized(lock) {
            if (released || currentTrackId == trackId) return
            currentTrackId = trackId
        }
        loadTrackAsync(trackId)
    }

    private fun loadTrackAsync(trackId: MusicTrackId) {
        val gen = synchronized(lock) { ++loadGeneration }
        thread(start = true, isDaemon = true, name = "arena-bgm-${trackId.name}") {
            val pcm = runCatching { MultiTrackSynth.generateTrackPcm(trackId) }.getOrNull() ?: return@thread
            val newTrack = runCatching {
                val musicAttrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
                val format = AudioFormat.Builder()
                    .setSampleRate(MultiTrackSynth.SAMPLE_RATE)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()

                AudioTrack.Builder()
                    .setAudioAttributes(musicAttrs)
                    .setAudioFormat(format)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(pcm.size * 2)
                    .build()
                    .apply {
                        write(pcm, 0, pcm.size)
                        setLoopPoints(0, pcm.size, -1)
                    }
            }.getOrNull() ?: return@thread

            synchronized(lock) {
                if (released || gen != loadGeneration) {
                    runCatching { newTrack.release() }
                    return@thread
                }
                releaseBgmLocked()
                bgmTrack = newTrack
                syncBgmLocked()
            }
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

    fun playPurchase() = playSound(sfxPurchase, 0.85f)

    fun playEvent(event: ArenaGameEvent) {
        when (event) {
            ArenaGameEvent.PieceMoved -> playSound(sfxMove, 0.42f)
            ArenaGameEvent.PieceRotated -> playSound(sfxRotate, 0.58f)
            ArenaGameEvent.PieceLocked -> playSound(sfxLock, 0.62f)
            ArenaGameEvent.HardDropped -> playSound(sfxHardDrop, 0.82f)
            is ArenaGameEvent.LinesCleared -> {
                if (event.breakdown.linesCleared >= 4) playSound(sfxQuadClear, 0.95f)
                else playSound(sfxLineClear, 0.82f)
            }
            is ArenaGameEvent.ComboTierUp -> playSound(sfxComboUp, 0.72f)
            is ArenaGameEvent.NewHighScore -> playSound(sfxNewRecord, 0.80f)
            is ArenaGameEvent.LevelVictory -> playSound(sfxVictory, 0.92f)
            ArenaGameEvent.GameOver -> playSound(sfxGameOver, 0.85f)
            is ArenaGameEvent.SpawnReleased -> Unit
        }
    }

    private fun playSound(soundId: Int, volume: Float) {
        if (!sfxEnabled || released || inBackground || soundId == 0) return
        val pool = soundPool ?: return
        runCatching { pool.play(soundId, volume, volume, 1, 0, 1.0f) }
    }

    fun release() {
        synchronized(lock) {
            if (released) return
            released = true
            releaseBgmLocked()
        }
        runCatching { soundPool?.release() }
    }

    private fun releaseBgmLocked() {
        bgmTrack?.let { track ->
            runCatching {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.pause()
                track.release()
            }
        }
        bgmTrack = null
    }

    private fun syncBgmLocked() {
        val track = bgmTrack ?: return
        if (released) return
        runCatching { track.setVolume(if (ducked) 0.25f else 0.58f) }
        val shouldPlay = musicEnabled && !inBackground
        runCatching {
            if (shouldPlay) {
                if (track.playState != AudioTrack.PLAYSTATE_PLAYING) track.play()
            } else {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.pause()
            }
        }
    }
}
