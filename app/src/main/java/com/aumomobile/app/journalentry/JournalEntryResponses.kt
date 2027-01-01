package com.aumomobile.app.journalentry

data class JournalEntryDetail(
    val id: Int,
    val transactionNumber: String,
    val journalType: String,
    val entryDate: String,
    val createdAt: String,
    val updatedAt: String?,
    val isLocked: Boolean,
    val lines: List<JournalEntryDetailLine>,
)

data class JournalEntryDetailLine(
    val id: Int,
    val accountId: Int,
    val lineDescription: String?,
    val debit: Double,
    val credit: Double,
    val lineOrder: Int,
)

data class JournalEntryDetailResponse(
    val success: Boolean,
    val entry: JournalEntryDetail?,
)

data class CreateJournalEntryResponse(
    val success: Boolean,
    val message: String,
    val entryId: Int?,
    val transactionNumber: String?,
)

data class SimpleApiResponse(
    val success: Boolean,
    val message: String,
)

data class NextTransactionNumberResponse(
    val success: Boolean,
    val transactionNumber: String,
)
