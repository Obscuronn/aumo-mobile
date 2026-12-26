package com.aumomobile.app.reports.journals

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aumomobile.app.network.SingleFlight
import com.aumomobile.app.network.safeBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive

// State Compose (mutableStateOf), bukan LiveData (lihat
// JournalReportScreen.kt). Satu ViewModel dipakai oleh General Journal,
// Adjusting Entries, dan Correcting Entries — beda endpoint dan saringan.
class JournalReportViewModel : ViewModel() {
    private val reportApi = JournalReportApi()
    private val flight = SingleFlight()

    var entries: List<JournalReportEntry> by mutableStateOf(emptyList())
        private set
    var selectedPeriodName: String? by mutableStateOf(null)
        private set
    var snackbarMessage: String? by mutableStateOf(null)
        private set

    fun loadGeneral() {
        fetch(listOf({ reportApi.getGeneralJournal() }))
    }

    fun loadAdjustingEntries() {
        fetch(listOf({ reportApi.getAdjustingEntries() }))
    }

    // Backend belum punya route khusus: entri "CE" diambil dari data General
    // dan Adjusting.
    fun loadCorrectingEntries() {
        fetch(listOf({ reportApi.getGeneralJournal() }, { reportApi.getAdjustingEntries() })) { all ->
            all
                .filter { it.transactionNumber.startsWith("CE") }
                .sortedWith(compareBy({ it.entryDate }, { it.createdAt }))
        }
    }

    // Semua panggilan harus berhasil; jika satu gagal, tidak ada data sebagian
    // yang ditampilkan.
    private fun fetch(
        calls: List<suspend () -> HttpResponse>,
        select: (List<JournalReportEntry>) -> List<JournalReportEntry> = { it },
    ) {
        flight.launch(viewModelScope) {
            try {
                val collected = mutableListOf<JournalReportEntry>()
                var periodName: String? = null
                for (call in calls) {
                    val response = call()
                    val body = runCatching { response.safeBody<JournalReportResponse>() }.getOrNull()
                    // runCatching ikut menelan CancellationException; pastikan pembatalan tetap berlaku.
                    ensureActive()
                    if (!response.status.isSuccess() || body == null || !body.success) {
                        entries = emptyList()
                        snackbarMessage = body?.message?.takeIf { it.isNotBlank() }
                            ?: "Failed to load journal (${response.status.value})."
                        return@launch
                    }
                    collected += body.entries.orEmpty()
                    periodName = body.selectedPeriodName
                }
                entries = select(collected)
                selectedPeriodName = periodName
            } catch (c: CancellationException) {
                throw c
            } catch (t: Throwable) {
                com.aumomobile.app.crashlog.AppLogger
                    .error("JournalReportViewModel", "Error tertangkap", t)
                entries = emptyList()
                snackbarMessage = t.message ?: "Connection failed."
            }
        }
    }

    fun clearSnackbar() {
        snackbarMessage = null
    }
}
