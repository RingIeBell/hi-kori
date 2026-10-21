package com.ringlebell.signkorean.domain

@JvmInline
value class ContentPackId private constructor(val value: String) {
    companion object {
        fun from(raw: String): ContentPackId = ContentPackId(validIdentifier(raw, "Content pack ID"))
    }
}
