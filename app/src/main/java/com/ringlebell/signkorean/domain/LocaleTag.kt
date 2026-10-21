package com.ringlebell.signkorean.domain

import java.util.IllformedLocaleException
import java.util.Locale

@JvmInline
value class LocaleTag private constructor(val value: String) {
    val language: String get() = value.substringBefore('-')

    companion object {
        fun from(raw: String): LocaleTag {
            val normalizedInput = raw.trim().replace('_', '-')
            require(normalizedInput.isNotEmpty()) { "Locale tag must not be blank." }
            val normalized = try {
                Locale.Builder().setLanguageTag(normalizedInput).build().toLanguageTag()
            } catch (exception: IllformedLocaleException) {
                throw IllegalArgumentException("Locale tag must be a valid BCP 47 language tag.", exception)
            }
            return LocaleTag(normalized)
        }
    }
}
