package com.aumomobile.app.update

import android.app.Activity
import android.app.AlertDialog
import android.app.Application
import android.os.Bundle
import com.aumomobile.app.splash.SplashActivity

/**
 * Menampilkan dialog konfirmasi update di layar yang sedang aktif. Splash dilewati
 * karena hanya tampil sebentar dan dipakai untuk prompt biometrik.
 */
object UpdatePrompt : Application.ActivityLifecycleCallbacks {
    private var current: Activity? = null
    private var dialog: AlertDialog? = null

    fun init(application: Application) {
        application.registerActivityLifecycleCallbacks(this)
        AppUpdateService.onUpdateAvailable = { showIfPending() }
    }

    private fun showIfPending() {
        val activity = current ?: return
        val update = AppUpdateService.pendingUpdate ?: return
        if (activity is SplashActivity || activity.isFinishing || dialog != null) return

        dialog =
            AlertDialog
                .Builder(activity)
                .setTitle("Update tersedia")
                .setMessage("Versi v${update.version} sudah tersedia. Unduh sekarang?")
                .setCancelable(false)
                .setPositiveButton("Unduh") { _, _ ->
                    dialog = null
                    val context = activity.applicationContext
                    if (ApkInstaller.canInstall(context)) {
                        AppUpdateService.clearPendingUpdate()
                        ApkInstaller.download(context, update)
                    } else {
                        // Update tetap tertunda, dialog muncul lagi setelah kembali dari Pengaturan.
                        ApkInstaller.openInstallPermission(context)
                    }
                }.setNegativeButton("Nanti") { _, _ ->
                    dialog = null
                    AppUpdateService.clearPendingUpdate()
                }.show()
    }

    override fun onActivityResumed(activity: Activity) {
        current = activity
        showIfPending()
    }

    override fun onActivityPaused(activity: Activity) {
        if (current !== activity) return
        dialog?.dismiss()
        dialog = null
        current = null
    }

    override fun onActivityCreated(
        activity: Activity,
        savedInstanceState: Bundle?,
    ) = Unit

    override fun onActivityStarted(activity: Activity) = Unit

    override fun onActivityStopped(activity: Activity) = Unit

    override fun onActivitySaveInstanceState(
        activity: Activity,
        outState: Bundle,
    ) = Unit

    override fun onActivityDestroyed(activity: Activity) = Unit
}
