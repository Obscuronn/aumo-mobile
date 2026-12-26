package com.aumomobile.app.journalentry

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aumomobile.app.coa.Account
import com.aumomobile.app.coa.AccountsResponse
import com.aumomobile.app.coa.CoaApi
import com.aumomobile.app.network.safeBody
import com.aumomobile.app.reports.journals.JournalReportApi
import com.aumomobile.app.reports.journals.JournalReportEntry
import com.aumomobile.app.reports.journals.JournalReportResponse
import io.ktor.client.statement.HttpResponse
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// Menangani satu form Journal Entry (create/edit satu entri) SEKALIGUS
// state Compose-nya (journal type, tanggal, nomor transaksi, baris, daftar
// akun), sehingga JournalEntryActivity cukup menjadi host tipis untuk
// JournalEntryScreen.
// Daftar entri (halaman General Journal / Adjusting Entries) ada di
// reports.journals.JournalReportViewModel, bukan di sini — mengikuti pemisahan
// endpoint yang sama di aumo-finance-web (journal-entry vs journal-entries).
class JournalEntryViewModel : ViewModel() {
    private val api = JournalApi()
    private val coaApi = CoaApi()
    private val reportApi = JournalReportApi()
    private var correctableJob: Job? = null

    companion object {
        // Hanya pilihan di form; tidak pernah dikirim sebagai journalType.
        const val CORRECTING_TYPE = "Correcting"
        val JOURNAL_TYPES = listOf("General", "Adjusting", CORRECTING_TYPE)
        private val DATE_ONLY_ISO = SimpleDateFormat("yyyy-MM-dd'T'00:00:00", Locale.US)
        private val REASON_DATE = SimpleDateFormat("dd MMM yyyy", Locale("in", "ID"))

        // Nomor entri koreksi (prefix CE) baru diberikan backend saat disimpan.
        private const val CORRECTING_NUMBER_PLACEHOLDER = "CE (dibuat saat disimpan)"
        private const val MAX_REASON_LENGTH = 100
    }

    // --- State form (dibaca langsung oleh JournalEntryScreen) ---
    var entryId: Int? = null
        private set
    private var _journalType: String by mutableStateOf(JOURNAL_TYPES.first())
    val journalType: String get() = _journalType

    private var _entryDate: Calendar by mutableStateOf(Calendar.getInstance())
    val entryDate: Calendar get() = _entryDate

    var transactionNumber: String by mutableStateOf("")
        private set
    var isLocked: Boolean by mutableStateOf(false)
        private set
    val lines = mutableStateListOf(JournalLineDraft(), JournalLineDraft())
    var accounts: List<Account> by mutableStateOf(emptyList())
        private set

    // --- Sinyal hasil operasi (dibaca langsung oleh JournalEntryScreen,
    // sama seperti field state form lain di atas — tidak pakai LiveData
    // supaya tidak perlu dependency androidx.compose.runtime:runtime-livedata
    // yang belum ada di build.gradle.kts) ---
    var errorMessage: String? by mutableStateOf(null)
        private set
    var saveResult: CreateJournalEntryResponse? by mutableStateOf(null)
        private set
    var updateResult: Boolean? by mutableStateOf(null)
        private set

    // --- Tipe Correcting ---
    // Entri General dan Adjusting periode terpilih yang dapat dikoreksi.
    var correctableEntries: List<JournalReportEntry> by mutableStateOf(emptyList())
        private set
    var correctingSource: JournalReportEntry? by mutableStateOf(null)
        private set
    var isLoadingCorrectable: Boolean by mutableStateOf(false)
        private set
    var isCorrectingPeriodClosed: Boolean by mutableStateOf(false)
        private set

    // Keterangan koreksi; default "To correct entry of {tanggal entri yang dikoreksi}".
    var correctionReason: String by mutableStateOf("")
        private set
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

    fun initFor(entryId: Int?) {
        this.entryId = entryId
        loadActiveAccounts()
        when {
            entryId != null -> loadById(entryId)
            !isCorrecting -> refreshNextTransactionNumber()
        }
    }

    fun setJournalType(type: String) {
        if (type == _journalType) return
        if (isCorrecting) clearCorrection()
        _journalType = type
        if (entryId != null) return
        if (isCorrecting) {
            transactionNumber = CORRECTING_NUMBER_PLACEHOLDER
            loadCorrectableEntries()
        } else {
            transactionNumber = ""
            refreshNextTransactionNumber()
        }
    }

    fun setEntryDate(date: Calendar) {
        _entryDate = date
        if (entryId == null && !isCorrecting) refreshNextTransactionNumber()
    }

