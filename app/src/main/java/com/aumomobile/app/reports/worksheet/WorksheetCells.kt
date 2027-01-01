package com.aumomobile.app.reports.worksheet

import com.aumomobile.app.core.CurrencyFormatter

internal val columnHeaders =
    listOf(
        "Akun",
        "TB Debit",
        "TB Kredit",
        "Adj Debit",
        "Adj Kredit",
        "Adj.TB Debit",
        "Adj.TB Kredit",
        "L/R Debit",
        "L/R Kredit",
        "Neraca Debit",
        "Neraca Kredit",
    )

internal fun fmt(value: Double): String = if (value == 0.0) "" else CurrencyFormatter.format(value)
