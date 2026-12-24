package core

import kotlinx.browser.window

data class AppEnvConfig(
    val publicBackendUrl: String? = null,
    val appVersion: String = "0.0.0",
    val backendUrl: String? = null,
)

object AppEnv {
    private fun readJsEnv(key: String): String? =
        (js("globalThis.__AUMO_ENV__?.[key] ?? null") as? String)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

    val current: AppEnvConfig by lazy {
        AppEnvConfig(
            publicBackendUrl = readJsEnv("PUBLIC_BACKEND_URL"),
            appVersion = readJsEnv("VITE_APP_VERSION") ?: "0.0.0",
            backendUrl = readJsEnv("VITE_BACKEND_URL"),
        )
    }

    val publicBackendUrl: String? get() = current.publicBackendUrl
    val appVersion: String get() = current.appVersion
    val backendUrl: String? get() = current.backendUrl

    fun resolveBackendUrl(): String {
        val proto = window.location.protocol
        if (proto == "http:" || proto == "https:") return ""
        return (backendUrl ?: publicBackendUrl ?: "http://127.0.0.1:5000")
            .trimEnd('/')
    }
}
