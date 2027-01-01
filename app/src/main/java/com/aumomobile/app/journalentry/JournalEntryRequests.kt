package com.aumomobile.app.journalentry

data class JournalLine(
    val accountId: Int,
    val lineDescription: String?,
    val debit: Double,
    val credit: Double,
    val lineOrder: Int = 0,
)

// JournalType di backend hanya "General" atau "Adjusting" (string bebas,
// bukan enum) — Closing TIDAK PERNAH ada di sini, itu murni dihitung on-the-fly
// oleh ClosingEntriesApi dari Trial Balance, tidak pernah disimpan sebagai entry.
data class CreateJournalEntryRequest(
    val journalType: String,
    val entryDate: String,
    val createdAt: String,
    val lines: List<JournalLine>,
)

data class UpdateJournalEntryRequest(
    val journalType: String,
    val entryDate: String,
    val updatedAt: String,
    val lines: List<JournalLine>,
)

// Correcting Entry: entri sumber ditunjuk lewat rute dan tidak diubah; body hanya
// membawa entri koreksi BARU. Nomor transaksi (prefix CE) dan keterangan baris
// ("Correcting {no}: {reason} - {keterangan}") disusun oleh backend.
data class CreateCorrectingEntryRequest(
    val entryDate: String,
    val reason: String,
    val lines: List<JournalLine>,
)
