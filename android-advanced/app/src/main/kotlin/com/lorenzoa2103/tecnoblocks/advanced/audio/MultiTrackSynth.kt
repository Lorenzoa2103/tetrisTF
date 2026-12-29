package com.lorenzoa2103.tecnoblocks.advanced.audio

import com.lorenzoa2103.tecnoblocks.advanced.model.MusicTrackId
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh

/**
 * Pure Kotlin multi-section procedural synthesizer generating 5 full-length,
 * 100% original copyright-free 32-bar loops (~48-62s each @ 16 kHz mono):
 *
 *  - Bars  0..3  (INTRO):       Warm low pulse & sparse atmospheric arp
 *  - Bars  4..11 (CHILL VERSE): Relaxed lower-register groove, soft chords, gentle rimshot
 *  - Bars 12..15 (BUILD-UP):    Ascending tension, accelerating snare/hat roll, brighter lead
 *  - Bars 16..23 (ACTION DROP): Full-energy high-octave lead + counter-melody + driving drums
 *  - Bars 24..31 (BRIDGE):      Half-time airy breakdown leading smoothly back to Intro
 */
object MultiTrackSynth {
    const val SAMPLE_RATE = 16000
    const val TOTAL_BARS = 32
    const val STEPS_PER_BAR = 16
    const val TOTAL_STEPS = TOTAL_BARS * STEPS_PER_BAR // 512 sixteenth-note steps

    private data class TrackSpec(
        val bpm: Double,
        val chordRoots: IntArray,         // 8-bar progression recycled with variation per section
        val chordIntervals: Array<IntArray>,
        val motifChill: IntArray,         // 4-bar mellow low/mid melody (64 steps)
        val motifDrop: IntArray,          // 4-bar energetic high melody (64 steps)
        val counterDrop: IntArray,        // 4-bar harmonizing counter-melody (64 steps)
        val bridgeNotes: IntArray,        // 4-bar sustained atmospheric notes (64 steps)
        val leadDuty: Double,
        val bassSawMix: Double,
        val doubleKick: Boolean,
        val noiseSeed: Int,
    )

