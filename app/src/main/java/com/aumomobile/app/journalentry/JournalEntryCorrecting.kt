package com.aumomobile.app.journalentry

import androidx.lifecycle.viewModelScope
import com.aumomobile.app.journalentry.JournalEntryViewModel.Companion.MAX_REASON_LENGTH
import com.aumomobile.app.journalentry.JournalEntryViewModel.Companion.REASON_DATE
import com.aumomobile.app.network.safeBody
import com.aumomobile.app.reports.journals.JournalReportEntry
import com.aumomobile.app.reports.journals.JournalReportResponse
import io.ktor.client.statement.HttpResponse
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

internal fun JournalEntryViewModel.loadCorrectableEntries() {
    correctableJob?.cancel()
    correctableJob =
        viewModelScope.launch {
            isLoadingCorrectable = true
            try {
                val general = fetchJournal { reportApi.getGeneralJournal() }
                val adjusting = fetchJournal { reportApi.getAdjustingEntries() }
                val correcting = fetchJournal { reportApi.getCorrectingEntries() }
                correctableEntries =
                    (general?.entries.orEmpty() + adjusting?.entries.orEmpty() + correcting?.entries.orEmpty())
                        .sortedWith(compareByDescending<JournalReportEntry> { it.entryDate }.thenByDescending { it.id })
                isCorrectingPeriodClosed = (general ?: adjusting ?: correcting)?.isPeriodClosed ?: false
                if (general == null || adjusting == null || correcting == null) {
                    errorMessage = "Daftar entri gagal dimuat sebagian atau seluruhnya."
                }
            } catch (c: CancellationException) {
                throw c
            } catch (t: Throwable) {
                logJournalEntryError(t)
                correctableEntries = emptyList()
                errorMessage = t.message ?: "Koneksi gagal"
            }
            isLoadingCorrectable = false
        }
}

// Mengembalikan null bila respons gagal atau bukan JSON yang valid.
internal suspend fun JournalEntryViewModel.fetchJournal(call: suspend () -> HttpResponse): JournalReportResponse? {
    val response = call()
    val body = runCatching { response.safeBody<JournalReportResponse>() }.getOrNull()
    // runCatching ikut menelan CancellationException; pastikan pembatalan tetap berlaku.
    currentCoroutineContext().ensureActive()
    return body?.takeIf { response.status.isSuccess() && it.success }
}

// Entri terpilih hanya ditampilkan di card. Ayat koreksi diisi pengguna di
// Transaction Lines; entri sumber tidak pernah diubah.
internal fun JournalEntryViewModel.selectCorrectingSource(source: JournalReportEntry) {
    correctingSource = source
    val datePart = source.entryDate.substringBefore("T")
    val sourceDateLabel =
        runCatching {
            REASON_DATE.format(SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(datePart)!!)
        }.getOrDefault(datePart)
    correctionReason = "To correct entry of $sourceDateLabel".take(MAX_REASON_LENGTH)
}

internal fun JournalEntryViewModel.clearCorrection() {
    correctableJob?.cancel()
    isLoadingCorrectable = false
    correctionReason = ""
    correctingSource = null
    resetLines()
}
