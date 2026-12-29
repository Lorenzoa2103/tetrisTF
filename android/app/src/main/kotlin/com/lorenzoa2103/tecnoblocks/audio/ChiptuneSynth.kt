package com.lorenzoa2103.tecnoblocks.audio

import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Pure Kotlin procedural synthesizer generating a 100% original, copyright-free
 * upbeat industrial-arcade chiptune loop (8 bars @ 132 BPM, A minor progression).
 *
 * Output is 16-bit signed mono PCM at 16 kHz (~465 KB), safely sized for Android's
 * gapless AudioTrack.MODE_STATIC looping across API 24-36.
 */
object ChiptuneSynth {
    const val SAMPLE_RATE = 16000
    const val BPM = 132.0
    const val TOTAL_STEPS = 128 // 8 bars * 16 sixteenth-notes per bar

    private const val STEP_SECONDS = 60.0 / BPM / 4.0

    // MIDI note numbers (0 = rest). Original melody over Am -> F -> C -> G (bars 1-4)
    // and Am -> F -> Dm -> E7/G (bars 5-8), crafted specifically for TecnoBlocks.
    private val LEAD_MIDI = intArrayOf(
        // Bar 1 (Am)
        69, 0, 72, 0, 76, 0, 74, 72, 69, 0, 64, 0, 69, 72, 74, 0,
        // Bar 2 (F)
        77, 0, 76, 0, 72, 0, 69, 0, 72, 0, 74, 72, 69, 0, 0, 0,
        // Bar 3 (C)
        72, 0, 76, 0, 79, 0, 76, 74, 72, 0, 67, 0, 72, 74, 76, 0,
        // Bar 4 (G)
        74, 0, 71, 0, 67, 0, 71, 74, 79, 0, 76, 0, 74, 0, 0, 0,
        // Bar 5 (Am variation)
        81, 0, 79, 76, 72, 0, 76, 0, 74, 0, 72, 0, 69, 0, 72, 0,
        // Bar 6 (F variation)
        77, 0, 76, 74, 72, 0, 69, 0, 65, 0, 69, 72, 74, 0, 72, 0,
        // Bar 7 (Dm)
        74, 0, 77, 0, 81, 0, 77, 76, 74, 0, 69, 0, 74, 76, 77, 0,
        // Bar 8 (E -> G turnaround back to Am)
        76, 0, 71, 0, 76, 0, 79, 0, 76, 0, 74, 0, 71, 0, 0, 0,
    )

    // Bass root per bar (8 bars)
    private val BAR_BASS_ROOT = intArrayOf(
        45, // A2
        41, // F2
        48, // C3
        43, // G2
        45, // A2
        41, // F2
        50, // D3
        40, // E2
    )

    // Arpeggio triad per bar (MIDI notes)
    private val BAR_CHORDS = arrayOf(
        intArrayOf(57, 60, 64), // Am
        intArrayOf(53, 57, 60), // F
        intArrayOf(60, 64, 67), // C
        intArrayOf(55, 59, 62), // G
        intArrayOf(57, 60, 64), // Am
        intArrayOf(53, 57, 60), // F
        intArrayOf(50, 53, 57), // Dm
        intArrayOf(52, 56, 59), // E
    )

