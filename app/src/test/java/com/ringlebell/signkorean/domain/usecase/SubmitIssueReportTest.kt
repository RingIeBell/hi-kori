package com.ringlebell.signkorean.domain.usecase

import com.ringlebell.signkorean.domain.IssueCategory
import com.ringlebell.signkorean.domain.IssueReportId
import com.ringlebell.signkorean.domain.IssueReportStatus
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.port.IssueReportStore
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SubmitIssueReportTest {
    @Test
    fun savesExactlyOnePendingReportWithoutLocationOrAttachmentFields() = runBlocking {
        val store = FakeIssueReportStore()
        val submit = SubmitIssueReport(
            store,
            IssueReportIdFactory { IssueReportId.from("report-1") },
            EpochClock { 123L },
        )

        val report = submit(IssueCategory.IMAGE_OR_SOURCE, SignCardId.from("hongdae-station"), "  Text is cropped.  ")

        assertEquals(1, store.pending.size)
        assertEquals(report, store.pending.single())
        assertEquals("Text is cropped.", report.details)
        assertEquals(IssueReportStatus.PENDING, report.status)
    }

    @Test
    fun allowsEmptyDetailsButRejectsLongDetailsAndKeepsPreviouslyQueuedReports() = runBlocking {
        val store = FakeIssueReportStore()
        var id = 0
        val submit = SubmitIssueReport(store, IssueReportIdFactory { IssueReportId.from("report-${++id}") }, EpochClock { 500L })
        submit(IssueCategory.OTHER, null, "")
        val result = runCatching { submit(IssueCategory.TRANSLATION, null, "x".repeat(501)) }
        assertTrue(result.isFailure)
        assertEquals(1, store.pending.size)
    }

    private class FakeIssueReportStore : IssueReportStore {
        val pending = mutableListOf<com.ringlebell.signkorean.domain.IssueReport>()
        override suspend fun enqueue(report: com.ringlebell.signkorean.domain.IssueReport) { pending += report }
        override suspend fun getPending(): List<com.ringlebell.signkorean.domain.IssueReport> = pending.toList()
    }
}
