package com.aumomobile.app.journalentry

import androidx.lifecycle.viewModelScope
import com.aumomobile.app.coa.AccountsResponse
import com.aumomobile.app.journalentry.JournalEntryViewModel.Companion.DATE_ONLY_ISO
import com.aumomobile.app.journalentry.JournalEntryViewModel.Companion.JOURNAL_TYPES
import com.aumomobile.app.network.safeBody
import io.ktor.http.isSuccess
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

internal fun JournalEntryViewModel.loadActiveAccounts() {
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
            logJournalEntryError(t)
            // kegagalan diabaikan (tidak ada pesan ke pengguna)
        }
    }
}

internal fun JournalEntryViewModel.refreshNextTransactionNumber() {
    val entryDateIso = DATE_ONLY_ISO.format(entryDate.time)
    val requestedType = journalType
    viewModelScope.launch {
        try {
            val response = api.nextTransactionNumber(requestedType, entryDateIso)
            // Permintaan yang ditolak tidak membawa nomor transaksi.
            if (!response.status.isSuccess()) return@launch
            val body = response.safeBody<NextTransactionNumberResponse>()
            // Respons yang terlambat tidak boleh menimpa nomor tipe lain.
            if (requestedType == journalType) transactionNumber = body.transactionNumber
        } catch (t: Throwable) {
            logJournalEntryError(t)
            // kegagalan diabaikan (tidak ada pesan ke pengguna)
        }
    }
}

internal fun JournalEntryViewModel.loadById(id: Int) {
    viewModelScope.launch {
        try {
            api
                .getById(id)
                .safeBody<JournalEntryDetailResponse>()
                .entry
                ?.let { bindExistingEntry(it) }
        } catch (t: Throwable) {
            logJournalEntryError(t)
            // kegagalan diabaikan (tidak ada pesan ke pengguna)
        }
    }
}

internal fun JournalEntryViewModel.bindExistingEntry(detail: JournalEntryDetail) {
    journalType = JOURNAL_TYPES.firstOrNull { it == detail.journalType } ?: JOURNAL_TYPES.first()
    transactionNumber = detail.transactionNumber
    isLocked = detail.isLocked
    runCatching {
        val parsed = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).parse(detail.entryDate)
        parsed?.let { entryDate = Calendar.getInstance().apply { time = it } }
    }
    lines.clear()
    detail.lines.forEach { l ->
        lines.add(JournalLineDraft(l.accountId, l.lineDescription ?: "", formatAmount(l.debit), formatAmount(l.credit)))
    }
    if (lines.isEmpty()) lines.add(JournalLineDraft())
}

internal fun logJournalEntryError(t: Throwable) {
    com.aumomobile.app.crashlog.AppLogger
        .error("JournalEntryViewModel", "Error tertangkap", t)
}
