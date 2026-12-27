package com.aumomobile.app.reports.journals

// Correcting Entries: entri bertipe Correcting (nomor "CE") dengan bentuk tabel yang sama seperti
// General Journal. Tampilan & host dipakai bersama lewat
// BaseJournalReportActivity; hanya data yang dimuat yang berbeda.
class CorrectingEntriesActivity : BaseJournalReportActivity() {
    override fun loadJournal(viewModel: JournalReportViewModel) {
        viewModel.loadCorrectingEntries()
    }
}
