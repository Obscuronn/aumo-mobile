package com.aumomobile.app.update

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.window.DialogProperties
import com.aumomobile.app.splash.SplashActivity
import com.aumomobile.app.ui.theme.AumoTheme

/**
 * Menampilkan dialog konfirmasi update di layar yang sedang aktif. Splash dilewati
 * karena hanya tampil sebentar dan dipakai untuk prompt biometrik.
 */
object UpdatePrompt : Application.ActivityLifecycleCallbacks {
    private var current: Activity? = null
    private var dialog: ComposeView? = null

    fun init(application: Application) {
        application.registerActivityLifecycleCallbacks(this)
        AppUpdateService.onUpdateAvailable = { showIfPending() }
    }

    private fun showIfPending() {
        val activity = current as? ComponentActivity ?: return
        val update = AppUpdateService.pendingUpdate ?: return
        if (activity is SplashActivity || activity.isFinishing || dialog != null) return

        val view = ComposeView(activity)
        view.setContent {
            AumoTheme {
                AlertDialog(
                    onDismissRequest = {},
                    properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
                    title = { Text("Update tersedia") },
                    text = { Text("Versi v${update.version} sudah tersedia. Unduh sekarang?") },
                    confirmButton = {
                        TextButton(onClick = {
                            removeDialog()
                            val context = activity.applicationContext
                            if (ApkInstaller.canInstall(context)) {
                                AppUpdateService.clearPendingUpdate()
                                ApkInstaller.download(context, update)
                            } else {
                                // Update tetap tertunda, dialog muncul lagi setelah kembali dari Pengaturan.
                                ApkInstaller.openInstallPermission(context)
                            }
                        }) { Text("Unduh") }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            removeDialog()
                            AppUpdateService.clearPendingUpdate()
                        }) { Text("Nanti") }
                    },
                )
            }
        }
        dialog = view
        activity.addContentView(view, ViewGroup.LayoutParams(0, 0))
    }

    private fun removeDialog() {
        val view = dialog ?: return
        dialog = null
        view.disposeComposition()
        (view.parent as? ViewGroup)?.removeView(view)
    }

    override fun onActivityResumed(activity: Activity) {
        current = activity
        showIfPending()
    }

    override fun onActivityPaused(activity: Activity) {
        if (current !== activity) return
        removeDialog()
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
