package com.ringlebell.signkorean.domain

enum class IssueCategory { TRANSLATION, KOREAN_TEXT, IMAGE_OR_SOURCE, AUDIO, OTHER }
enum class IssueReportStatus { PENDING }

@JvmInline
value class IssueReportId private constructor(val value: String) {
    companion object {
        fun from(raw: String): IssueReportId = IssueReportId(validIdentifier(raw, "Issue report ID"))
    }
}

/** Deliberately contains no location, contact, or attachment data. */
data class IssueReport(
    val id: IssueReportId,
    val category: IssueCategory,
    val cardId: SignCardId?,
    val details: String,
    val createdAtEpochMillis: Long,
    val status: IssueReportStatus = IssueReportStatus.PENDING,
) {
    init {
        require(details.length <= MAX_ISSUE_DETAILS_LENGTH) { "Issue details exceed the supported length." }
        require(createdAtEpochMillis >= 0) { "Issue report timestamp must not be negative." }
    }
}

const val MAX_ISSUE_DETAILS_LENGTH = 500
