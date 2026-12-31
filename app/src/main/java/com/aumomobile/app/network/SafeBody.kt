package com.aumomobile.app.network

import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@PublishedApi
internal val GATEWAY_STATUSES = setOf(429, 502, 503, 504)

/** Server sementara menolak atau belum siap. Pesannya aman ditampilkan ke user. */
class ServerBusyException(
    val status: Int,
    val retryAfterSeconds: Long?,
    // true = server masih bangun; AppLogger tidak mencatatnya.
    val coldStart: Boolean = false,
) : IllegalStateException(serverBusyMessage(status, retryAfterSeconds, coldStart))

private fun serverBusyMessage(
    status: Int,
    retryAfterSeconds: Long?,
    coldStart: Boolean,
): String {
    val wait = retryAfterSeconds?.takeIf { it > 0 }?.let { "$it detik" } ?: "beberapa saat"
    return if (status == 429 && !coldStart) {
        "Terlalu banyak permintaan. Coba lagi dalam $wait. (429)"
    } else {
        "Server belum siap. Coba lagi dalam $wait. ($status)"
    }
}

/**
 * Memastikan HttpResponse bertipe JSON sebelum deserialization.
 * Jika server mengembalikan HTML (misal: halaman gateway Render saat cold-start),
 * dilempar IllegalStateException dengan pesan deskriptif, bukan
 * NoTransformationFoundException yang membingungkan.
 *
 * Pembacaan teks error dilakukan di Dispatchers.IO agar tidak membebani Main thread.
 * Deserialisasi Gson oleh Ktor sendiri sudah berjalan di Dispatchers.IO.
 */
suspend inline fun <reified T> HttpResponse.safeBody(): T {
    val type = this.contentType()?.withoutParameters()
    // 429/502/503/504 tanpa JSON berasal dari gateway, proxy, atau pembatas request,
    // bukan dari logika aplikasi. 429 JSON (akun terkunci) tetap diparse seperti biasa.
    if (type != ContentType.Application.Json && this.status.value in GATEWAY_STATUSES) {
        throw ServerBusyException(this.status.value, this.headers[HttpHeaders.RetryAfter]?.toLongOrNull())
    }
    if (type != null && type != ContentType.Application.Json) {
        val text = withContext(Dispatchers.IO) { this@safeBody.bodyAsText() }
        val shortText = if (text.length > 150) text.take(150) + "..." else text
        throw IllegalStateException("Server returned non-JSON response (${this.status.value}): $shortText")
    }
    return this.body<T>()
}
