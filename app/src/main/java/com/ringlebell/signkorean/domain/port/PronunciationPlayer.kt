package com.ringlebell.signkorean.domain.port

/** Plays a bundled Korean pronunciation when available, with speech synthesis as fallback. */
interface PronunciationPlayer {
    fun play(
        koreanText: String,
        assetReference: String?,
        onComplete: () -> Unit = {},
        onFailure: (Throwable) -> Unit = {},
    )

    fun stop()
}
