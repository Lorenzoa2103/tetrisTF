package com.lorenzoa2103.tecnoblocks.advanced.audio

import com.lorenzoa2103.tecnoblocks.advanced.model.MusicTrackId
import kotlin.math.abs
import org.junit.Assert.assertTrue
import org.junit.Test

class MultiTrackSynthTest {
    @Test
    fun allFiveTracks_generateValidNonClippingGaplessPcm() {
        for (track in MusicTrackId.entries) {
            val pcm = MultiTrackSynth.generateTrackPcm(track)
            assertTrue("${track.name} too short: ${pcm.size}", pcm.size in 180_000..270_000)

            var maxAbs = 0
            for (s in pcm) {
                val v = abs(s.toInt())
                if (v > maxAbs) maxAbs = v
            }
            assertTrue("${track.name} appears silent ($maxAbs)", maxAbs > 4500)
            assertTrue("${track.name} clips headroom ($maxAbs)", maxAbs < 26500)
            assertTrue("${track.name} start not zeroed", abs(pcm.first().toInt()) < 60)
            assertTrue("${track.name} end not zeroed", abs(pcm.last().toInt()) < 60)
        }
    }
}
