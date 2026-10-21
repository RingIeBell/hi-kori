package com.ringlebell.signkorean.data.feedback

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.Handler
import android.os.Looper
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
    private val mainHandler = Handler(Looper.getMainLooper())
    private var toneGenerator: ToneGenerator? = null

    override fun play(choice: LearningChoice, soundEffectsEnabled: Boolean) {
        if (soundEffectsEnabled) {
            val tone = if (choice == LearningChoice.KNOWN) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_NACK
            mainHandler.post {
                runCatching {
                    toneGenerator?.release()
                    val generator = ToneGenerator(AudioManager.STREAM_MUSIC, 55)
                    toneGenerator = generator
                    generator.startTone(tone, 110)
                    mainHandler.postDelayed({
                        if (toneGenerator === generator) {
                            generator.release()
                            toneGenerator = null
                        }
                    }, 200)
                }
            }
        }
        if (vibrator?.hasVibrator() == true) {
            val pattern = if (choice == LearningChoice.KNOWN) longArrayOf(0, 28) else longArrayOf(0, 45, 35, 45)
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
}

@Singleton
class AndroidSystemMotionPreference @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : SystemMotionPreference {
    override fun isReducedMotionEnabled(): Boolean = runCatching {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }.getOrDefault(false)
}
