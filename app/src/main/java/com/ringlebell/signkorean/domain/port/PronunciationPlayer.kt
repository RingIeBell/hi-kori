package com.ringlebell.signkorean.domain.port

/** Plays one bundled Korean pronunciation asset at a time. */
interface PronunciationPlayer {
    fun play(
        assetReference: String,
        onComplete: () -> Unit = {},
        onFailure: (Throwable) -> Unit = {},
    )

    fun stop()
}
