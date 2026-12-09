package com.ringlebell.signkorean.data.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import com.ringlebell.signkorean.domain.LearningChoice
import com.ringlebell.signkorean.domain.port.AnswerFeedbackPlayer
import com.ringlebell.signkorean.domain.port.SystemMotionPreference
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidAnswerFeedbackPlayer @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : AnswerFeedbackPlayer {
    private val vibrator = context.getSystemService(Vibrator::class.java)
    private val synthesizer = SwipeSoundSynthesizer()
    private val playbackLock = Any()
    private var activeTrack: AudioTrack? = null
    private var playbackGeneration = 0L

    override fun play(choice: LearningChoice, soundEffectsEnabled: Boolean) {
        if (soundEffectsEnabled) {
            val generation = synchronized(playbackLock) {
                playbackGeneration += 1
                activeTrack?.let { track ->
                    runCatching { track.pause() }
                    runCatching { track.flush() }
                    runCatching { track.stop() }
                    runCatching { track.release() }
                }
                activeTrack = null
                playbackGeneration
            }
            Thread({ playHtmlSwipeSound(choice == LearningChoice.KNOWN, generation) }, "html-swipe-sfx").apply {
                isDaemon = true
                start()
            }
        }
        if (vibrator?.hasVibrator() == true) {
            val pattern = if (choice == LearningChoice.KNOWN) longArrayOf(0, 30) else longArrayOf(0, 50, 40, 50)
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(pattern, -1)
                }
            }
        }
    }

    private fun playHtmlSwipeSound(known: Boolean, generation: Long) {
        val samples = runCatching { synthesizer.synthesize(known) }.getOrNull() ?: return
        val sampleRate = 48_000
        val minBufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        if (minBufferSize <= 0) return
        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .build(),
                )
                .setBufferSizeInBytes(minBufferSize)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }.getOrNull() ?: return

        val isCurrentPlayback = synchronized(playbackLock) {
            if (generation == playbackGeneration) {
                activeTrack = track
                true
            } else {
                false
            }
        }
        if (!isCurrentPlayback) {
            runCatching { track.release() }
            return
        }

        try {
            track.play()
            var offset = 0
            while (offset < samples.size) {
                val written = track.write(samples, offset, samples.size - offset, AudioTrack.WRITE_BLOCKING)
                if (written <= 0) break
                offset += written
            }
        } catch (_: IllegalStateException) {
            // Audio can become unavailable when the app loses its audio route.
        } finally {
            synchronized(playbackLock) {
                if (activeTrack === track) activeTrack = null
            }
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }
}

@Singleton
class AndroidSystemMotionPreference @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : SystemMotionPreference {
    override fun isReducedMotionEnabled(): Boolean = runCatching {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }.getOrDefault(false)
}
