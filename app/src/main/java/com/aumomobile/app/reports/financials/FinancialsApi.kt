package com.aumomobile.app.reports.financials

import com.aumomobile.app.network.ApiClient
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse

class FinancialsApi(
    private val client: HttpClient = ApiClient.client,
) {
    suspend fun getIncomeStatement(): HttpResponse = client.get("/api/v1/reports/income-statement")

    suspend fun getRetainedEarnings(): HttpResponse = client.get("/api/v1/reports/retained-earnings")

    // isPostClosing: laporan Neraca versi post-closing (akun Temporary sudah
    // ditutup) — dipisahkan sebagai query, bukan endpoint terpisah.
    suspend fun getFinancialPosition(isPostClosing: Boolean = false): HttpResponse =
        client.get("/api/v1/reports/statement-of-financial-position") {
            parameter("isPostClosing", isPostClosing)
        }

    suspend fun getCashFlow(): HttpResponse = client.get("/api/v1/reports/statement-of-cash-flow")

    // Read-only, murni dihitung dari Trial Balance — TIDAK ADA entri Closing
    // yang benar-benar tersimpan di database. Endpoint-nya ada di bawah route
    // "/api/v1/reports/journals" backend (satu grup dengan General Journal/Adjusting
    // Entries, lihat reports.journals.JournalReportApi), bukan endpoint
    // "closing-journal" tersendiri seperti dugaan awal saya.
    suspend fun getClosingEntries(): HttpResponse = client.get("/api/v1/reports/journals/closing")
}
