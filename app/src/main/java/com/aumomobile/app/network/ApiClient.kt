package com.aumomobile.app.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.url
import io.ktor.serialization.gson.gson
import java.util.concurrent.TimeUnit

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
        }.also { it.installResponseGuard() }
    }
}
