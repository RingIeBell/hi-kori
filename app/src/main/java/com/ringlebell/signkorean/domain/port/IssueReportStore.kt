package com.ringlebell.signkorean.domain.port

import com.ringlebell.signkorean.domain.IssueReport

interface IssueReportStore {
    suspend fun enqueue(report: IssueReport)
    suspend fun getPending(): List<IssueReport>
}
