package com.aumomobile.app.home

import com.aumomobile.app.network.ApiClient
import com.aumomobile.app.network.ServerBusyException
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess

// Ping ke /api/v1/health (anonim, ringan, ikut mengecek database) — bukan ke
// /periods yang butuh login dan mengunduh seluruh daftar periode. Status
// non-2xx WAJIB dianggap gagal: ApiClient memakai expectSuccess = false,
// jadi 502/503/halaman HTML gateway Render saat cold start tidak melempar
// exception sendiri. Tanpa pemeriksaan ini indikator hijau padahal server
// belum siap. Exception dibiarkan naik ke DbConnectionManager untuk di-retry.
internal suspend fun pingBackend() {
    val response = ApiClient.client.get("/api/v1/health")
    if (response.status.value == 429) {
        throw ServerBusyException(429, response.headers[HttpHeaders.RetryAfter]?.toLongOrNull())
    }
    check(response.status.isSuccess()) { "Health check gagal (HTTP ${response.status.value})" }
}
