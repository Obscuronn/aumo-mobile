package com.aumomobile.app.update

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
internal fun UpdateCheckPopup(
    state: UpdateState,
    onCheck: () -> Unit,
    onDownload: (PendingUpdate) -> Unit,
    onInstall: () -> Unit,
    onDismiss: () -> Unit,
) {
    val action: Pair<String, () -> Unit>? =
        when (state) {
            UpdateState.Idle -> "Cek Pembaruan" to onCheck
            is UpdateState.Available -> "Unduh" to { onDownload(state.update) }
            UpdateState.Finished -> "Pasang" to onInstall
            is UpdateState.Failed -> "Coba Lagi" to onCheck
            else -> null
        }
    val dismissLabel =
        when (state) {
            is UpdateState.Available -> "Nanti"
            is UpdateState.Downloading -> "Batal"
            else -> "Tutup"
        }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pembaruan Aplikasi") },
        text = { UpdateCheckContent(state) },
        confirmButton = {
            action?.let { (label, onClick) -> TextButton(onClick = onClick) { Text(label) } }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(dismissLabel) } },
    )
}
