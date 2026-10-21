package com.ringlebell.signkorean.domain

data class LocalizedMeaning(
    val locale: LocaleTag,
    val label: String,
    val context: String,
) {
    init {
        require(label.isNotBlank()) { "Meaning label must not be blank." }
        require(context.isNotBlank()) { "Meaning context must not be blank." }
    }
}
