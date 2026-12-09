package com.ringlebell.signkorean.data.audio

import android.content.Context
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.ringlebell.signkorean.domain.port.PronunciationPlayer
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import java.io.File
import javax.inject.Inject

class AndroidPronunciationPlayer @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : PronunciationPlayer {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var activePlayer: MediaPlayer? = null
    private var textToSpeech: TextToSpeech? = null
    private var textToSpeechReady = false
    private var pendingSpeech: SpeechRequest? = null
    private var generation = 0L

    private data class SpeechRequest(
        val text: String,
        val generation: Long,
        val onComplete: () -> Unit,
        val onFailure: (Throwable) -> Unit,
    )

    override fun play(koreanText: String, assetReference: String?, onComplete: () -> Unit, onFailure: (Throwable) -> Unit) {
        mainHandler.post {
            val request = ++generation
            pendingSpeech = null
            releaseActivePlayer()
            textToSpeech?.stop()
            if (assetReference == null || !assetReference.isSafeAudioReference()) {
                speak(koreanText, request, onComplete, onFailure)
                return@post
            }
            try {
                val player = MediaPlayer()
                activePlayer = player
                player.setOnPreparedListener { prepared ->
                    if (activePlayer === prepared) prepared.start()
                }
                player.setOnCompletionListener { completed ->
                    if (activePlayer === completed) {
                        activePlayer = null
                        completed.release()
                        onComplete()
                    }
                }
                player.setOnErrorListener { failed, what, extra ->
                    if (activePlayer === failed) {
                        activePlayer = null
                        failed.release()
                        speak(koreanText, request, onComplete, onFailure)
                    }
                    true
                }
                if (assetReference.startsWith("offline/")) {
                    val relative = assetReference.removePrefix("offline/")
                    require(relative.split('/').none { it.isBlank() || it == "." || it == ".." })
                    val file = File(context.filesDir, "offline-packs/$relative").canonicalFile
                    val root = File(context.filesDir, "offline-packs").canonicalFile
                    require(file.canonicalPath.startsWith(root.canonicalPath + File.separator) && file.isFile)
                    player.setDataSource(file.absolutePath)
                } else context.assets.openFd(assetReference).use { descriptor ->
                    player.setDataSource(descriptor.fileDescriptor, descriptor.startOffset, descriptor.length)
                }
                player.prepareAsync()
            } catch (failure: Exception) {
                releaseActivePlayer()
                speak(koreanText, request, onComplete, onFailure)
            }
        }
    }

    override fun stop() {
        mainHandler.post {
            generation++
            pendingSpeech = null
            releaseActivePlayer()
            textToSpeech?.stop()
        }
    }

    private fun speak(text: String, request: Long, onComplete: () -> Unit, onFailure: (Throwable) -> Unit) {
        if (request != generation) return
        pendingSpeech = SpeechRequest(text, request, onComplete, onFailure)
        val engine = textToSpeech
        if (engine == null) {
            try {
                textToSpeech = TextToSpeech(context) { status ->
                    mainHandler.post {
                        if (status == TextToSpeech.SUCCESS) {
                            textToSpeechReady = true
                            pendingSpeech?.let(::startSpeech)
                        } else {
                            pendingSpeech?.takeIf { it.generation == generation }?.onFailure?.invoke(
                                IllegalStateException("Text-to-speech initialization failed."),
                            )
                            pendingSpeech = null
                        }
                    }
                }
            } catch (failure: Exception) {
                pendingSpeech = null
                onFailure(failure)
            }
        } else if (textToSpeechReady) {
            pendingSpeech?.let(::startSpeech)
        }
    }

    private fun startSpeech(request: SpeechRequest) {
        if (request.generation != generation) return
        pendingSpeech = null
        val engine = textToSpeech ?: return
        try {
            val language = engine.setLanguage(Locale.KOREAN)
            if (language == TextToSpeech.LANG_MISSING_DATA || language == TextToSpeech.LANG_NOT_SUPPORTED) {
                request.onFailure(IllegalStateException("Korean text-to-speech is unavailable."))
                return
            }
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = Unit
                override fun onDone(utteranceId: String?) {
                    if (utteranceId == "sign-korean-${request.generation}") mainHandler.post {
                        if (request.generation == generation) request.onComplete()
                    }
                }
                @Deprecated("Deprecated in Java")
                @Suppress("OVERRIDE_DEPRECATION")
                override fun onError(utteranceId: String?) {
                    if (utteranceId == "sign-korean-${request.generation}") mainHandler.post {
                        if (request.generation == generation) request.onFailure(IllegalStateException("Text-to-speech playback failed."))
                    }
                }
            })
            val result = engine.speak(request.text, TextToSpeech.QUEUE_FLUSH, null, "sign-korean-${request.generation}")
            if (result == TextToSpeech.ERROR) request.onFailure(IllegalStateException("Text-to-speech playback failed."))
        } catch (failure: Exception) {
            request.onFailure(failure)
        }
    }

    private fun releaseActivePlayer() {
        activePlayer?.let { player ->
            activePlayer = null
            runCatching { player.setOnPreparedListener(null) }
            runCatching { player.setOnCompletionListener(null) }
            runCatching { player.setOnErrorListener(null) }
            runCatching { player.stop() }
            player.release()
        }
    }

    private fun String.isSafeAudioReference(): Boolean =
        (startsWith("audio/") || startsWith("offline/")) && split('/').none { it.isBlank() || it == "." || it == ".." }
}
