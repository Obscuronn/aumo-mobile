package com.aumomobile.app.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.theme.AumoColors

// Menampilkan pesan singkat (sukses/gagal) sebagai Snackbar di dasar layar.
// Dipanggil di dalam Box yang membungkus layar, di atas isi layar.
// [message] non-null memicu Snackbar; [onConsumed] dipanggil setelah Snackbar
// selesai supaya pesan dibersihkan dari state dan tidak muncul ulang saat
// recomposition.
@Composable
fun BoxScope.SnackbarMessageHost(
    message: String?,
    onConsumed: () -> Unit,
    duration: SnackbarDuration = SnackbarDuration.Long,
) {
    val hostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        if (message != null) {
            hostState.showSnackbar(message = message, duration = duration)
            onConsumed()
        }
    }

    // Gaya sama dengan SnackbarHost React Native: latar SurfaceElevated, garis tepi Border,
    // sudut 4dp, jarak 16dp dari tepi layar (bukan abu-abu terang bawaan Material 3).
    SnackbarHost(
        hostState = hostState,
        modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding(),
    ) { data ->
        val shape = RoundedCornerShape(4.dp)
        Snackbar(
            snackbarData = data,
            modifier = Modifier.padding(16.dp).border(1.dp, AumoColors.Border, shape),
            shape = shape,
            containerColor = AumoColors.SurfaceElevated,
            contentColor = AumoColors.TextPrimary,
            actionColor = AumoColors.TextPrimary,
        )
    }
}
