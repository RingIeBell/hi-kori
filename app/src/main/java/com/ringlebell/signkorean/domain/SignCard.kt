package com.ringlebell.signkorean.domain

data class SignCard(
    val id: SignCardId,
    val order: Int,
    val koreanText: String,
    val romanizedPronunciation: String,
    val imageReference: String,
    val meanings: Map<LocaleTag, LocalizedMeaning>,
) {
    init {
        require(order >= 0) { "Card order must not be negative." }
        require(koreanText.isNotBlank()) { "Korean text must not be blank." }
        require(romanizedPronunciation.isNotBlank()) { "Pronunciation must not be blank." }
        require(imageReference.isNotBlank()) { "Image reference must not be blank." }
        require(meanings.isNotEmpty()) { "At least one localized meaning is required." }
        require(meanings.all { (locale, meaning) -> locale == meaning.locale }) {
            "Meaning locale must match its catalog key."
        }
    }
}
