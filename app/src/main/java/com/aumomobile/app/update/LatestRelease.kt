package com.aumomobile.app.update

import com.aumomobile.app.BuildConfig
import com.aumomobile.app.crashlog.AppLogger
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

private const val GITHUB_USER = "Obscuronn"
private const val GITHUB_REPO = "aumo-mobile"

// Mengembalikan status Available, UpToDate, atau Failed.
internal fun fetchNewerRelease(client: OkHttpClient): UpdateState {
    val request =
        Request
            .Builder()
            .url("https://api.github.com/repos/$GITHUB_USER/$GITHUB_REPO/releases/latest")
            .header("User-Agent", "AumoFinance-AutoUpdater")
            .build()
    return client.newCall(request).execute().use { response ->
        if (!response.isSuccessful) {
            AppLogger.warn(AppUpdateService.TAG, "Cek update gagal: HTTP ${response.code}")
            return@use UpdateState.Failed("Server menjawab HTTP ${response.code}.")
        }
        val body = response.body?.string() ?: return@use UpdateState.Failed("Jawaban server kosong.")
        parseNewerRelease(JSONObject(body))
    }
}

private fun parseNewerRelease(json: JSONObject): UpdateState {
    val rawTag = json.optString("tag_name", "")
    val latestVersion = rawTag.removePrefix("v").removePrefix("V")
    val currentVersion = BuildConfig.VERSION_NAME
    AppLogger.info(AppUpdateService.TAG, "Cek update: terpasang v$currentVersion, terbaru v$latestVersion")
    if (compareVersions(latestVersion, currentVersion) <= 0) return UpdateState.UpToDate

    val apk = json.optJSONArray("assets")?.let { findApk(it) }
    val apkUrl = apk?.optString("browser_download_url", "")
    if (apkUrl.isNullOrBlank()) {
        AppLogger.warn(AppUpdateService.TAG, "Rilis v$latestVersion tidak punya berkas .apk.")
        return UpdateState.Failed("Rilis v$latestVersion tidak memiliki berkas APK.")
    }
    return UpdateState.Available(
        PendingUpdate(
            version = latestVersion,
            apkUrl = apkUrl,
            sizeBytes = apk.optLong("size"),
            releaseDate = json.optString("published_at", "").take(10),
            notes = json.optString("body", "").takeUnless { it == "null" }.orEmpty(),
        ),
    )
}

private fun findApk(assets: JSONArray): JSONObject? =
    (0 until assets.length())
        .map { assets.getJSONObject(it) }
        .firstOrNull { it.optString("name", "").endsWith(".apk", ignoreCase = true) }
