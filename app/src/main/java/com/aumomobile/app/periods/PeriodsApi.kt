package com.aumomobile.app.periods

import com.aumomobile.app.network.ApiClient
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType

class PeriodsApi(
    private val client: HttpClient = ApiClient.client,
) {
    suspend fun list(): HttpResponse = client.get("/api/v1/periods")

    suspend fun openInfo(): HttpResponse = client.get("/api/v1/periods/open-info")

    suspend fun open(request: CreatePeriodRequest): HttpResponse =
        client.post("/api/v1/periods") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }

    suspend fun select(id: Int): HttpResponse = client.post("/api/v1/periods/select/$id")

    suspend fun clearSelection(): HttpResponse = client.post("/api/v1/periods/clear-selection")

    suspend fun close(id: Int): HttpResponse = client.post("/api/v1/periods/close/$id")
}
