package com.aumomobile.app.network

import com.aumomobile.app.crashlog.AppLogger
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.plugin
import io.ktor.client.request.url
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.serialization.gson.gson
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.TimeUnit

// Sempat diganti cookie ASP.NET Identity (lihat riwayat PersistentCookiesStorage
// yang sudah dihapus), lalu diminta dikembalikan ke JWT Bearer. Backend
// sekarang menerbitkan token JWT di response login (field "token") DAN tetap
// menerima cookie untuk web/nextjs — dua mekanisme berjalan berdampingan di
// [Authorize(AuthenticationSchemes = "Identity.Application,Bearer")], jadi
// Android cukup pakai Bearer saja tanpa perlu apa pun dari sisi cookie.
private val AuthPlugin =
    createClientPlugin("AuthPlugin") {
        onRequest { request, _ ->
            val token = SessionManager.token
            if (!token.isNullOrBlank()) {
                request.headers.append(HttpHeaders.Authorization, "Bearer $token")
            }
        }
    }

object ApiClient {
    // HANYA scheme+host, TANPA path. Seluruh endpoint backend berada di bawah
    // prefix "/api/v1", jadi endpoint di setiap ApiX.kt ditulis absolut mulai dari "/"
    // (mis. "/api/v1/auth/login", "/api/v1/periods"). Ktor memperlakukan path yang diawali
    // "/" sebagai path ABSOLUT yang menggantikan path bawaan BASE_URL.
    private const val BASE_URL = "https://aumo.onrender.com"

    // Render free-tier bisa cold start 30-60 detik kalau server sempat tidur.
    // Timeout 10 detik bawaan OkHttp/Ktor terlalu pendek untuk itu — request
    // keburu dianggap gagal (SocketTimeoutException) padahal server sebenarnya
    // cuma masih booting. Nilai ini dipakai di dua lapis (OkHttp engine DAN
    // plugin HttpTimeout) supaya keduanya konsisten memberi waktu cukup.
    private const val NETWORK_TIMEOUT_SECONDS = 45L

    // Batas total satu request, termasuk percobaan ulang saat cold start
    // (6 menit) ditambah percobaan terakhir.
    private const val REQUEST_TIMEOUT_SECONDS = 420L

    private const val FIRST_RETRY_DELAY_MS = 5_000L
    private const val MAX_RETRY_DELAY_MS = 30_000L

    // 429/502/503/504 tanpa JSON berasal dari gateway Render (429 dipakai saat
    // server masih tidur). JSON berarti dijawab
    // aplikasi sendiri (mis. database mati), jadi tetap diperlakukan sebagai error.
    private fun isGatewayError(response: HttpResponse): Boolean =
        response.status.value in GATEWAY_STATUSES &&
            response.contentType()?.withoutParameters() != ContentType.Application.Json

    val client: HttpClient by lazy {
        HttpClient(OkHttp) {
            // expectSuccess = false: Ktor tidak throw untuk status 4xx/5xx,
            // sehingga caller bisa memeriksa status dan membaca body error.
            expectSuccess = false
            install(AuthPlugin)
            install(ContentNegotiation) {
                gson()
            }
            install(Logging) {
                level = LogLevel.INFO
            }
            install(HttpTimeout) {
                requestTimeoutMillis = REQUEST_TIMEOUT_SECONDS * 1000
                connectTimeoutMillis = NETWORK_TIMEOUT_SECONDS * 1000
                socketTimeoutMillis = NETWORK_TIMEOUT_SECONDS * 1000
            }
            engine {
                config {
                    connectTimeout(NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                    readTimeout(NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                    writeTimeout(NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                }
            }
            defaultRequest {
                url(BASE_URL)
            }
        }.also { httpClient ->
            // expectSuccess = false membuat status 4xx/5xx tidak melempar exception,
            // jadi tanpa ini kegagalan HTTP tidak pernah tercatat. Hanya method, path,
            // dan status yang dicatat (tanpa query/body/token).
            httpClient.plugin(HttpSend).intercept { request ->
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
    }
}
