package com.aumomobile.app.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aumomobile.app.BuildConfig
import com.aumomobile.app.ui.theme.AumoDimens
import java.util.Locale

private fun megabytes(bytes: Long): String = String.format(Locale("id", "ID"), "%.1f MB", bytes / 1_048_576.0)

@Composable
internal fun UpdateCheckContent(state: UpdateState) {
    Column(
        modifier = Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(AumoDimens.SpacingSmall),
    ) {
        Text("Versi terpasang: v${BuildConfig.VERSION_NAME}")
        when (state) {
            UpdateState.Idle -> Unit
            UpdateState.Checking -> {
                Text("Memeriksa...")
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            is UpdateState.Available -> {
                Text("Versi baru: v${state.update.version}")
                Text("Ukuran: ${megabytes(state.update.sizeBytes)}")
                Text("Tanggal rilis: ${state.update.releaseDate}")
                if (state.update.notes.isNotBlank()) Text(state.update.notes)
            }
            is UpdateState.Downloading -> DownloadProgress(state)
            UpdateState.Finished -> Text("Unduhan selesai.")
            UpdateState.UpToDate -> Text("Aplikasi sudah versi terbaru.")
            is UpdateState.Failed -> Text("Gagal memeriksa pembaruan. ${state.reason}")
        }
    }
}

@Composable
private fun DownloadProgress(state: UpdateState.Downloading) {
    val fraction = if (state.totalBytes > 0) state.downloadedBytes.toFloat() / state.totalBytes else 0f
    LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth())
    Text("${megabytes(state.downloadedBytes)} / ${megabytes(state.totalBytes)} (${(fraction * 100).toInt()}%)")
}
