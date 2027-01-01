package com.aumomobile.app.reports.financials

import com.google.gson.annotations.SerializedName

data class ClosingEntriesLine(
    val referenceNumber: Int,
    val accountName: String,
    val debit: Double,
    val credit: Double,
)

data class ClosingEntriesGroup(
    val description: String,
    val lines: List<ClosingEntriesLine>,
    val totalDebit: Double,
    val totalCredit: Double,
)

data class ClosingEntriesData(
    val netIncome: Double,
    val retainedEarningsAccountName: String,
    val groups: List<ClosingEntriesGroup>,
)

data class ClosingEntriesReport(
    val success: Boolean,
    val hasPeriodSelected: Boolean,
    val selectedPeriodName: String?,
    // Nullable: Gson tidak memakai nilai default Kotlin, jadi field yang tidak dikirim = null.
    val isPeriodClosed: Boolean? = null,
    @SerializedName("closingJournal")
    val closingEntries: ClosingEntriesData?,
)
