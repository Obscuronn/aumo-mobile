package com.aumomobile.app.crashlog

import android.content.Context
import android.util.Log
import com.aumomobile.app.network.ServerBusyException
import kotlinx.coroutines.CancellationException

// Pencatat log terpusat. Semua error (crash, kegagalan HTTP, exception yang
// "ditelan" try/catch) ditulis ke satu berkas agar tampil di halaman Log.
// Penulisan berkas ada di LogStore.
object AppLogger {
    const val EMPTY_MESSAGE = "Belum ada log."

    fun init(context: Context) = LogStore.init(context)

    fun info(
        tag: String,
        message: String,
    ) {
        Log.i(tag, message)
        LogStore.enqueue("INFO", tag, message, null)
    }

    fun warn(
        tag: String,
        message: String,
    ) {
        Log.w(tag, message)
        LogStore.enqueue("WARN", tag, message, null)
    }

    fun error(
        tag: String,
        message: String,
        throwable: Throwable? = null,
    ) {
        // Pembatalan coroutine bukan error.
        if (throwable is CancellationException) return
        // Cold start server juga bukan error.
        if (throwable is ServerBusyException && throwable.coldStart) return
        Log.e(tag, message, throwable)
        LogStore.enqueue("ERROR", tag, message, throwable)
    }

    /**
     * Khusus crash tak tertangani (dipanggil CrashLogHandler). Ditulis SINKRON di
     * thread pemanggil karena proses akan segera dimatikan; penulisan lewat antrean
     * latar bisa belum selesai saat proses mati sehingga log crash hilang.
     */
    fun fatal(
        tag: String,
        message: String,
        throwable: Throwable? = null,
    ) {
        Log.e(tag, message, throwable)
        LogStore.writeNow(System.currentTimeMillis(), "ERROR", tag, message, throwable)
    }

    fun read(): String = LogStore.read()

    fun clear() = LogStore.clear()
}
