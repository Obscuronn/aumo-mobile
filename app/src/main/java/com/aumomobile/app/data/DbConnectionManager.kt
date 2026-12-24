package com.aumomobile.app.data

import com.aumomobile.app.network.ServerBusyException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Satu-satunya sumber kebenaran status koneksi ke backend Render. Tidak terikat
 * lifecycle Activity/Screen mana pun, termasuk heartbeat-nya.
 */
object DbConnectionManager {
    private val _isDbConnected = MutableStateFlow(false)
    val isDbConnected: StateFlow<Boolean> = _isDbConnected.asStateFlow()

    // Jeda percobaan ulang digandakan tiap gagal: 3, 6, 12, 24, 48, lalu 60 detik.
    private const val RETRY_DELAY_MS = 3_000L
    private const val MAX_RETRY_DELAY_MS = 60_000L

    // HTTP 429: server meminta berhenti mengirim request, jadi jeda minimal lebih panjang.
    private const val RATE_LIMIT_DELAY_MS = 30_000L

    // Render menidurkan server free-tier setelah ~15 menit tanpa traffic.
    private const val HEARTBEAT_INTERVAL_MS = 10 * 60 * 1000L

    // Scope sendiri supaya heartbeat tetap berjalan walau user berpindah Activity.
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var heartbeatJob: Job? = null

    // Hanya satu loop percobaan yang boleh berjalan pada satu waktu.
    private val retryLock = Mutex()

    /** Mencoba terus sampai tersambung. Tidak melakukan apa pun bila sudah hijau. */
    suspend fun ensureConnected(onPingDb: suspend () -> Unit) {
        if (_isDbConnected.value) return
        retryLock.withLock {
            if (!_isDbConnected.value) connectWithRetry(onPingDb)
        }
    }

    /** Heartbeat berkala, sekali per proses aplikasi. Aman dipanggil berulang. */
    fun startHeartbeat(onPingDb: suspend () -> Unit) {
        if (heartbeatJob?.isActive == true) return

        heartbeatJob =
            scope.launch {
                while (true) {
                    delay(HEARTBEAT_INTERVAL_MS)
                    retryLock.withLock { connectWithRetry(onPingDb) }
                }
            }
    }

    private suspend fun connectWithRetry(onPingDb: suspend () -> Unit) {
        var backoff = RETRY_DELAY_MS
        do {
            _isDbConnected.value = false // KUNING berkedip (proses connecting)

            try {
                onPingDb()
                _isDbConnected.value = true // HIJAU hanya setelah respon resmi diterima
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                delay(waitAfter(e, backoff))
                backoff = (backoff * 2).coerceAtMost(MAX_RETRY_DELAY_MS)
            }
            // Bisa juga sudah ditandai tersambung oleh request lain selama menunggu.
        } while (!_isDbConnected.value)
    }

    private fun waitAfter(
        error: Exception,
        backoff: Long,
    ): Long {
        if (error !is ServerBusyException || error.status != 429) return backoff
        val retryAfter = (error.retryAfterSeconds ?: 0L) * 1000
        return maxOf(backoff, retryAfter, RATE_LIMIT_DELAY_MS)
    }

    /** Dipanggil begitu sebuah request ke backend terbukti berhasil. */
    fun markConnected() {
        _isDbConnected.value = true
    }

    /** Dipanggil saat terjadi network failure/timeout di halaman mana pun. */
    fun setDisconnected() {
        _isDbConnected.value = false
    }
}
