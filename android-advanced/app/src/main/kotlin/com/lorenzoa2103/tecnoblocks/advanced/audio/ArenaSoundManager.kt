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
import kotlin.math.min

/**
 * Handles 11 low-latency SFX via [SoundPool] and gapless streaming playback of 32-bar
 * multi-section tracks via [AudioTrack.MODE_STREAM] (safe on all API 24-36 devices
 * regardless of MODE_STATIC buffer ceiling), plus adaptive combo intensity boost.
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
    @Volatile private var comboTierLevel: Int = 0
    @Volatile private var released: Boolean = false
    @Volatile private var streamGeneration: Int = 0

    private var activeTrack: AudioTrack? = null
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

        startStreamAsync(initialTrack)
    }

    fun selectTrack(trackId: MusicTrackId) {
        synchronized(lock) {
            if (released || currentTrackId == trackId) return
            currentTrackId = trackId
        }
        startStreamAsync(trackId)
    }

    fun setComboIntensity(tierLevel: Int) {
        val clamped = tierLevel.coerceIn(0, 6)
        synchronized(lock) {
            if (comboTierLevel == clamped) return
            comboTierLevel = clamped
            applyVolumeAndRateLocked()
        }
    }

    private fun startStreamAsync(trackId: MusicTrackId) {
        val gen = synchronized(lock) {
            stopAndReleaseTrackLocked()
            ++streamGeneration
        }
        thread(start = true, isDaemon = true, name = "arena-stream-${trackId.name}") {
            val pcm = runCatching { MultiTrackSynth.generateTrackPcm(trackId) }.getOrNull() ?: return@thread
            if (pcm.isEmpty()) return@thread

            val minBuf = AudioTrack.getMinBufferSize(
                MultiTrackSynth.SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(8192)
            val bufferBytes = maxOf(minBuf * 2, 16384)

            val track = runCatching {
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
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .setBufferSizeInBytes(bufferBytes)
                    .build()
            }.getOrNull() ?: return@thread

            synchronized(lock) {
                if (released || gen != streamGeneration) {
                    runCatching { track.release() }
                    return@thread
                }
                activeTrack = track
                applyVolumeAndRateLocked()
                if (musicEnabled && !inBackground) {
                    runCatching { track.play() }
                }
            }

            // Stream loop in 4096-sample chunks with zero-gap wraparound
            var cursor = 0
            val chunkSize = 4096
            while (!released && gen == streamGeneration) {
                val shouldPlay = musicEnabled && !inBackground
                if (!shouldPlay) {
                    runCatching { Thread.sleep(60) }
                    continue
                }
                val toWrite = min(chunkSize, pcm.size - cursor)
                val written = runCatching { track.write(pcm, cursor, toWrite) }.getOrDefault(-1)
                if (written <= 0) {
                    runCatching { Thread.sleep(25) }
                    continue
                }
                cursor = (cursor + written) % pcm.size
            }
        }
    }

    fun setMusicEnabled(enabled: Boolean) {
        synchronized(lock) {
            musicEnabled = enabled
            syncPlayStateLocked()
        }
    }

    fun setSfxEnabled(enabled: Boolean) {
        sfxEnabled = enabled
    }

    fun setDucked(isDucked: Boolean) {
        synchronized(lock) {
            ducked = isDucked
            applyVolumeAndRateLocked()
        }
    }

    fun onAppBackground() {
        synchronized(lock) {
            inBackground = true
            syncPlayStateLocked()
        }
    }

    fun onAppForeground() {
        synchronized(lock) {
            inBackground = false
            syncPlayStateLocked()
        }
    }

    fun playPurchase() = playSound(sfxPurchase, 0.85f)
    fun playStarTick() = playSound(sfxComboUp, 0.65f)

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
            is ArenaGameEvent.ComboTierUp -> playSound(sfxComboUp, 0.75f)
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
            ++streamGeneration
            stopAndReleaseTrackLocked()
        }
        runCatching { soundPool?.release() }
    }

    private fun stopAndReleaseTrackLocked() {
        activeTrack?.let { t ->
            runCatching {
                if (t.playState == AudioTrack.PLAYSTATE_PLAYING) t.pause()
                t.flush()
                t.release()
            }
        }
        activeTrack = null
    }

    private fun syncPlayStateLocked() {
        val track = activeTrack ?: return
        if (released) return
        val shouldPlay = musicEnabled && !inBackground
        runCatching {
            if (shouldPlay) {
                if (track.playState != AudioTrack.PLAYSTATE_PLAYING) track.play()
            } else {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.pause()
            }
        }
    }

    private fun applyVolumeAndRateLocked() {
        val track = activeTrack ?: return
        if (released) return
        val targetVol = when {
            ducked -> 0.24f
            comboTierLevel >= 4 -> 0.68f
            comboTierLevel >= 2 -> 0.62f
            else -> 0.56f
        }
        val targetRate = when {
            ducked -> MultiTrackSynth.SAMPLE_RATE
            comboTierLevel >= 5 -> (MultiTrackSynth.SAMPLE_RATE * 1.035f).toInt()
            comboTierLevel >= 3 -> (MultiTrackSynth.SAMPLE_RATE * 1.018f).toInt()
            else -> MultiTrackSynth.SAMPLE_RATE
        }
        runCatching { track.setVolume(targetVol) }
        runCatching { track.playbackRate = targetRate }
    }
}
