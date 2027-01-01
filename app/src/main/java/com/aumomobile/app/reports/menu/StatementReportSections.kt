package com.aumomobile.app.reports.menu

import com.aumomobile.app.reports.financials.cashflow.CashFlowActivity
import com.aumomobile.app.reports.financials.closingentries.ClosingEntriesActivity
import com.aumomobile.app.reports.financials.financialposition.FinancialPositionActivity
import com.aumomobile.app.reports.financials.incomestatement.IncomeStatementActivity
import com.aumomobile.app.reports.financials.retainedearnings.RetainedEarningsActivity
import com.aumomobile.app.reports.journals.CorrectingEntriesActivity
import com.aumomobile.app.reports.trialbalances.postclosing.PostClosingTrialBalanceActivity

internal fun statementSections(open: (Class<*>) -> Unit): List<ReportMenuSection> =
    listOf(
        ReportMenuSection(
            title = "Financial Statements",
            items =
                listOf(
                    ReportMenuItem("Income Statement", ReportMenuIcons.IncomeStatement) {
                        open(IncomeStatementActivity::class.java)
                    },
                    ReportMenuItem("Retained Earnings Statement", ReportMenuIcons.RetainedEarnings) {
                        open(RetainedEarningsActivity::class.java)
                    },
                    ReportMenuItem("Statement of Financial Position", ReportMenuIcons.FinancialPosition) {
                        open(FinancialPositionActivity::class.java)
                    },
                    ReportMenuItem("Statement of Cash Flows", ReportMenuIcons.CashFlow) {
                        open(CashFlowActivity::class.java)
                    },
                ),
        ),
        ReportMenuSection(
            title = "Corrections",
            items =
                listOf(
                    ReportMenuItem("Correcting Entries", ReportMenuIcons.CorrectingEntries) {
                        open(CorrectingEntriesActivity::class.java)
                    },
                ),
        ),
        ReportMenuSection(
            title = "Closing",
            items =
                listOf(
                    ReportMenuItem("Closing Entries", ReportMenuIcons.ClosingEntries) {
                        open(ClosingEntriesActivity::class.java)
                    },
                    ReportMenuItem("Post-Closing Trial Balance", ReportMenuIcons.TrialBalances) {
                        open(PostClosingTrialBalanceActivity::class.java)
                    },
                ),
        ),
    )
