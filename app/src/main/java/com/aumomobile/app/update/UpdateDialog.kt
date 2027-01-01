package com.aumomobile.app.update

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.DialogProperties

@Composable
internal fun UpdateDialog(
    version: String,
    onDownload: () -> Unit,
    onLater: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
        title = { Text("Update tersedia") },
        text = { Text("Versi v$version sudah tersedia. Unduh sekarang?") },
        confirmButton = { TextButton(onClick = onDownload) { Text("Unduh") } },
        dismissButton = { TextButton(onClick = onLater) { Text("Nanti") } },
    )
}
