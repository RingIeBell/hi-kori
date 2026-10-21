package com.ringlebell.signkorean.domain

data class ContentPack(
    val id: ContentPackId,
    val version: String,
    val cardIds: List<SignCardId>,
) {
    init {
        require(version.isNotBlank()) { "Content pack version must not be blank." }
        require(cardIds.isNotEmpty()) { "A content pack must contain at least one card." }
        require(cardIds.distinct().size == cardIds.size) { "A content pack must not repeat cards." }
    }
}

internal fun validIdentifier(raw: String, label: String): String {
    val normalized = raw.trim()
    require(normalized.isNotEmpty() && normalized.length <= 128) { "$label must contain 1 to 128 characters." }
    return normalized
}