    fun addLine() {
        lines.add(JournalLineDraft())
    }

    fun removeLine(line: JournalLineDraft) {
        if (lines.size > 1) lines.remove(line)
    }

    private fun loadActiveAccounts() {
        viewModelScope.launch {
            try {
                accounts =
                    coaApi
                        .list()
                        .safeBody<AccountsResponse>()
                        .accounts
                        .orEmpty()
                        .filter { it.isActive }
            } catch (t: Throwable) {
                com.aumomobile.app.crashlog.AppLogger
                    .error("JournalEntryViewModel", "Error tertangkap", t)
                // kegagalan diabaikan (tidak ada pesan ke pengguna)
            }
        }
    }

    private fun refreshNextTransactionNumber() {
        val entryDateIso = DATE_ONLY_ISO.format(_entryDate.time)
        viewModelScope.launch {
            try {
                val body = api.nextTransactionNumber(_journalType, entryDateIso).safeBody<NextTransactionNumberResponse>()
                // Respons yang terlambat tidak boleh menimpa nomor mode Correcting.
                if (!isCorrecting) transactionNumber = body.transactionNumber
            } catch (t: Throwable) {
                com.aumomobile.app.crashlog.AppLogger
                    .error("JournalEntryViewModel", "Error tertangkap", t)
                // kegagalan diabaikan (tidak ada pesan ke pengguna)
            }
        }
    }

    private fun loadById(id: Int) {
        viewModelScope.launch {
            try {
                api
                    .getById(id)
                    .safeBody<JournalEntryDetailResponse>()
                    .entry
                    ?.let { bindExistingEntry(it) }
            } catch (t: Throwable) {
                com.aumomobile.app.crashlog.AppLogger
                    .error("JournalEntryViewModel", "Error tertangkap", t)
                // kegagalan diabaikan (tidak ada pesan ke pengguna)
            }
        }
    }

