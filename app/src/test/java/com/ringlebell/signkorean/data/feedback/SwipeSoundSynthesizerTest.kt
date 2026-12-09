package com.ringlebell.signkorean.data.feedback

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SwipeSoundSynthesizerTest {
    private val synthesizer = SwipeSoundSynthesizer()

    @Test
    fun knownSoundHasHtmlArpeggioDurationAndRepeatableNoiseForTheSameSeed() {
        val first = synthesizer.synthesize(known = true, random = Random(17))
        val second = synthesizer.synthesize(known = true, random = Random(17))

        assertEquals(35_520, first.size) // Last HTML note ends at 0.71 s plus 30 ms tail.
        assertTrue(first.any { it != 0.toShort() })
        assertTrue(first.contentEquals(second))
    }

    @Test
    fun missSoundHasHtmlBuzzerDurationAndDiffersFromKnownSound() {
        val miss = synthesizer.synthesize(known = false, random = Random(17))
        val known = synthesizer.synthesize(known = true, random = Random(17))

        assertEquals(30_240, miss.size) // Last HTML buzzer ends at 0.60 s plus 30 ms tail.
        assertTrue(miss.any { it != 0.toShort() })
        assertFalse(miss.contentEquals(known.copyOf(miss.size)))
    }
}
