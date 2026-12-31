package com.aumomobile.app.journalentry

import java.util.Calendar

internal fun JournalEntryViewModel.initFor(entryId: Int?) {
    this.entryId = entryId
    loadActiveAccounts()
    when {
        entryId != null -> loadById(entryId)
        else -> refreshNextTransactionNumber()
    }
}

internal fun JournalEntryViewModel.setJournalType(type: String) {
    if (type == journalType) return
    if (isCorrecting) clearCorrection()
    journalType = type
    if (entryId != null) return
    transactionNumber = ""
    refreshNextTransactionNumber()
    if (isCorrecting) {
        resetLines()
        loadCorrectableEntries()
    }
}

internal fun JournalEntryViewModel.setEntryDate(date: Calendar) {
    entryDate = date
    if (entryId == null) refreshNextTransactionNumber()
}

internal fun JournalEntryViewModel.addLine() {
    lines.add(JournalLineDraft())
}

internal fun JournalEntryViewModel.removeLine(line: JournalLineDraft) {
    if (lines.size > 1) lines.remove(line)
}

internal fun JournalEntryViewModel.resetLines() {
    lines.clear()
    lines.add(JournalLineDraft())
    lines.add(JournalLineDraft())
}

// Nilai existing dari API berupa Double (mis. 150000.0) — dikonversi ke
// string digit mentah tanpa desimal, sesuai kontrak JournalLineDraft.
internal fun JournalEntryViewModel.formatAmount(value: Double): String = if (value == 0.0) "" else Math.round(value).toString()