    private fun bindExistingEntry(detail: JournalEntryDetail) {
        _journalType = JOURNAL_TYPES.firstOrNull { it == detail.journalType } ?: JOURNAL_TYPES.first()
        transactionNumber = detail.transactionNumber
        isLocked = detail.isLocked
        runCatching {
            val parsed = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).parse(detail.entryDate)
            parsed?.let { _entryDate = Calendar.getInstance().apply { time = it } }
        }
        lines.clear()
        detail.lines.forEach { l ->
            lines.add(JournalLineDraft(l.accountId, l.lineDescription ?: "", formatAmount(l.debit), formatAmount(l.credit)))
        }
        if (lines.isEmpty()) lines.add(JournalLineDraft())
    }

    private fun loadCorrectableEntries() {
        correctableJob?.cancel()
        correctableJob =
            viewModelScope.launch {
                isLoadingCorrectable = true
                try {
                    val general = fetchJournal { reportApi.getGeneralJournal() }
                    val adjusting = fetchJournal { reportApi.getAdjustingEntries() }
                    correctableEntries =
                        (general?.entries.orEmpty() + adjusting?.entries.orEmpty())
                            .sortedWith(compareByDescending<JournalReportEntry> { it.entryDate }.thenByDescending { it.id })
                    isCorrectingPeriodClosed = (general ?: adjusting)?.isPeriodClosed ?: false
                    if (general == null || adjusting == null) {
                        errorMessage = "Daftar entri gagal dimuat sebagian atau seluruhnya."
                    }
                } catch (c: CancellationException) {
                    throw c
                } catch (t: Throwable) {
                    com.aumomobile.app.crashlog.AppLogger
                        .error("JournalEntryViewModel", "Error tertangkap", t)
                    correctableEntries = emptyList()
                    errorMessage = t.message ?: "Koneksi gagal"
                }
                isLoadingCorrectable = false
            }
    }

    // Mengembalikan null bila respons gagal atau bukan JSON yang valid.
    private suspend fun fetchJournal(call: suspend () -> HttpResponse): JournalReportResponse? {
        val response = call()
        val body = runCatching { response.safeBody<JournalReportResponse>() }.getOrNull()
        // runCatching ikut menelan CancellationException; pastikan pembatalan tetap berlaku.
        currentCoroutineContext().ensureActive()
        return body?.takeIf { response.status.isSuccess() && it.success }
    }

    // Baris entri terpilih dibalik (debit <-> kredit) sebagai baris awal. Entri
    // sumber tidak pernah diubah; backend membuat entri baru bernomor CE.
    fun selectCorrectingSource(source: JournalReportEntry) {
        correctingSource = source
        val datePart = source.entryDate.substringBefore("T")
        val sourceDateLabel =
            runCatching {
                REASON_DATE.format(SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(datePart)!!)
            }.getOrDefault(datePart)
        correctionReason = "To correct entry of $sourceDateLabel".take(MAX_REASON_LENGTH)
        lines.clear()
        source.lines.orEmpty().sortedBy { it.lineOrder }.forEach { l ->
            lines.add(
                JournalLineDraft(
                    accountId = l.accountId,
                    description = "",
                    debit = formatAmount(l.credit),
                    credit = formatAmount(l.debit),
                ),
            )
        }
        if (lines.isEmpty()) lines.add(JournalLineDraft())
    }

    private fun clearCorrection() {
        correctableJob?.cancel()
        isLoadingCorrectable = false
        correctionReason = ""
        if (correctingSource == null) return
        correctingSource = null
        lines.clear()
        lines.add(JournalLineDraft())
        lines.add(JournalLineDraft())
    }

    // Nilai existing dari API berupa Double (mis. 150000.0) — dikonversi ke
    // string digit mentah tanpa desimal, sesuai kontrak JournalLineDraft.
    private fun formatAmount(value: Double): String = if (value == 0.0) "" else Math.round(value).toString()

    fun save() {
        // Keseimbangan debit/kredit dan aturan jurnal lainnya divalidasi backend
        // (JournalEntryValidatorBase); pesan penolakannya tampil lewat errorMessage.
        // Pengecekan akun di bawah hanya penjaga pembentukan payload (accountId!!).
        val source = correctingSource
        if (isCorrecting && source == null) {
            errorMessage = "Pilih entri yang akan dikoreksi."
            return
        }
        if (lines.any { it.accountId == null }) {
            errorMessage = "Setiap baris harus memilih akun."
            return
        }

        val entryDateIso = DATE_ONLY_ISO.format(_entryDate.time)
        val now = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Calendar.getInstance().time)
        val apiLines =
            lines.mapIndexed { index, l ->
                JournalLine(l.accountId!!, l.description.ifBlank { null }, l.debitAmount(), l.creditAmount(), index)
            }

        if (isCorrecting && source != null) {
            val reason = correctionReason.trim()
            if (reason.isEmpty()) {
                errorMessage = "Keterangan koreksi wajib diisi."
                return
            }
            createCorrecting(source.id, CreateCorrectingEntryRequest(entryDateIso, reason, apiLines))
            return
        }

        val id = entryId
        if (id == null) {
            create(CreateJournalEntryRequest(_journalType, entryDateIso, now, apiLines))
        } else {
            update(id, UpdateJournalEntryRequest(_journalType, entryDateIso, now, apiLines))
        }
    }

    private fun create(request: CreateJournalEntryRequest) {
        viewModelScope.launch {
            try {
                val response = api.create(request)
                val body = response.safeBody<CreateJournalEntryResponse>()
                if (response.status.isSuccess() && body.success) {
                    saveResult = body
                } else {
                    errorMessage = body.message.ifBlank { "Gagal menyimpan entri (${response.status.value})" }
                }
            } catch (t: Throwable) {
                com.aumomobile.app.crashlog.AppLogger
                    .error("JournalEntryViewModel", "Error tertangkap", t)
                errorMessage = t.message ?: "Koneksi gagal"
            }
        }
    }

    private fun createCorrecting(
        sourceId: Int,
        request: CreateCorrectingEntryRequest,
    ) {
        viewModelScope.launch {
            try {
                val response = api.createCorrecting(sourceId, request)
                val body = response.safeBody<CreateJournalEntryResponse>()
                if (response.status.isSuccess() && body.success) {
                    saveResult = body
                } else {
                    errorMessage = body.message.ifBlank { "Gagal menyimpan correcting entry (${response.status.value})" }
                }
            } catch (t: Throwable) {
                com.aumomobile.app.crashlog.AppLogger
                    .error("JournalEntryViewModel", "Error tertangkap", t)
                errorMessage = t.message ?: "Koneksi gagal"
            }
        }
    }

    private fun update(
        id: Int,
        request: UpdateJournalEntryRequest,
    ) {
        viewModelScope.launch {
            try {
                val response = api.update(id, request)
                val body = response.safeBody<SimpleApiResponse>()
                if (response.status.isSuccess() && body.success) {
                    updateResult = true
                } else {
                    errorMessage = body.message.ifBlank { "Gagal memperbarui entri (${response.status.value})" }
                }
            } catch (t: Throwable) {
                com.aumomobile.app.crashlog.AppLogger
                    .error("JournalEntryViewModel", "Error tertangkap", t)
                errorMessage = t.message ?: "Koneksi gagal"
            }
        }
    }
}
