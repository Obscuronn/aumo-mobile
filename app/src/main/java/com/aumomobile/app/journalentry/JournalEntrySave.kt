package com.aumomobile.app.journalentry

import com.aumomobile.app.journalentry.JournalEntryViewModel.Companion.DATE_ONLY_ISO
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

internal fun JournalEntryViewModel.save() {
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

    val entryDateIso = DATE_ONLY_ISO.format(entryDate.time)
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
        create(CreateJournalEntryRequest(journalType, entryDateIso, now, apiLines))
    } else {
        update(id, UpdateJournalEntryRequest(journalType, entryDateIso, now, apiLines))
    }
}
