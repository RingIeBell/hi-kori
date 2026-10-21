package com.ringlebell.signkorean.domain.usecase

import com.ringlebell.signkorean.domain.IssueCategory
import com.ringlebell.signkorean.domain.IssueReport
import com.ringlebell.signkorean.domain.IssueReportId
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.port.IssueReportStore

fun interface IssueReportIdFactory { fun create(): IssueReportId }

class SubmitIssueReport(
    private val store: IssueReportStore,
    private val idFactory: IssueReportIdFactory,
    private val clock: EpochClock,
) {
    suspend operator fun invoke(category: IssueCategory, cardId: SignCardId?, details: String): IssueReport {
        val normalizedDetails = details.trim()
        require(normalizedDetails.length <= com.ringlebell.signkorean.domain.MAX_ISSUE_DETAILS_LENGTH) {
            "Issue details exceed the supported length."
        }
        return IssueReport(
            id = idFactory.create(),
            category = category,
            cardId = cardId,
            details = normalizedDetails,
            createdAtEpochMillis = clock.now(),
        ).also { store.enqueue(it) }
    }
}
