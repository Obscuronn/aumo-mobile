package com.aumomobile.app.journalentry

import com.aumomobile.app.network.ApiClient
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType

class JournalApi(
    private val client: HttpClient = ApiClient.client,
) {
    // Dipakai oleh halaman Journal Entry (form input/edit satu entri).
    suspend fun getById(id: Int): HttpResponse = client.get("/api/v1/journal-entry/$id")

    suspend fun create(request: CreateJournalEntryRequest): HttpResponse =
        client.post("/api/v1/journal-entry/create") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }

    suspend fun createCorrecting(
        sourceId: Int,
        request: CreateCorrectingEntryRequest,
    ): HttpResponse =
        client.post("/api/v1/journal-entry/$sourceId/correcting-entry") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }

    suspend fun update(
        id: Int,
        request: UpdateJournalEntryRequest,
    ): HttpResponse =
        client.put("/api/v1/journal-entry/edit/$id") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }

    suspend fun searchDescriptions(query: String): HttpResponse =
        client.get("/api/v1/journal-entry/search-descriptions") {
            parameter("q", query)
        }

    suspend fun nextTransactionNumber(
        journalType: String,
        entryDate: String? = null,
    ): HttpResponse =
        client.get("/api/v1/journal-entry/next-transaction-number") {
            parameter("journalType", journalType)
            if (entryDate != null) parameter("entryDate", entryDate)
        }
}
