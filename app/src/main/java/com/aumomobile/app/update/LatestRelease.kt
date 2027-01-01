package com.aumomobile.app.update

import com.aumomobile.app.BuildConfig
import com.aumomobile.app.crashlog.AppLogger
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

private const val GITHUB_USER = "Obscuronn"
private const val GITHUB_REPO = "aumo-mobile"

// Mengembalikan rilis yang lebih baru dari versi terpasang, atau null.
internal fun fetchNewerRelease(client: OkHttpClient): PendingUpdate? {
    val request =
        Request
            .Builder()
            .url("https://api.github.com/repos/$GITHUB_USER/$GITHUB_REPO/releases/latest")
            .header("User-Agent", "AumoFinance-AutoUpdater")
            .build()
    return client.newCall(request).execute().use { response ->
        if (!response.isSuccessful) {
            AppLogger.warn(AppUpdateService.TAG, "Cek update gagal: HTTP ${response.code}")
            return@use null
        }
        val body = response.body?.string() ?: return@use null
        parseNewerRelease(JSONObject(body))
    }
}

private fun parseNewerRelease(json: JSONObject): PendingUpdate? {
    val rawTag = json.optString("tag_name", "")
    val latestVersion = if (rawTag.startsWith("v", ignoreCase = true)) rawTag.substring(1) else rawTag
    val currentVersion = BuildConfig.VERSION_NAME
    AppLogger.info(AppUpdateService.TAG, "Cek update: terpasang v$currentVersion, terbaru v$latestVersion")
    if (compareVersions(latestVersion, currentVersion) <= 0) return null

    val assets = json.optJSONArray("assets") ?: return null
    val apkUrl = findApkUrl(assets)
    if (apkUrl.isNullOrBlank()) {
        AppLogger.warn(AppUpdateService.TAG, "Rilis v$latestVersion tidak punya berkas .apk.")
        return null
    }
    return PendingUpdate(latestVersion, apkUrl)
}

private fun findApkUrl(assets: JSONArray): String? {
    for (i in 0 until assets.length()) {
        val asset = assets.getJSONObject(i)
        if (asset.optString("name", "").endsWith(".apk", ignoreCase = true)) {
            return asset.optString("browser_download_url", "")
        }
    }
    return null
}
