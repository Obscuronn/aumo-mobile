package com.aumomobile.app.update

/** Status popup cek pembaruan manual. */
sealed interface UpdateState {
    data object Idle : UpdateState

    data object Checking : UpdateState

    data class Available(
        val update: PendingUpdate,
    ) : UpdateState

    data class Downloading(
        val downloadedBytes: Long,
        val totalBytes: Long,
    ) : UpdateState

    data object Finished : UpdateState

    data object UpToDate : UpdateState

    data class Failed(
        val reason: String,
    ) : UpdateState
}