    private fun specFor(trackId: MusicTrackId): TrackSpec = when (trackId) {
        MusicTrackId.LINE_SHIFT_132 -> TrackSpec(
            bpm = 132.0,
            chordRoots = intArrayOf(45, 41, 48, 43, 45, 41, 50, 40), // Am F C G | Am F Dm E
            chordIntervals = arrayOf(
                intArrayOf(0, 3, 7), intArrayOf(0, 4, 7), intArrayOf(0, 4, 7), intArrayOf(0, 4, 7),
                intArrayOf(0, 3, 7), intArrayOf(0, 4, 7), intArrayOf(0, 3, 7), intArrayOf(0, 4, 7),
            ),
            motifChill = intArrayOf(
                69, 0, 0, 0, 72, 0, 0, 69, 64, 0, 0, 0, 67, 0, 64, 0,
                65, 0, 0, 0, 69, 0, 0, 65, 60, 0, 0, 0, 64, 0, 0, 0,
                67, 0, 0, 0, 72, 0, 0, 71, 67, 0, 0, 0, 64, 0, 67, 0,
                67, 0, 0, 69, 67, 0, 62, 0, 64, 0, 0, 0, 0, 0, 0, 0,
            ),
            motifDrop = intArrayOf(
                81, 0, 84, 0, 88, 0, 86, 84, 81, 0, 76, 0, 81, 84, 86, 0,
                89, 0, 88, 0, 84, 0, 81, 0, 84, 0, 86, 84, 81, 0, 76, 0,
                84, 0, 88, 0, 91, 0, 88, 86, 84, 0, 79, 0, 84, 86, 88, 0,
                86, 0, 83, 0, 79, 0, 83, 86, 91, 0, 88, 0, 86, 0, 83, 0,
            ),
            counterDrop = intArrayOf(
                72, 0, 0, 76, 0, 72, 0, 0, 72, 0, 0, 69, 0, 72, 0, 0,
                77, 0, 0, 72, 0, 77, 0, 0, 76, 0, 0, 72, 0, 69, 0, 0,
                76, 0, 0, 79, 0, 76, 0, 0, 79, 0, 0, 76, 0, 72, 0, 0,
                74, 0, 0, 79, 0, 74, 0, 0, 79, 0, 0, 74, 0, 71, 0, 0,
            ),
            bridgeNotes = intArrayOf(
                76, 0, 0, 0, 0, 0, 0, 0, 72, 0, 0, 0, 0, 0, 0, 0,
                77, 0, 0, 0, 0, 0, 0, 0, 72, 0, 0, 0, 0, 0, 0, 0,
                79, 0, 0, 0, 0, 0, 0, 0, 76, 0, 0, 0, 0, 0, 0, 0,
                74, 0, 0, 0, 71, 0, 0, 0, 76, 0, 0, 0, 0, 0, 0, 0,
            ),
            leadDuty = 0.25, bassSawMix = 0.18, doubleKick = false, noiseSeed = 0x51A3C7D9,
        )

        MusicTrackId.VIVAJET_SYNTH_124 -> TrackSpec(
            bpm = 124.0,
            chordRoots = intArrayOf(42, 38, 45, 40, 42, 38, 45, 40), // F#m D A E
            chordIntervals = arrayOf(
                intArrayOf(0, 3, 7), intArrayOf(0, 4, 7), intArrayOf(0, 4, 7), intArrayOf(0, 4, 7),
                intArrayOf(0, 3, 7), intArrayOf(0, 4, 7), intArrayOf(0, 4, 7), intArrayOf(0, 4, 7),
            ),
            motifChill = intArrayOf(
                66, 0, 0, 69, 0, 0, 73, 0, 71, 0, 0, 0, 69, 0, 0, 0,
                62, 0, 0, 66, 0, 0, 69, 0, 73, 0, 0, 0, 69, 0, 0, 0,
                69, 0, 0, 73, 0, 0, 76, 0, 74, 0, 0, 0, 73, 0, 0, 0,
                64, 0, 0, 68, 0, 0, 71, 0, 73, 0, 0, 0, 68, 0, 0, 0,
            ),
            motifDrop = intArrayOf(
                78, 0, 81, 0, 85, 0, 88, 0, 86, 0, 85, 0, 81, 0, 78, 0,
                74, 0, 78, 0, 81, 0, 86, 0, 85, 0, 81, 0, 78, 0, 74, 0,
                81, 0, 85, 0, 88, 0, 93, 0, 90, 0, 88, 0, 85, 0, 81, 0,
                76, 0, 80, 0, 83, 0, 88, 0, 85, 0, 83, 0, 80, 0, 76, 0,
            ),
            counterDrop = intArrayOf(
                69, 0, 0, 73, 0, 69, 0, 0, 73, 0, 0, 69, 0, 66, 0, 0,
                69, 0, 0, 74, 0, 69, 0, 0, 74, 0, 0, 69, 0, 66, 0, 0,
                73, 0, 0, 76, 0, 73, 0, 0, 76, 0, 0, 73, 0, 69, 0, 0,
                71, 0, 0, 76, 0, 71, 0, 0, 76, 0, 0, 71, 0, 68, 0, 0,
            ),
            bridgeNotes = intArrayOf(
                73, 0, 0, 0, 0, 0, 0, 0, 69, 0, 0, 0, 0, 0, 0, 0,
                74, 0, 0, 0, 0, 0, 0, 0, 69, 0, 0, 0, 0, 0, 0, 0,
                76, 0, 0, 0, 0, 0, 0, 0, 73, 0, 0, 0, 0, 0, 0, 0,
                71, 0, 0, 0, 68, 0, 0, 0, 73, 0, 0, 0, 0, 0, 0, 0,
            ),
            leadDuty = 0.50, bassSawMix = 0.48, doubleKick = false, noiseSeed = 0x2F41B873,
        )

        MusicTrackId.AGV_PULSE_138 -> TrackSpec(
            bpm = 138.0,
            chordRoots = intArrayOf(38, 36, 46, 45, 38, 36, 46, 45), // Dm C Bb A
            chordIntervals = arrayOf(
                intArrayOf(0, 3, 7), intArrayOf(0, 4, 7), intArrayOf(0, 4, 7), intArrayOf(0, 4, 7),
                intArrayOf(0, 3, 7), intArrayOf(0, 4, 7), intArrayOf(0, 4, 7), intArrayOf(0, 4, 7),
            ),
            motifChill = intArrayOf(
                62, 0, 0, 65, 0, 0, 69, 0, 67, 0, 65, 0, 62, 0, 0, 0,
                60, 0, 0, 64, 0, 0, 67, 0, 64, 0, 62, 0, 60, 0, 0, 0,
                58, 0, 0, 62, 0, 0, 65, 0, 64, 0, 62, 0, 58, 0, 0, 0,
                61, 0, 0, 64, 0, 0, 69, 0, 67, 0, 64, 0, 61, 0, 0, 0,
            ),
            motifDrop = intArrayOf(
                86, 0, 86, 89, 0, 93, 0, 91, 89, 0, 86, 0, 82, 0, 86, 0,
                84, 0, 84, 88, 0, 91, 0, 88, 86, 0, 84, 0, 79, 0, 84, 0,
                82, 0, 82, 86, 0, 89, 0, 86, 84, 0, 82, 0, 81, 0, 82, 0,
                81, 0, 84, 0, 88, 0, 91, 0, 88, 0, 85, 0, 81, 0, 77, 0,
            ),
            counterDrop = intArrayOf(
                69, 0, 74, 0, 69, 0, 74, 0, 69, 0, 74, 0, 69, 0, 74, 0,
                67, 0, 72, 0, 67, 0, 72, 0, 67, 0, 72, 0, 67, 0, 72, 0,
                65, 0, 70, 0, 65, 0, 70, 0, 65, 0, 70, 0, 65, 0, 70, 0,
                64, 0, 69, 0, 64, 0, 69, 0, 69, 0, 73, 0, 69, 0, 0, 0,
            ),
            bridgeNotes = intArrayOf(
                74, 0, 0, 0, 0, 0, 0, 0, 70, 0, 0, 0, 0, 0, 0, 0,
                72, 0, 0, 0, 0, 0, 0, 0, 67, 0, 0, 0, 0, 0, 0, 0,
                70, 0, 0, 0, 0, 0, 0, 0, 65, 0, 0, 0, 0, 0, 0, 0,
                69, 0, 0, 0, 73, 0, 0, 0, 76, 0, 0, 0, 0, 0, 0, 0,
            ),
            leadDuty = 0.125, bassSawMix = 0.56, doubleKick = false, noiseSeed = 0x7712A93D,
        )

        MusicTrackId.HEAVY_PRESS_144 -> TrackSpec(
            bpm = 144.0,
            chordRoots = intArrayOf(40, 41, 43, 41, 40, 41, 43, 40), // E Phrygian
            chordIntervals = arrayOf(
                intArrayOf(0, 3, 7), intArrayOf(0, 4, 7), intArrayOf(0, 4, 7), intArrayOf(0, 4, 7),
                intArrayOf(0, 3, 7), intArrayOf(0, 4, 7), intArrayOf(0, 4, 7), intArrayOf(0, 4, 7),
            ),
            motifChill = intArrayOf(
                64, 0, 0, 65, 0, 0, 64, 0, 67, 0, 0, 0, 64, 0, 0, 0,
                65, 0, 0, 69, 0, 0, 67, 0, 65, 0, 0, 0, 64, 0, 0, 0,
                67, 0, 0, 71, 0, 0, 69, 0, 67, 0, 0, 0, 65, 0, 0, 0,
                64, 0, 0, 65, 0, 0, 68, 0, 64, 0, 0, 0, 0, 0, 0, 0,
            ),
            motifDrop = intArrayOf(
                76, 76, 0, 77, 76, 0, 79, 0, 76, 0, 83, 0, 81, 79, 77, 0,
                76, 76, 0, 77, 76, 0, 84, 0, 83, 0, 81, 0, 79, 0, 77, 0,
                79, 79, 0, 81, 79, 0, 83, 0, 86, 0, 84, 0, 83, 0, 79, 0,
                77, 0, 81, 0, 84, 0, 88, 0, 86, 0, 83, 0, 80, 0, 76, 0,
            ),
            counterDrop = intArrayOf(
                64, 0, 68, 0, 64, 0, 71, 0, 64, 0, 68, 0, 64, 0, 71, 0,
                65, 0, 69, 0, 65, 0, 72, 0, 65, 0, 69, 0, 65, 0, 72, 0,
                67, 0, 71, 0, 67, 0, 74, 0, 67, 0, 71, 0, 67, 0, 74, 0,
                64, 0, 68, 0, 71, 0, 68, 0, 64, 0, 68, 0, 71, 0, 0, 0,
            ),
            bridgeNotes = intArrayOf(
                71, 0, 0, 0, 0, 0, 0, 0, 64, 0, 0, 0, 0, 0, 0, 0,
                72, 0, 0, 0, 0, 0, 0, 0, 65, 0, 0, 0, 0, 0, 0, 0,
                74, 0, 0, 0, 0, 0, 0, 0, 67, 0, 0, 0, 0, 0, 0, 0,
                68, 0, 0, 0, 71, 0, 0, 0, 76, 0, 0, 0, 0, 0, 0, 0,
            ),
            leadDuty = 0.30, bassSawMix = 0.72, doubleKick = true, noiseSeed = 0x19C4E22B,
        )

        MusicTrackId.FURNACE_ANTHEM_152 -> TrackSpec(
            bpm = 152.0,
            chordRoots = intArrayOf(36, 43, 44, 43, 36, 41, 38, 43), // C harmonic minor boss anthem
            chordIntervals = arrayOf(
                intArrayOf(0, 3, 7), intArrayOf(0, 4, 7), intArrayOf(0, 4, 7), intArrayOf(0, 4, 7),
                intArrayOf(0, 3, 7), intArrayOf(0, 3, 7), intArrayOf(0, 3, 6), intArrayOf(0, 4, 7),
            ),
            motifChill = intArrayOf(
                60, 0, 0, 63, 0, 0, 67, 0, 68, 0, 0, 0, 67, 0, 0, 0,
                62, 0, 0, 67, 0, 0, 71, 0, 67, 0, 0, 0, 62, 0, 0, 0,
                63, 0, 0, 68, 0, 0, 72, 0, 68, 0, 0, 0, 63, 0, 0, 0,
                62, 0, 0, 67, 0, 0, 71, 0, 74, 0, 0, 0, 71, 0, 0, 0,
            ),
            motifDrop = intArrayOf(
                84, 0, 87, 0, 91, 0, 92, 91, 87, 0, 84, 0, 91, 0, 96, 0,
                95, 0, 91, 0, 86, 0, 91, 0, 95, 0, 92, 0, 91, 0, 86, 0,
                92, 0, 91, 0, 87, 0, 84, 0, 89, 0, 92, 0, 96, 0, 92, 0,
                91, 0, 86, 0, 83, 0, 86, 0, 91, 0, 95, 0, 98, 0, 95, 0,
            ),
            counterDrop = intArrayOf(
                72, 0, 75, 0, 79, 0, 75, 0, 72, 0, 75, 0, 79, 0, 75, 0,
                74, 0, 79, 0, 83, 0, 79, 0, 74, 0, 79, 0, 83, 0, 79, 0,
                75, 0, 80, 0, 84, 0, 80, 0, 72, 0, 77, 0, 80, 0, 77, 0,
                74, 0, 79, 0, 83, 0, 79, 0, 74, 0, 79, 0, 83, 0, 0, 0,
            ),
            bridgeNotes = intArrayOf(
                72, 0, 0, 0, 0, 0, 0, 0, 75, 0, 0, 0, 0, 0, 0, 0,
                74, 0, 0, 0, 0, 0, 0, 0, 79, 0, 0, 0, 0, 0, 0, 0,
                80, 0, 0, 0, 0, 0, 0, 0, 75, 0, 0, 0, 0, 0, 0, 0,
                74, 0, 0, 0, 71, 0, 0, 0, 79, 0, 0, 0, 0, 0, 0, 0,
            ),
            leadDuty = 0.25, bassSawMix = 0.78, doubleKick = true, noiseSeed = 0x6D04F5B1,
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
            val bar = step / STEPS_PER_BAR
            val stepInBar = step % STEPS_PER_BAR
            val stepStart = step * samplesPerStep

            // Determine musical movement for genuine structural variety
            val section = when (bar) {
                in 0..3 -> 0   // INTRO (sparse, warm)
                in 4..11 -> 1  // CHILL VERSE (lower register, mellow groove)
                in 12..15 -> 2 // BUILD-UP (rising tension & rolling percussion)
                in 16..23 -> 3 // ACTION DROP (full high-energy lead + counter + heavy drums)
                else -> 4      // BRIDGE / BREAKDOWN (half-time atmospheric)
            }

            val progIdx = bar % 8
            val root = spec.chordRoots[progIdx]
            val chordIntervals = spec.chordIntervals[progIdx]
            val phraseIdx = step % 64

            // 1. LEAD & COUNTER-MELODY
            when (section) {
                1 -> {
                    val m = spec.motifChill[phraseIdx]
                    if (m > 0) {
                        addTone(mix, stepStart, (samplesPerStep * 1.9).toInt(), midiToFreq(m), 0.14, 0.50, usePulse = false, attack = 0.08, release = 0.45)
                    }
                }
                2 -> {
                    val buildLift = (bar - 12) * 2
                    val m = spec.motifChill[phraseIdx]
                    if (m > 0) {
                        addTone(mix, stepStart, (samplesPerStep * 1.1).toInt(), midiToFreq(m + buildLift), 0.18 + (bar - 12) * 0.025, 0.25 + (bar - 12) * 0.05, usePulse = true, attack = 0.03, release = 0.35)
                    }
                }
                3 -> {
                    val lead = spec.motifDrop[phraseIdx]
                    if (lead > 0) {
                        val dur = if (phraseIdx + 1 < 64 && spec.motifDrop[phraseIdx + 1] == 0) 1.65 else 0.92
                        addTone(mix, stepStart, (samplesPerStep * dur).toInt(), midiToFreq(lead), 0.30, spec.leadDuty, usePulse = true, attack = 0.025, release = 0.30)
                    }
                    val counter = spec.counterDrop[phraseIdx]
                    if (counter > 0) {
                        addTone(mix, stepStart, (samplesPerStep * 1.3).toInt(), midiToFreq(counter), 0.13, 0.50, usePulse = false, attack = 0.04, release = 0.40)
                    }
                }
                4 -> {
                    val bNote = spec.bridgeNotes[phraseIdx]
                    if (bNote > 0) {
                        addTone(mix, stepStart, (samplesPerStep * 7.2).toInt(), midiToFreq(bNote), 0.17, 0.50, usePulse = false, attack = 0.14, release = 0.55)
                    }
                }
            }

            // 2. BASSLINE (evolves from slow root pulse -> chill bounce -> driving octave saw)
            when (section) {
                0 -> if (stepInBar == 0) {
                    addBass(mix, stepStart, samplesPerStep * 10, midiToFreq(root), 0.16, sawMix = 0.0)
                }
                1 -> if (stepInBar == 0 || stepInBar == 6 || stepInBar == 10) {
                    addBass(mix, stepStart, (samplesPerStep * 3.0).toInt(), midiToFreq(root), 0.20, sawMix = 0.08)
                }
                2 -> if (stepInBar % 2 == 0) {
                    addBass(mix, stepStart, (samplesPerStep * 1.4).toInt(), midiToFreq(root + (if (bar >= 14) 12 else 0)), 0.22 + (bar - 12) * 0.02, sawMix = spec.bassSawMix * 0.7)
                }
                3 -> if (stepInBar % 2 == 0) {
                    val bMidi = if (stepInBar % 4 == 2) root + 12 else root
                    addBass(mix, stepStart, (samplesPerStep * 1.65).toInt(), midiToFreq(bMidi), 0.34, sawMix = spec.bassSawMix)
                }
                4 -> if (stepInBar == 0 || stepInBar == 8) {
                    addBass(mix, stepStart, samplesPerStep * 6, midiToFreq(root), 0.19, sawMix = 0.05)
                }
            }

            // 3. CHORD ARPEGGIO / PAD
            val playArp = when (section) {
                0 -> stepInBar % 4 == 0
                1 -> stepInBar % 2 == 0
                2 -> true
                3 -> true
                else -> stepInBar % 4 == 0
            }
            if (playArp) {
                val interval = chordIntervals[stepInBar % chordIntervals.size]
                val octaveShift = if (section == 3) 24 else 12
                val amp = when (section) {
                    0 -> 0.06
                    1 -> 0.055
                    2 -> 0.085
                    3 -> 0.105
                    else -> 0.065
                }
                addTone(mix, stepStart, (samplesPerStep * (if (section == 3) 0.85 else 1.8)).toInt(), midiToFreq(root + octaveShift + interval), amp, 0.125, usePulse = section >= 2, attack = 0.04, release = 0.55)
            }

            // 4. PERCUSSION (sparse in intro/bridge, gentle in chill, rolling in build, full punch in drop!)
            val hitKick = when (section) {
                0 -> false
                1 -> stepInBar == 0 || stepInBar == 10
                2 -> stepInBar % 4 == 0
                3 -> if (spec.doubleKick) {
                    stepInBar == 0 || stepInBar == 4 || stepInBar == 8 || stepInBar == 12 || stepInBar == 14
                } else {
                    stepInBar == 0 || stepInBar == 8 || stepInBar == 14
                }
                else -> stepInBar == 0
            }
            if (hitKick) {
                val kAmp = when (section) {
                    3 -> 0.34
                    2 -> 0.25
                    else -> 0.18
                }
                addKick(mix, stepStart, kAmp)
            }

            val hitSnare = when (section) {
                1 -> stepInBar == 8 // gentle half-time rim/snare
                2 -> (bar < 14 && stepInBar % 4 == 2) || (bar >= 14 && stepInBar % 2 == 0) || (bar == 15 && stepInBar >= 8)
                3 -> stepInBar == 4 || stepInBar == 12
                else -> false
            }
            if (hitSnare) {
                val sAmp = if (section == 3) 0.20 else if (section == 2) 0.14 else 0.08
                noiseState = addNoiseHit(mix, stepStart, if (section == 3) 0.065 else 0.04, sAmp, noiseState)
            }

            val hitHat = when (section) {
                1 -> stepInBar % 4 == 2
                2 -> stepInBar % 2 == 0
                3 -> stepInBar % 2 == 1 || stepInBar % 4 == 2
                4 -> stepInBar == 8
                else -> false
            }
            if (hitHat) {
                noiseState = addNoiseHit(mix, stepStart, 0.025, if (section == 3) 0.095 else 0.055, noiseState)
            }
        }

        // Seamless 12 ms edge fade for guaranteed click-free wrap
        val edge = (SAMPLE_RATE * 0.012).toInt().coerceAtMost(totalSamples / 4)
        for (i in 0 until edge) {
            val g = i.toFloat() / edge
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

    /**
     * Computes RMS energy of a bar range [barStart, barEnd) for verifying dynamic arrangement.
     */
    fun sectionRms(pcm: ShortArray, barStart: Int, barEnd: Int): Double {
        val startIdx = (pcm.size.toLong() * barStart / TOTAL_BARS).toInt().coerceIn(0, pcm.size)
        val endIdx = (pcm.size.toLong() * barEnd / TOTAL_BARS).toInt().coerceIn(startIdx + 1, pcm.size)
        var sumSq = 0.0
        for (i in startIdx until endIdx) {
            val v = pcm[i].toDouble() / Short.MAX_VALUE
            sumSq += v * v
        }
        return sqrt(sumSq / (endIdx - startIdx))
    }

    private fun addTone(
        mix: FloatArray, start: Int, count: Int, freq: Double, amp: Double,
        duty: Double, usePulse: Boolean, attack: Double, release: Double,
    ) {
        var phase = 0.0
        for (i in 0 until count) {
            val idx = start + i
            if (idx >= mix.size) break
            val u = i.toDouble() / count
            val env = adsr(u, attack, release)
            phase += freq / SAMPLE_RATE
            val w = if (usePulse) 0.65 * pulseWave(phase, duty) + 0.35 * triangleWave(phase)
            else 0.72 * triangleWave(phase) + 0.28 * sin(2.0 * PI * phase)
            mix[idx] += (w * env * amp).toFloat()
        }
    }

    private fun addBass(mix: FloatArray, start: Int, count: Int, freq: Double, amp: Double, sawMix: Double) {
        var phase = 0.0
        for (i in 0 until count) {
            val idx = start + i
            if (idx >= mix.size) break
            val u = i.toDouble() / count
            val env = adsr(u, 0.03, 0.45)
            phase += freq / SAMPLE_RATE
            val w = sawMix * sawWave(phase) + (1.0 - sawMix) * triangleWave(phase)
            mix[idx] += (w * env * amp).toFloat()
        }
    }

    private fun addKick(mix: FloatArray, start: Int, amp: Double) {
        val len = (SAMPLE_RATE * 0.09).toInt()
        var phase = 0.0
        for (i in 0 until len) {
            val idx = start + i
            if (idx >= mix.size) break
            val u = i.toDouble() / len
            val freq = 145.0 * (44.0 / 145.0).pow(u)
            phase += freq / SAMPLE_RATE
            mix[idx] += (sin(2.0 * PI * phase) * (1.0 - u).pow(2.0) * amp).toFloat()
        }
    }

    private fun addNoiseHit(mix: FloatArray, start: Int, durSec: Double, amp: Double, seed: Int): Int {
        var state = seed
        val len = (SAMPLE_RATE * durSec).toInt()
        for (i in 0 until len) {
            val idx = start + i
            if (idx >= mix.size) break
            state = state xor (state shl 13)
            state = state xor (state ushr 17)
            state = state xor (state shl 5)
            val white = (state and 0xFFFF) / 32768.0 - 1.0
            val u = i.toDouble() / len
            mix[idx] += (white * (1.0 - u).pow(2.3) * amp).toFloat()
        }
        return state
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
