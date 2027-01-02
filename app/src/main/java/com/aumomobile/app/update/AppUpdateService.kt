package com.aumomobile.app.update

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.aumomobile.app.BuildConfig
import com.aumomobile.app.crashlog.AppLogger
import okhttp3.OkHttpClient
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

data class PendingUpdate(
    val version: String,
    val apkUrl: String,
    val sizeBytes: Long = 0,
    val releaseDate: String = "",
    val notes: String = "",
)

object AppUpdateService {
    internal const val TAG = "AppUpdateService"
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

    /** Cek manual: tetap jalan walau sakelar otomatis mati; hasil dikirim di main thread. */
    fun checkManually(onResult: (UpdateState) -> Unit) {
        if (BuildConfig.DEBUG) {
            onResult(UpdateState.Failed("Cek pembaruan tidak tersedia pada build debug."))
            return
        }
        executor.execute {
            val state =
                try {
                    fetchNewerRelease(httpClient)
                } catch (e: Exception) {
                    AppLogger.error(TAG, "Cek update gagal", e)
                    UpdateState.Failed("Periksa koneksi internet.")
                }
            mainHandler.post { onResult(state) }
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
                val state = fetchNewerRelease(httpClient)
                if (state is UpdateState.Available) publish(state.update)
            } catch (e: Exception) {
                AppLogger.error(TAG, "Cek update gagal", e)
            } finally {
                isChecking.set(false)
            }
        }
    }
}
