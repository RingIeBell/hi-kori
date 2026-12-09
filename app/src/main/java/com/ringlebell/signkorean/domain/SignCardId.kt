package com.ringlebell.signkorean.domain

@JvmInline
value class SignCardId private constructor(val value: String) {
    companion object {
        fun from(raw: String): SignCardId {
            val normalized = raw.trim().lowercase()
            require(normalized.matches(Regex("[a-z0-9]+(?:-[a-z0-9]+)*"))) {
                "A sign card ID must be a lowercase hyphenated identifier."
            }
            return SignCardId(normalized)
        }
    }
}
