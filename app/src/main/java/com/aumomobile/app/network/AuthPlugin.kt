package com.aumomobile.app.network

import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.http.HttpHeaders

// Sempat diganti cookie ASP.NET Identity (lihat riwayat PersistentCookiesStorage
// yang sudah dihapus), lalu diminta dikembalikan ke JWT Bearer. Backend
// sekarang menerbitkan token JWT di response login (field "token") DAN tetap
// menerima cookie untuk web/nextjs — dua mekanisme berjalan berdampingan di
// [Authorize(AuthenticationSchemes = "Identity.Application,Bearer")], jadi
// Android cukup pakai Bearer saja tanpa perlu apa pun dari sisi cookie.
internal val AuthPlugin =
    createClientPlugin("AuthPlugin") {
        onRequest { request, _ ->
            val token = SessionManager.token
            if (!token.isNullOrBlank()) {
                request.headers.append(HttpHeaders.Authorization, "Bearer $token")
            }
        }
    }
