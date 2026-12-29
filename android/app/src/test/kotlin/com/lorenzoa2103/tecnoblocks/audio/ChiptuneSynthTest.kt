package com.lorenzoa2103.tecnoblocks.audio

import kotlin.math.abs
import org.junit.Assert.assertTrue
import org.junit.Test

class ChiptuneSynthTest {
    @Test
    fun generateBgmLoopPcm_hasExpectedDurationDynamicRangeAndSeamlessEdges() {
        val pcm = ChiptuneSynth.generateBgmLoopPcm()

        // 8 bars @ 132 BPM = ~14.54s at 16kHz -> ~232,000 samples (under 600KB static buffer ceiling)
        assertTrue("PCM loop unexpectedly short: ${pcm.size}", pcm.size in 200_000..260_000)

        var maxAbs = 0
        for (sample in pcm) {
            val v = abs(sample.toInt())
            if (v > maxAbs) maxAbs = v
        }

        // Audible signal without hard clipping
        assertTrue("BGM appears silent (peak=$maxAbs)", maxAbs > 5000)
        assertTrue("BGM exceeds safe headroom (peak=$maxAbs)", maxAbs < 26000)

        // Seamless edge fade prevents clicks at loop wrap
        assertTrue("Loop start should be near zero", abs(pcm.first().toInt()) < 50)
        assertTrue("Loop end should be near zero", abs(pcm.last().toInt()) < 50)
    }
}
