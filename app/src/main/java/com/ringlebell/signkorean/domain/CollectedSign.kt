package com.ringlebell.signkorean.domain

data class CollectedSign(
    val id: String,
    val imagePath: String,
    val koreanText: String,
    val note: String,
    val collectedAtEpochMillis: Long,
) {
    init {
        require(id.isNotBlank())
        require(imagePath.isNotBlank())
    }
}
