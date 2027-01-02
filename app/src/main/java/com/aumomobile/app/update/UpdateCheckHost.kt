package com.aumomobile.app.update

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/** Menyimpan status popup dan menghubungkannya dengan cek serta unduhan. */
@Composable
internal fun UpdateCheckHost(onDismiss: () -> Unit) {
    val context = LocalContext.current.applicationContext
    var state by remember { mutableStateOf<UpdateState>(UpdateState.Idle) }

    UpdateCheckPopup(
        state = state,
        onCheck = {
            state = UpdateState.Checking
            AppUpdateService.checkManually { state = it }
        },
        onDownload = { update ->
            if (ApkInstaller.canInstall(context)) {
                ApkInstaller.download(context, update)
                onDismiss()
            } else {
                ApkInstaller.openInstallPermission(context)
            }
        },
        // Status Finished baru dipakai setelah progres unduhan (butir 5) tersambung.
        onInstall = onDismiss,
        onDismiss = onDismiss,
    )
}
