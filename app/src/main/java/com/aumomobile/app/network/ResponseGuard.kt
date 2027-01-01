package com.aumomobile.app.network

import com.aumomobile.app.crashlog.AppLogger
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.plugin
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.withLock

private const val FIRST_RETRY_DELAY_MS = 5_000L
private const val MAX_RETRY_DELAY_MS = 30_000L

// 429/502/503/504 tanpa JSON berasal dari gateway Render (429 dipakai saat
// server masih tidur). JSON berarti dijawab
// aplikasi sendiri (mis. database mati), jadi tetap diperlakukan sebagai error.
private fun isGatewayError(response: HttpResponse): Boolean =
    response.status.value in GATEWAY_STATUSES &&
        response.contentType()?.withoutParameters() != ContentType.Application.Json

// expectSuccess = false membuat status 4xx/5xx tidak melempar exception,
// jadi tanpa ini kegagalan HTTP tidak pernah tercatat. Hanya method, path,
// dan status yang dicatat (tanpa query/body/token).
internal fun HttpClient.installResponseGuard() {
    plugin(HttpSend).intercept { request ->
        var call = execute(request)
        var retryDelay = FIRST_RETRY_DELAY_MS
        while (isGatewayError(call.response) && ColdStartGuard.onGatewayError()) {
            // Hanya GET yang diulang, agar data tidak tersimpan ganda.
            if (request.method != HttpMethod.Get) {
                throw ServerBusyException(call.response.status.value, null, coldStart = true)
            }
            val retryAfter = call.response.headers[HttpHeaders.RetryAfter]?.toLongOrNull()
            ColdStartGuard.wakeLock.withLock {
                delay(maxOf(retryDelay, (retryAfter ?: 0L) * 1000).coerceAtMost(MAX_RETRY_DELAY_MS))
                call = execute(request)
            }
            retryDelay = (retryDelay * 2).coerceAtMost(MAX_RETRY_DELAY_MS)
        }
        if (!isGatewayError(call.response)) ColdStartGuard.onServerResponded()
        val status = call.response.status.value
        val path = call.request.url.encodedPath
        if (status >= 400) {
            val message = "${call.request.method.value} $path -> $status"
            if (status >= 500) AppLogger.error("HTTP", message) else AppLogger.warn("HTTP", message)
        }
        // 401 di endpoint terproteksi = token tidak berlaku lagi. Bersihkan
        // sesi, arahkan ke Login, dan hentikan pemanggil (lihat
        // SessionExpiredException) alih-alih membiarkannya mem-parse body kosong.
        if (SessionExpiredHandler.isSessionExpiry(status, path)) {
            SessionExpiredHandler.handle()
            throw SessionExpiredException()
        }
        call
    }
}
