package com.aumomobile.app.reports.menu

import com.aumomobile.app.reports.journals.AdjustingEntriesActivity
import com.aumomobile.app.reports.ledgers.permanent.GeneralLedgerPermanentActivity
import com.aumomobile.app.reports.ledgers.temporary.GeneralLedgerTemporaryActivity
import com.aumomobile.app.reports.trialbalances.adjusted.AdjustedTrialBalanceActivity
import com.aumomobile.app.reports.trialbalances.unadjusted.TrialBalancesActivity
import com.aumomobile.app.reports.worksheet.WorksheetActivity

// Urutan seksi halaman Reports.
internal fun buildReportSections(open: (Class<*>) -> Unit): List<ReportMenuSection> = ledgerSections(open) + statementSections(open)

internal fun ledgerSections(open: (Class<*>) -> Unit): List<ReportMenuSection> =
    listOf(
        ReportMenuSection(
            title = "General Ledgers",
            items =
                listOf(
                    ReportMenuItem("General Ledger — Permanent", ReportMenuIcons.LedgerPermanent) {
                        open(GeneralLedgerPermanentActivity::class.java)
                    },
                    ReportMenuItem("General Ledger — Temporary", ReportMenuIcons.LedgerTemporary) {
                        open(GeneralLedgerTemporaryActivity::class.java)
                    },
                ),
        ),
        ReportMenuSection(
            title = "Trial Balances & Adjustments",
            items =
                listOf(
                    ReportMenuItem("Trial Balance", ReportMenuIcons.TrialBalances) {
                        open(TrialBalancesActivity::class.java)
                    },
                    ReportMenuItem("Adjusting Entries", ReportMenuIcons.AdjustingEntries) {
                        open(AdjustingEntriesActivity::class.java)
                    },
                    ReportMenuItem("Adjusted Trial Balance", ReportMenuIcons.TrialBalances) {
                        open(AdjustedTrialBalanceActivity::class.java)
                    },
                ),
        ),
        ReportMenuSection(
            title = "Worksheet",
            items =
                listOf(
                    ReportMenuItem("Worksheet", ReportMenuIcons.Worksheet) {
                        open(WorksheetActivity::class.java)
                    },
                ),
        ),
    )
