package com.aumomobile.app.network

import android.os.SystemClock
import kotlinx.coroutines.sync.Mutex

/**
 * Membedakan cold start server dari gangguan sungguhan. Status gateway
 * (429/502/503/504) dianggap cold start selama belum berlangsung lebih dari
 * [GRACE_MS]. Lewat dari itu dicatat sebagai error.
 */
object ColdStartGuard {
    private const val GRACE_MS = 360_000L

    // Jeda tanpa status gateway selama ini berarti kejadian baru.
    private const val RESET_MS = 120_000L

    // Percobaan ulang antre satu per satu: Render bisa menolak membangunkan
    // server bila dibanjiri request serentak.
    val wakeLock = Mutex()

    private var firstAt = 0L
    private var lastAt = 0L

    /** Dipanggil pada setiap status gateway. true = masih dalam masa cold start. */
    @Synchronized
    fun onGatewayError(now: Long = SystemClock.elapsedRealtime()): Boolean {
        if (firstAt == 0L || now - lastAt > RESET_MS) firstAt = now
        lastAt = now
        return now - firstAt < GRACE_MS
    }

    /** Dipanggil begitu server menjawab normal. */
    @Synchronized
    fun onServerResponded() {
        firstAt = 0L
    }
}
