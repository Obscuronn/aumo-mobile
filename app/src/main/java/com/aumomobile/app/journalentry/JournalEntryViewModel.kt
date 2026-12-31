package com.aumomobile.app.journalentry

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.aumomobile.app.coa.Account
import com.aumomobile.app.coa.CoaApi
import com.aumomobile.app.reports.journals.JournalReportApi
import com.aumomobile.app.reports.journals.JournalReportEntry
import kotlinx.coroutines.Job
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// State form Journal Entry (create/edit satu entri). Logikanya ada di berkas
// JournalEntry{FormActions,Loading,Correcting,Save,Submit}.kt.
// Daftar entri ada di reports.journals.JournalReportViewModel.
class JournalEntryViewModel : ViewModel() {
    internal val api = JournalApi()
    internal val coaApi = CoaApi()
    internal val reportApi = JournalReportApi()
    internal var correctableJob: Job? = null

    companion object {
        // Hanya pilihan di form; tidak pernah dikirim sebagai journalType.
        const val CORRECTING_TYPE = "Correcting"
        val JOURNAL_TYPES = listOf("General", "Adjusting", CORRECTING_TYPE)
        internal val DATE_ONLY_ISO = SimpleDateFormat("yyyy-MM-dd'T'00:00:00", Locale.US)
        internal val REASON_DATE = SimpleDateFormat("dd MMM yyyy", Locale("in", "ID"))

        internal const val MAX_REASON_LENGTH = 100
    }

    // --- State form (dibaca langsung oleh JournalEntryScreen) ---
    var entryId: Int? = null
        internal set
    var journalType: String by mutableStateOf(JOURNAL_TYPES.first())
        internal set
    var entryDate: Calendar by mutableStateOf(Calendar.getInstance())
        internal set

    var transactionNumber: String by mutableStateOf("")
        internal set
    var isLocked: Boolean by mutableStateOf(false)
        internal set
    val lines = mutableStateListOf(JournalLineDraft(), JournalLineDraft())
    var accounts: List<Account> by mutableStateOf(emptyList())
        internal set

    // --- Sinyal hasil operasi (state Compose, bukan LiveData) ---
    var errorMessage: String? by mutableStateOf(null)
        internal set
    var saveResult: CreateJournalEntryResponse? by mutableStateOf(null)
        internal set
    var updateResult: Boolean? by mutableStateOf(null)
        internal set

    // --- Tipe Correcting ---
    // Entri General, Adjusting, dan Correcting periode terpilih yang dapat dikoreksi.
    var correctableEntries: List<JournalReportEntry> by mutableStateOf(emptyList())
        internal set
    var correctingSource: JournalReportEntry? by mutableStateOf(null)
        internal set
    var isLoadingCorrectable: Boolean by mutableStateOf(false)
        internal set
    var isCorrectingPeriodClosed: Boolean by mutableStateOf(false)
        internal set

    // Keterangan koreksi; default "To correct entry of {tanggal entri yang dikoreksi}".
    var correctionReason: String by mutableStateOf("")
        internal set
    val isCorrecting: Boolean get() = journalType == CORRECTING_TYPE

    // Pilihan Correcting disembunyikan saat mengedit entri lama.
    val journalTypeOptions: List<String>
        get() = if (entryId == null) JOURNAL_TYPES else JOURNAL_TYPES - CORRECTING_TYPE

    fun updateCorrectionReason(value: String) {
        correctionReason = value.take(MAX_REASON_LENGTH)
    }

    // Dipanggil oleh Activity setelah menampilkan Snackbar/navigasi, supaya
    // sinyal ini tidak "nyangkut" dan terpicu ulang tiap recomposition
    // Compose (mis. tiap kali user mengetik di baris lain).
    fun clearError() {
        errorMessage = null
    }

    fun clearSaveResult() {
        saveResult = null
    }

    fun clearUpdateResult() {
        updateResult = null
    }
}
