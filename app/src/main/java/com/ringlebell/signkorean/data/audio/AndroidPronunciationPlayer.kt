package com.ringlebell.signkorean.data.audio

import android.content.Context
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import com.ringlebell.signkorean.domain.port.PronunciationPlayer
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class AndroidPronunciationPlayer @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : PronunciationPlayer {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var activePlayer: MediaPlayer? = null

    override fun play(assetReference: String, onComplete: () -> Unit, onFailure: (Throwable) -> Unit) {
        mainHandler.post {
            if (!assetReference.isSafeAudioReference()) {
                onFailure(IllegalArgumentException("Audio reference must be a safe path under audio/."))
                return@post
            }

            releaseActivePlayer()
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
                        onFailure(IllegalStateException("Audio playback failed ($what/$extra)."))
                    }
                    true
                }
                context.assets.openFd(assetReference).use { descriptor ->
                    player.setDataSource(descriptor.fileDescriptor, descriptor.startOffset, descriptor.length)
                }
                player.prepareAsync()
            } catch (failure: Exception) {
                releaseActivePlayer()
                onFailure(failure)
            }
        }
    }

    override fun stop() {
        mainHandler.post(::releaseActivePlayer)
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
        startsWith("audio/") && split('/').none { it.isBlank() || it == "." || it == ".." }
}
