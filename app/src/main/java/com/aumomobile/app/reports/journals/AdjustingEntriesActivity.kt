package com.aumomobile.app.reports.journals

// Adjusting Entries: sama seperti General Journal, tapi backend sudah
// memfilter journalType "Adjusting" saja. Tampilan & host dipakai bersama
// lewat BaseJournalReportActivity; hanya endpoint yang berbeda.
class AdjustingEntriesActivity : BaseJournalReportActivity() {
    override fun loadJournal(viewModel: JournalReportViewModel) {
        viewModel.loadAdjustingEntries()
    }
}
