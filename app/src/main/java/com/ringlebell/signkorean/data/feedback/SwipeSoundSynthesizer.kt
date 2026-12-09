package com.ringlebell.signkorean.data.feedback

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.sin
import kotlin.random.Random

/** PCM port of the Web Audio `sfx()` implementation in the HTML prototype. */
internal class SwipeSoundSynthesizer {
    fun synthesize(known: Boolean, sampleRate: Int = DEFAULT_SAMPLE_RATE, random: Random = Random.Default): ShortArray {
        require(sampleRate > 0)
        val notes = if (known) {
            listOf(
                Note(1_047.0, .1, .14, Wave.SQUARE, .055),
                Note(523.5, .1, .14, Wave.TRIANGLE, .09),
                Note(1_319.0, .17, .14, Wave.SQUARE, .055),
                Note(659.5, .17, .14, Wave.TRIANGLE, .09),
                Note(1_568.0, .24, .14, Wave.SQUARE, .055),
                Note(784.0, .24, .14, Wave.TRIANGLE, .09),
                Note(2_093.0, .31, .4, Wave.SQUARE, .055),
                Note(1_046.5, .31, .4, Wave.TRIANGLE, .09),
            )
        } else {
            listOf(
                Note(233.0, .1, .17, Wave.SAWTOOTH, .085, 160.0),
                Note(175.0, .26, .34, Wave.SAWTOOTH, .085, 105.0),
                Note(88.0, .26, .34, Wave.SQUARE, .05),
            )
        }
        val duration = maxOf(NOISE_DURATION, notes.maxOf { it.start + it.duration + TONE_TAIL })
        val frameCount = (duration * sampleRate).toInt()
        val mix = DoubleArray(frameCount)
        addWhoosh(mix, sampleRate, known, random)
        notes.forEach { addTone(mix, sampleRate, it) }
        return ShortArray(frameCount) { index ->
            (mix[index].coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun addWhoosh(output: DoubleArray, sampleRate: Int, known: Boolean, random: Random) {
        val frames = (NOISE_DURATION * sampleRate).toInt()
        val startFrequency = if (known) 500.0 else 1_800.0
        val endFrequency = if (known) 2_800.0 else 400.0
        val q = .9
        var x1 = 0.0
        var x2 = 0.0
        var y1 = 0.0
        var y2 = 0.0
        for (index in 0 until frames) {
            val time = index.toDouble() / sampleRate
            val progress = (time / .2).coerceIn(0.0, 1.0)
            val frequency = startFrequency * exp(ln(endFrequency / startFrequency) * progress)
            val omega = 2.0 * PI * frequency / sampleRate
            val alpha = sin(omega) / (2.0 * q)
            val scale = 1.0 / (1.0 + alpha)
            val b0 = alpha * scale
            val b2 = -alpha * scale
            val a1 = -2.0 * kotlin.math.cos(omega) * scale
            val a2 = (1.0 - alpha) * scale
            val white = (random.nextDouble() * 2.0 - 1.0) * (1.0 - index.toDouble() / frames)
            val filtered = b0 * white + b2 * x2 - a1 * y1 - a2 * y2
            x2 = x1
            x1 = white
            y2 = y1
            y1 = filtered
            output[index] += filtered * WHOOSH_GAIN
        }
    }

    private fun addTone(output: DoubleArray, sampleRate: Int, note: Note) {
        val firstFrame = (note.start * sampleRate).toInt()
        val endFrame = minOf(output.size, ((note.start + note.duration + TONE_TAIL) * sampleRate).toInt())
        val rampRatio = note.endFrequency?.div(note.frequency)
        val phaseDuration = note.duration
        for (frame in firstFrame until endFrame) {
            val elapsed = frame.toDouble() / sampleRate - note.start
            if (elapsed < 0.0 || elapsed >= note.duration) continue
            val phaseCycles = if (rampRatio == null) {
                elapsed * note.frequency
            } else {
                note.frequency * phaseDuration / ln(rampRatio) *
                    (exp(ln(rampRatio) * elapsed / phaseDuration) - 1.0)
            }
            val envelope = if (elapsed < ATTACK) {
                MIN_GAIN * exp(ln(note.volume / MIN_GAIN) * elapsed / ATTACK)
            } else {
                note.volume * exp(ln(MIN_GAIN / note.volume) * (elapsed - ATTACK) / (note.duration - ATTACK))
            }
            val frequency = rampRatio?.let { note.frequency * exp(ln(it) * elapsed / phaseDuration) } ?: note.frequency
            output[frame] += wave(note.wave, phaseCycles, frequency, sampleRate) * envelope
        }
    }

    private fun wave(wave: Wave, cycles: Double, frequency: Double, sampleRate: Int): Double {
        val phase = cycles - floor(cycles)
        val maxHarmonic = minOf(MAX_HARMONICS, (sampleRate / 2.0 / frequency).toInt().coerceAtLeast(1))
        return when (wave) {
            Wave.SQUARE -> {
                var value = 0.0
                var harmonic = 1
                while (harmonic <= maxHarmonic) {
                    value += sin(2.0 * PI * harmonic * phase) / harmonic
                    harmonic += 2
                }
                value * (4.0 / PI)
            }
            Wave.TRIANGLE -> {
                var value = 0.0
                var harmonic = 1
                var sign = 1.0
                while (harmonic <= maxHarmonic) {
                    value += sign * sin(2.0 * PI * harmonic * phase) / (harmonic * harmonic)
                    sign = -sign
                    harmonic += 2
                }
                value * (8.0 / (PI * PI))
            }
            Wave.SAWTOOTH -> {
                var value = 0.0
                for (harmonic in 1..maxHarmonic) {
                    value -= sin(2.0 * PI * harmonic * phase) / harmonic
                }
                value * (2.0 / PI)
            }
        }
    }

    private data class Note(
        val frequency: Double,
        val start: Double,
        val duration: Double,
        val wave: Wave,
        val volume: Double,
        val endFrequency: Double? = null,
    )

    private enum class Wave { SQUARE, TRIANGLE, SAWTOOTH }

    private companion object {
        const val DEFAULT_SAMPLE_RATE = 48_000
        const val MAX_HARMONICS = 48
        const val NOISE_DURATION = .22
        const val WHOOSH_GAIN = .16
        const val TONE_TAIL = .03
        const val ATTACK = .012
        const val MIN_GAIN = .0001
    }
}
