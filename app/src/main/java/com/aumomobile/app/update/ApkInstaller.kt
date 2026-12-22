package com.aumomobile.app.update

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Environment
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.aumomobile.app.crashlog.AppLogger
import java.io.File

/** Mengunduh APK update lewat DownloadManager lalu membuka installer sistem. */
object ApkInstaller {
    private const val TAG = "ApkInstaller"

    fun canInstall(context: Context): Boolean = context.packageManager.canRequestPackageInstalls()

    fun openInstallPermission(context: Context) {
        val intent =
            Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES)
                .setData(Uri.parse("package:${context.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun download(
        context: Context,
        update: PendingUpdate,
    ) {
        try {
            val fileName = "AumoFinance_v${update.version}.apk"
            // Hapus berkas lama bernama sama; DownloadManager gagal bila berkas sudah ada.
            File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName).delete()
            val request =
                DownloadManager.Request(Uri.parse(update.apkUrl)).apply {
                    setTitle("Memperbarui AumoFinance")
                    setDescription("Mengunduh versi v${update.version}...")
                    setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, fileName)
                    setMimeType("application/vnd.android.package-archive")
                }

            val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val downloadId = downloadManager.enqueue(request)

            val receiver =
                object : BroadcastReceiver() {
                    override fun onReceive(
                        ctx: Context?,
                        intent: Intent?,
                    ) {
                        val id = intent?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1) ?: -1
                        if (id == downloadId) {
                            install(context, fileName)
                            try {
                                context.unregisterReceiver(this)
                            } catch (_: Exception) {
                            }
                        }
                    }
                }

            // RECEIVER_EXPORTED diperlukan untuk broadcast sistem di Android 14+.
            ContextCompat.registerReceiver(
                context,
                receiver,
                IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
                ContextCompat.RECEIVER_EXPORTED,
            )
        } catch (e: Exception) {
            AppLogger.error(TAG, "Download/install gagal", e)
        }
    }

    private fun install(
        context: Context,
        fileName: String,
    ) {
        val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName)
        if (!file.exists()) return

        val apkUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val installIntent =
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
        context.startActivity(installIntent)
    }
}
