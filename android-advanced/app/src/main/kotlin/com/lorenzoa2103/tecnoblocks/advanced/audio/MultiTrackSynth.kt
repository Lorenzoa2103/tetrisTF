package com.lorenzoa2103.tecnoblocks.advanced.audio

import com.lorenzoa2103.tecnoblocks.advanced.model.MusicTrackId
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Pure Kotlin procedural synthesizer producing 5 distinct, 100% original,
 * copyright-free industrial-arcade background loops (16 kHz mono 16-bit PCM).
 */
object MultiTrackSynth {
    const val SAMPLE_RATE = 16000
    private const val TOTAL_STEPS = 128 // 8 bars * 16 sixteenth-notes

    private data class TrackSpec(
        val bpm: Double,
        val lead: IntArray,
        val bassRoots: IntArray,
        val chords: Array<IntArray>,
        val leadDuty: Double,
        val leadMix: Double,
        val bassSawMix: Double,
        val doubleKick: Boolean,
        val noiseSeed: Int,
    )

    private fun specFor(trackId: MusicTrackId): TrackSpec = when (trackId) {
        MusicTrackId.LINE_SHIFT_132 -> TrackSpec(
            bpm = 132.0,
            lead = intArrayOf(
                69, 0, 72, 0, 76, 0, 74, 72, 69, 0, 64, 0, 69, 72, 74, 0,
                77, 0, 76, 0, 72, 0, 69, 0, 72, 0, 74, 72, 69, 0, 0, 0,
                72, 0, 76, 0, 79, 0, 76, 74, 72, 0, 67, 0, 72, 74, 76, 0,
                74, 0, 71, 0, 67, 0, 71, 74, 79, 0, 76, 0, 74, 0, 0, 0,
                81, 0, 79, 76, 72, 0, 76, 0, 74, 0, 72, 0, 69, 0, 72, 0,
                77, 0, 76, 74, 72, 0, 69, 0, 65, 0, 69, 72, 74, 0, 72, 0,
                74, 0, 77, 0, 81, 0, 77, 76, 74, 0, 69, 0, 74, 76, 77, 0,
                76, 0, 71, 0, 76, 0, 79, 0, 76, 0, 74, 0, 71, 0, 0, 0,
            ),
            bassRoots = intArrayOf(45, 41, 48, 43, 45, 41, 50, 40),
            chords = arrayOf(
                intArrayOf(57, 60, 64), intArrayOf(53, 57, 60), intArrayOf(60, 64, 67), intArrayOf(55, 59, 62),
                intArrayOf(57, 60, 64), intArrayOf(53, 57, 60), intArrayOf(50, 53, 57), intArrayOf(52, 56, 59),
            ),
            leadDuty = 0.25, leadMix = 0.65, bassSawMix = 0.10, doubleKick = false, noiseSeed = 0x51A3C7D9,
        )

        MusicTrackId.VIVAJET_SYNTH_124 -> TrackSpec(
            bpm = 124.0,
            lead = intArrayOf(
                66, 0, 0, 69, 0, 73, 0, 76, 74, 0, 73, 0, 69, 0, 0, 0,
                62, 0, 0, 66, 0, 69, 0, 74, 73, 0, 69, 0, 66, 0, 0, 0,
                69, 0, 0, 73, 0, 76, 0, 81, 78, 0, 76, 0, 73, 0, 0, 0,
                64, 0, 0, 68, 0, 71, 0, 76, 73, 0, 71, 0, 68, 0, 0, 0,
                73, 0, 76, 0, 78, 0, 76, 0, 73, 0, 69, 0, 73, 0, 0, 0,
                74, 0, 73, 0, 69, 0, 66, 0, 69, 0, 74, 0, 78, 0, 0, 0,
                76, 0, 73, 0, 69, 0, 73, 0, 76, 0, 81, 0, 78, 0, 0, 0,
                76, 0, 71, 0, 68, 0, 71, 0, 73, 0, 71, 0, 68, 0, 0, 0,
            ),
            bassRoots = intArrayOf(42, 38, 45, 40, 42, 38, 45, 40),
            chords = arrayOf(
                intArrayOf(54, 57, 61), intArrayOf(50, 54, 57), intArrayOf(57, 61, 64), intArrayOf(52, 56, 59),
                intArrayOf(54, 57, 61), intArrayOf(50, 54, 57), intArrayOf(57, 61, 64), intArrayOf(52, 56, 59),
            ),
            leadDuty = 0.50, leadMix = 0.35, bassSawMix = 0.45, doubleKick = false, noiseSeed = 0x2F41B873,
        )

        MusicTrackId.AGV_PULSE_138 -> TrackSpec(
            bpm = 138.0,
            lead = intArrayOf(
                74, 0, 74, 77, 0, 81, 0, 79, 77, 0, 74, 0, 70, 0, 74, 0,
                72, 0, 72, 76, 0, 79, 0, 76, 74, 0, 72, 0, 67, 0, 72, 0,
                70, 0, 70, 74, 0, 77, 0, 74, 72, 0, 70, 0, 69, 0, 70, 0,
                69, 0, 72, 0, 76, 0, 79, 0, 76, 0, 73, 0, 69, 0, 0, 0,
                81, 0, 79, 0, 77, 0, 74, 0, 77, 0, 81, 0, 84, 0, 81, 0,
                79, 0, 76, 0, 72, 0, 76, 0, 79, 0, 76, 0, 74, 0, 72, 0,
                74, 0, 70, 0, 74, 0, 77, 0, 79, 0, 77, 0, 74, 0, 70, 0,
                76, 0, 73, 0, 69, 0, 73, 0, 76, 0, 79, 0, 81, 0, 0, 0,
            ),
            bassRoots = intArrayOf(38, 36, 46, 45, 38, 36, 46, 45),
            chords = arrayOf(
                intArrayOf(50, 53, 57), intArrayOf(48, 52, 55), intArrayOf(46, 50, 53), intArrayOf(45, 49, 52),
                intArrayOf(50, 53, 57), intArrayOf(48, 52, 55), intArrayOf(46, 50, 53), intArrayOf(45, 49, 52),
            ),
            leadDuty = 0.125, leadMix = 0.70, bassSawMix = 0.55, doubleKick = false, noiseSeed = 0x7712A93D,
        )

        MusicTrackId.HEAVY_PRESS_144 -> TrackSpec(
            bpm = 144.0,
            lead = intArrayOf(
                64, 64, 0, 65, 64, 0, 67, 0, 64, 0, 71, 0, 69, 67, 65, 0,
                64, 64, 0, 65, 64, 0, 72, 0, 71, 0, 69, 0, 67, 0, 65, 0,
                67, 67, 0, 69, 67, 0, 71, 0, 74, 0, 72, 0, 71, 0, 67, 0,
                65, 0, 69, 0, 72, 0, 76, 0, 74, 0, 71, 0, 68, 0, 0, 0,
                76, 0, 76, 0, 77, 0, 76, 0, 72, 0, 71, 0, 69, 0, 71, 0,
                76, 0, 74, 0, 72, 0, 69, 0, 65, 0, 69, 0, 72, 0, 0, 0,
                71, 0, 74, 0, 79, 0, 76, 0, 74, 0, 72, 0, 71, 0, 69, 0,
                68, 0, 71, 0, 76, 0, 71, 0, 68, 0, 65, 0, 64, 0, 0, 0,
            ),
            bassRoots = intArrayOf(40, 41, 43, 41, 40, 41, 43, 40),
            chords = arrayOf(
                intArrayOf(52, 55, 59), intArrayOf(53, 57, 60), intArrayOf(55, 59, 62), intArrayOf(53, 56, 60),
                intArrayOf(52, 55, 59), intArrayOf(53, 57, 60), intArrayOf(55, 59, 62), intArrayOf(52, 56, 59),
            ),
            leadDuty = 0.30, leadMix = 0.80, bassSawMix = 0.72, doubleKick = true, noiseSeed = 0x19C4E22B,
        )

        MusicTrackId.FURNACE_ANTHEM_152 -> TrackSpec(
            bpm = 152.0,
            lead = intArrayOf(
                72, 0, 75, 0, 79, 0, 80, 79, 75, 0, 72, 0, 79, 0, 84, 0,
                83, 0, 79, 0, 74, 0, 79, 0, 83, 0, 80, 0, 79, 0, 74, 0,
                80, 0, 79, 0, 75, 0, 72, 0, 77, 0, 80, 0, 84, 0, 80, 0,
                79, 0, 74, 0, 71, 0, 74, 0, 79, 0, 83, 0, 86, 0, 0, 0,
                84, 0, 80, 0, 79, 0, 75, 0, 84, 0, 83, 0, 79, 0, 75, 0,
                87, 0, 84, 0, 80, 0, 75, 0, 84, 0, 80, 0, 79, 0, 77, 0,
                86, 0, 83, 0, 79, 0, 74, 0, 83, 0, 79, 0, 77, 0, 74, 0,
                79, 0, 83, 0, 86, 0, 84, 0, 83, 0, 79, 0, 72, 0, 0, 0,
            ),
            bassRoots = intArrayOf(36, 43, 44, 43, 36, 41, 38, 43),
            chords = arrayOf(
                intArrayOf(48, 51, 55), intArrayOf(55, 59, 62), intArrayOf(56, 60, 63), intArrayOf(55, 59, 62),
                intArrayOf(48, 51, 55), intArrayOf(53, 56, 60), intArrayOf(50, 53, 56), intArrayOf(55, 59, 62),
            ),
            leadDuty = 0.25, leadMix = 0.78, bassSawMix = 0.78, doubleKick = true, noiseSeed = 0x6D04F5B1,
        )
    }

