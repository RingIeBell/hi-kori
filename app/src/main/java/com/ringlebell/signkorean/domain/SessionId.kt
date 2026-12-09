package com.ringlebell.signkorean.domain

@JvmInline
value class SessionId private constructor(val value: String) {
    companion object {
        fun from(raw: String): SessionId = SessionId(validIdentifier(raw, "Session ID"))
    }
}