    fun generateBgmLoopPcm(): ShortArray {
        val samplesPerStep = (SAMPLE_RATE * STEP_SECONDS).toInt()
        val totalSamples = samplesPerStep * TOTAL_STEPS
        val mix = FloatArray(totalSamples)

        // Deterministic noise state for crisp retro hi-hats
        var noiseState = 0x51A3C7D9

        for (step in 0 until TOTAL_STEPS) {
            val bar = step / 16
            val stepInBar = step % 16
            val stepStart = step * samplesPerStep

            // 1. Lead voice (25% duty pulse + subtle triangle warmth)
            val leadMidi = LEAD_MIDI[step]
            if (leadMidi > 0) {
                val freq = midiToFreq(leadMidi)
                val noteSteps = if (step + 1 < TOTAL_STEPS && LEAD_MIDI[step + 1] == 0) 1.75 else 0.92
                val noteSamples = (samplesPerStep * noteSteps).toInt()
                var phase = 0.0
                for (i in 0 until noteSamples) {
                    val idx = stepStart + i
                    if (idx >= totalSamples) break
                    val u = i.toDouble() / noteSamples
                    val env = adsr(u, attack = 0.04, release = 0.35)
                    phase += freq / SAMPLE_RATE
                    val sample = 0.65 * pulseWave(phase, 0.25) + 0.35 * triangleWave(phase)
                    mix[idx] += (sample * env * 0.26).toFloat()
                }
            }

            // 2. Driving octave bass on eighth notes (even steps)
            if (stepInBar % 2 == 0) {
                val root = BAR_BASS_ROOT[bar]
                val bassMidi = if (stepInBar % 4 == 2) root + 12 else root
                val freq = midiToFreq(bassMidi)
                val bassSamples = (samplesPerStep * 1.75).toInt()
                var phase = 0.0
                for (i in 0 until bassSamples) {
                    val idx = stepStart + i
                    if (idx >= totalSamples) break
                    val u = i.toDouble() / bassSamples
                    val env = adsr(u, attack = 0.03, release = 0.45)
                    phase += freq / SAMPLE_RATE
                    val sample = 0.78 * triangleWave(phase) + 0.22 * sin(2.0 * PI * phase)
                    mix[idx] += (sample * env * 0.30).toFloat()
                }
            }

            // 3. Soft shimmering 16th-note chord arpeggio
            val chord = BAR_CHORDS[bar]
            val arpMidi = chord[stepInBar % chord.size]
            val arpFreq = midiToFreq(arpMidi)
            val arpSamples = (samplesPerStep * 0.85).toInt()
            var arpPhase = 0.0
            for (i in 0 until arpSamples) {
                val idx = stepStart + i
                if (idx >= totalSamples) break
                val u = i.toDouble() / arpSamples
                val env = adsr(u, attack = 0.05, release = 0.55)
                arpPhase += arpFreq / SAMPLE_RATE
                mix[idx] += (pulseWave(arpPhase, 0.125) * env * 0.09).toFloat()
            }

            // 4. Minimal arcade percussion (kick on 0, 8; soft hi-hat on 2, 6, 10, 14)
            if (stepInBar == 0 || stepInBar == 8) {
                val kickSamples = (SAMPLE_RATE * 0.085).toInt()
                var phase = 0.0
                for (i in 0 until kickSamples) {
                    val idx = stepStart + i
                    if (idx >= totalSamples) break
                    val u = i.toDouble() / kickSamples
                    val freq = 135.0 * (46.0 / 135.0).pow(u)
                    phase += freq / SAMPLE_RATE
                    val env = (1.0 - u).pow(2.0)
                    mix[idx] += (sin(2.0 * PI * phase) * env * 0.26).toFloat()
                }
            } else if (stepInBar % 4 == 2) {
                val hatSamples = (SAMPLE_RATE * 0.032).toInt()
                for (i in 0 until hatSamples) {
                    val idx = stepStart + i
                    if (idx >= totalSamples) break
                    noiseState = noiseState xor (noiseState shl 13)
                    noiseState = noiseState xor (noiseState ushr 17)
                    noiseState = noiseState xor (noiseState shl 5)
                    val white = (noiseState and 0xFFFF) / 32768.0 - 1.0
                    val u = i.toDouble() / hatSamples
                    val env = (1.0 - u).pow(2.4)
                    mix[idx] += (white * env * 0.075).toFloat()
                }
            }
        }

        // Smooth edge fade (8 ms) for guaranteed click-free gapless loop wrap
        val edgeSamples = (SAMPLE_RATE * 0.008).toInt().coerceAtMost(totalSamples / 4)
        for (i in 0 until edgeSamples) {
            val gain = i.toFloat() / edgeSamples
            mix[i] *= gain
            mix[totalSamples - 1 - i] *= gain
        }

        // Soft limiter into 16-bit PCM with comfortable headroom (max ~0.72)
        val pcm = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val shaped = tanh(mix[i].toDouble() * 1.15) * 0.72
            pcm[i] = (shaped * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return pcm
    }

    private fun midiToFreq(midi: Int): Double =
        440.0 * 2.0.pow((midi - 69) / 12.0)

    private fun pulseWave(phase: Double, duty: Double): Double {
        val p = phase - floor(phase)
        return if (p < duty) 1.0 else -1.0
    }

    private fun triangleWave(phase: Double): Double {
        val p = phase - floor(phase)
        return if (p < 0.5) 4.0 * p - 1.0 else 3.0 - 4.0 * p
    }

    private fun adsr(u: Double, attack: Double, release: Double): Double = when {
        u < attack -> u / attack
        u > 1.0 - release -> ((1.0 - u) / release).coerceAtLeast(0.0)
        else -> 1.0
    }
}
