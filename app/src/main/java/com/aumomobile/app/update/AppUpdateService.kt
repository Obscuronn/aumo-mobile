package com.aumomobile.app.update

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.aumomobile.app.BuildConfig
import com.aumomobile.app.crashlog.AppLogger
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

data class PendingUpdate(
    val version: String,
    val apkUrl: String,
)

object AppUpdateService {
    private const val TAG = "AppUpdateService"
    private const val GITHUB_USER = "Obscuronn"
    private const val GITHUB_REPO = "aumo-mobile"
    private const val CHECK_TIMEOUT_SECONDS = 8L

    const val PREFS_NAME = "aumo_update_prefs"
    const val KEY_AUTO_UPDATE_ENABLED = "auto_update_enabled"

    // Batas waktu pendek: cek update harus cepat selesai atau dilewati.
    private val httpClient = OkHttpClient.Builder().callTimeout(CHECK_TIMEOUT_SECONDS, TimeUnit.SECONDS).build()
    private val mainHandler = Handler(Looper.getMainLooper())

    // Update yang menunggu jawaban user. Diakses hanya dari main thread.
    var pendingUpdate: PendingUpdate? = null
        private set
    var onUpdateAvailable: (() -> Unit)? = null
    private val executor = Executors.newSingleThreadExecutor()

    // Cegah cek ganda dalam satu proses (mis. Splash dibuat ulang saat rotasi layar).
    private val isChecking = AtomicBoolean(false)

    fun clearPendingUpdate() {
        pendingUpdate = null
    }

    private fun publish(update: PendingUpdate) {
        mainHandler.post {
            pendingUpdate = update
            onUpdateAvailable?.invoke()
        }
    }

    fun checkForUpdate(context: Context) {
        if (BuildConfig.DEBUG) {
            AppLogger.info(TAG, "Lewati cek update: build debug.")
            return
        }

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_AUTO_UPDATE_ENABLED, true)) {
            AppLogger.info(TAG, "Lewati cek update: sakelar Auto-Update dimatikan user.")
            return
        }

        if (!isChecking.compareAndSet(false, true)) return

        executor.execute {
            try {
                val request =
                    Request
                        .Builder()
                        .url("https://api.github.com/repos/$GITHUB_USER/$GITHUB_REPO/releases/latest")
                        .header("User-Agent", "AumoFinance-AutoUpdater")
                        .build()

                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        AppLogger.warn(TAG, "Cek update gagal: HTTP ${response.code}")
                        return@use
                    }
                    val body = response.body?.string() ?: return@use
                    val json = JSONObject(body)

                    val rawTag = json.optString("tag_name", "")
                    val latestVersion = if (rawTag.startsWith("v", ignoreCase = true)) rawTag.substring(1) else rawTag
                    val currentVersion = BuildConfig.VERSION_NAME

                    AppLogger.info(TAG, "Cek update: terpasang v$currentVersion, terbaru v$latestVersion")

                    if (compareVersions(latestVersion, currentVersion) > 0) {
                        val assets = json.optJSONArray("assets") ?: return@use
                        var apkUrl: String? = null
                        for (i in 0 until assets.length()) {
                            val asset = assets.getJSONObject(i)
                            val fileName = asset.optString("name", "")
                            if (fileName.endsWith(".apk", ignoreCase = true)) {
                                apkUrl = asset.optString("browser_download_url", "")
                                break
                            }
                        }
                        if (!apkUrl.isNullOrBlank()) {
                            publish(PendingUpdate(latestVersion, apkUrl))
                        } else {
                            AppLogger.warn(TAG, "Rilis v$latestVersion tidak punya berkas .apk.")
                        }
                    }
                }
            } catch (e: Exception) {
                AppLogger.error(TAG, "Cek update gagal", e)
            } finally {
                isChecking.set(false)
            }
        }
    }

    private fun compareVersions(
        a: String,
        b: String,
    ): Int {
        val partsA = a.split(".").mapNotNull { it.toIntOrNull() }
        val partsB = b.split(".").mapNotNull { it.toIntOrNull() }
        val maxLen = maxOf(partsA.size, partsB.size)
        for (i in 0 until maxLen) {
            val partA = partsA.getOrElse(i) { 0 }
            val partB = partsB.getOrElse(i) { 0 }
            if (partA != partB) return partA.compareTo(partB)
        }
        return 0
    }
}