    fun generateTrackPcm(trackId: MusicTrackId): ShortArray {
        val spec = specFor(trackId)
        val stepSeconds = 60.0 / spec.bpm / 4.0
        val samplesPerStep = (SAMPLE_RATE * stepSeconds).toInt()
        val totalSamples = samplesPerStep * TOTAL_STEPS
        val mix = FloatArray(totalSamples)
        var noiseState = spec.noiseSeed

        for (step in 0 until TOTAL_STEPS) {
            val bar = step / 16
            val stepInBar = step % 16
            val stepStart = step * samplesPerStep

            // Lead voice
            val leadMidi = spec.lead[step]
            if (leadMidi > 0) {
                val freq = midiToFreq(leadMidi)
                val noteSteps = if (step + 1 < TOTAL_STEPS && spec.lead[step + 1] == 0) 1.75 else 0.92
                val noteSamples = (samplesPerStep * noteSteps).toInt()
                var phase = 0.0
                for (i in 0 until noteSamples) {
                    val idx = stepStart + i
                    if (idx >= totalSamples) break
                    val u = i.toDouble() / noteSamples
                    val env = adsr(u, 0.035, 0.35)
                    phase += freq / SAMPLE_RATE
                    val wave = spec.leadMix * pulseWave(phase, spec.leadDuty) + (1.0 - spec.leadMix) * triangleWave(phase)
                    mix[idx] += (wave * env * 0.25).toFloat()
                }
            }

            // Octave bassline
            if (stepInBar % 2 == 0) {
                val root = spec.bassRoots[bar]
                val bassMidi = if (stepInBar % 4 == 2) root + 12 else root
                val freq = midiToFreq(bassMidi)
                val bassSamples = (samplesPerStep * 1.75).toInt()
                var phase = 0.0
                for (i in 0 until bassSamples) {
                    val idx = stepStart + i
                    if (idx >= totalSamples) break
                    val u = i.toDouble() / bassSamples
                    val env = adsr(u, 0.03, 0.45)
                    phase += freq / SAMPLE_RATE
                    val wave = spec.bassSawMix * sawWave(phase) + (1.0 - spec.bassSawMix) * triangleWave(phase)
                    mix[idx] += (wave * env * 0.28).toFloat()
                }
            }

            // Shimmering 16th-note chord arpeggio
            val chord = spec.chords[bar]
            val arpMidi = chord[stepInBar % chord.size]
            val arpFreq = midiToFreq(arpMidi)
            val arpSamples = (samplesPerStep * 0.85).toInt()
            var arpPhase = 0.0
            for (i in 0 until arpSamples) {
                val idx = stepStart + i
                if (idx >= totalSamples) break
                val u = i.toDouble() / arpSamples
                val env = adsr(u, 0.04, 0.55)
                arpPhase += arpFreq / SAMPLE_RATE
                mix[idx] += (pulseWave(arpPhase, 0.125) * env * 0.085).toFloat()
            }

            // Kick drum (single or double-kick for industrial/boss tracks)
            val isKick = if (spec.doubleKick) {
                stepInBar == 0 || stepInBar == 4 || stepInBar == 8 || stepInBar == 12 || stepInBar == 14
            } else {
                stepInBar == 0 || stepInBar == 8
            }
            if (isKick) {
                val kickSamples = (SAMPLE_RATE * 0.085).toInt()
                var phase = 0.0
                for (i in 0 until kickSamples) {
                    val idx = stepStart + i
                    if (idx >= totalSamples) break
                    val u = i.toDouble() / kickSamples
                    val freq = 140.0 * (45.0 / 140.0).pow(u)
                    phase += freq / SAMPLE_RATE
                    mix[idx] += (sin(2.0 * PI * phase) * (1.0 - u).pow(2.0) * 0.27).toFloat()
                }
            } else if (stepInBar % 4 == 2) {
                val hatSamples = (SAMPLE_RATE * 0.030).toInt()
                for (i in 0 until hatSamples) {
                    val idx = stepStart + i
                    if (idx >= totalSamples) break
                    noiseState = noiseState xor (noiseState shl 13)
                    noiseState = noiseState xor (noiseState ushr 17)
                    noiseState = noiseState xor (noiseState shl 5)
                    val white = (noiseState and 0xFFFF) / 32768.0 - 1.0
                    val u = i.toDouble() / hatSamples
                    mix[idx] += (white * (1.0 - u).pow(2.4) * 0.075).toFloat()
                }
            }
        }

        // Seamless edge fade (8 ms) for click-free loop wrap
        val edgeSamples = (SAMPLE_RATE * 0.008).toInt().coerceAtMost(totalSamples / 4)
        for (i in 0 until edgeSamples) {
            val g = i.toFloat() / edgeSamples
            mix[i] *= g
            mix[totalSamples - 1 - i] *= g
        }

        val pcm = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val shaped = tanh(mix[i].toDouble() * 1.15) * 0.72
            pcm[i] = (shaped * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return pcm
    }

    private fun midiToFreq(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)
    private fun pulseWave(phase: Double, duty: Double): Double = if (phase - floor(phase) < duty) 1.0 else -1.0
    private fun triangleWave(phase: Double): Double {
        val p = phase - floor(phase)
        return if (p < 0.5) 4.0 * p - 1.0 else 3.0 - 4.0 * p
    }
    private fun sawWave(phase: Double): Double = 2.0 * (phase - floor(phase)) - 1.0
    private fun adsr(u: Double, attack: Double, release: Double): Double = when {
        u < attack -> u / attack
        u > 1.0 - release -> ((1.0 - u) / release).coerceAtLeast(0.0)
        else -> 1.0
    }
}
