package com.ringlebell.signkorean.data.local

import com.ringlebell.signkorean.domain.IssueCategory
import com.ringlebell.signkorean.domain.IssueReport
import com.ringlebell.signkorean.domain.IssueReportId
import com.ringlebell.signkorean.domain.IssueReportStatus
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.port.IssueReportStore
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomIssueReportStore @Inject constructor(
    private val dao: LearningStorageDao,
) : IssueReportStore {
    override suspend fun enqueue(report: IssueReport) {
        dao.insertIssueReport(
            IssueReportEntity(
                reportId = report.id.value,
                category = report.category.name,
                cardId = report.cardId?.value,
                details = report.details,
                createdAtEpochMillis = report.createdAtEpochMillis,
                status = report.status.name,
            ),
        )
    }

    override suspend fun getPending(): List<IssueReport> = dao.getPendingIssueReports().map { entity ->
        IssueReport(
            id = IssueReportId.from(entity.reportId),
            category = IssueCategory.valueOf(entity.category),
            cardId = entity.cardId?.let(SignCardId::from),
            details = entity.details,
            createdAtEpochMillis = entity.createdAtEpochMillis,
            status = IssueReportStatus.valueOf(entity.status),
        )
    }
}
