package com.aumomobile.app.reports.worksheet

internal fun accountCells(row: WorksheetRow): List<String> =
    listOf(
        row.accountName,
        fmt(row.tbDebit),
        fmt(row.tbCredit),
        fmt(row.adjDebit),
        fmt(row.adjCredit),
        fmt(row.adjTbDebit),
        fmt(row.adjTbCredit),
        fmt(row.isDebit),
        fmt(row.isCredit),
        fmt(row.bsDebit),
        fmt(row.bsCredit),
    )

internal fun totalCells(totals: WorksheetTotals): List<String> =
    listOf(
        "Total",
        fmt(totals.tbDebit),
        fmt(totals.tbCredit),
        fmt(totals.adjDebit),
        fmt(totals.adjCredit),
        fmt(totals.adjTbDebit),
        fmt(totals.adjTbCredit),
        fmt(totals.isDebit),
        fmt(totals.isCredit),
        fmt(totals.bsDebit),
        fmt(totals.bsCredit),
    )

// Plug: Laba Bersih menambah sisi Debit L/R (menyeimbangkan L/R yang
// lebih besar di Kredit) dan sisi Kredit Neraca (menyeimbangkan Neraca
// yang lebih besar di Debit).
internal fun netIncomeCells(totals: WorksheetTotals): List<String> {
    val netIncome = totals.netIncome
    val isPositive = netIncome >= 0
    return listOf(
        if (isPositive) "Laba Bersih" else "Rugi Bersih",
        "",
        "",
        "",
        "",
        "",
        "",
        if (isPositive) fmt(netIncome) else "",
        if (!isPositive) fmt(-netIncome) else "",
        if (!isPositive) fmt(-netIncome) else "",
        if (isPositive) fmt(netIncome) else "",
    )
}

internal fun finalTotalCells(totals: WorksheetTotals): List<String> {
    val netIncome = totals.netIncome
    val isPositive = netIncome >= 0
    return listOf(
        "Total Akhir",
        "",
        "",
        "",
        "",
        fmt(totals.adjTbDebit),
        fmt(totals.adjTbCredit),
        fmt(totals.isDebit + (if (isPositive) netIncome else 0.0)),
        fmt(totals.isCredit + (if (!isPositive) -netIncome else 0.0)),
        fmt(totals.bsDebit + (if (!isPositive) -netIncome else 0.0)),
        fmt(totals.bsCredit + (if (isPositive) netIncome else 0.0)),
    )
}
