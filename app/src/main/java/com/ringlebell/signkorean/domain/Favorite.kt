package com.ringlebell.signkorean.domain

data class Favorite(
    val cardId: SignCardId,
    val addedAtEpochMillis: Long,
) {
    init {
        require(addedAtEpochMillis >= 0) { "Favorite timestamp must not be negative." }
    }
}
