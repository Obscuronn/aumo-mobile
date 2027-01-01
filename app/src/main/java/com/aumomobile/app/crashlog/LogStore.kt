package com.aumomobile.app.crashlog

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Callable
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException

// Penulisan berkas dilakukan di satu thread latar (writer), BUKAN di thread
// pemanggil, supaya UI tidak tersendat ketika banyak error beruntun.
internal object LogStore {
    private const val FILE_NAME = "crash_log.txt"
    private const val MAX_BYTES = 200_000L

    @Volatile
    private var logFile: File? = null

    // Menjaga akses berkas (writer, fatal, read, clear) dan timeFormat
    // (SimpleDateFormat tidak thread-safe).
    private val lock = Any()
    private val timeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    private val writer: ExecutorService =
        Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "AppLogger-writer").apply { isDaemon = true }
        }

    fun init(context: Context) {
        logFile = File(context.applicationContext.filesDir, FILE_NAME)
    }

    // read() dan clear() melewati antrean yang sama supaya log yang baru saja
    // dicatat sudah tertulis (dan tidak muncul kembali setelah clear()).
    fun read(): String =
        onWriter {
            synchronized(lock) {
                val file = logFile
                if (file != null && file.exists() && file.length() > 0) file.readText() else AppLogger.EMPTY_MESSAGE
            }
        }

    fun clear() {
        onWriter {
            synchronized(lock) {
                logFile?.let { if (it.exists()) it.writeText("") }
            }
        }
    }

    private fun <T> onWriter(block: () -> T): T =
        try {
            writer.submit(Callable { block() }).get()
        } catch (_: RejectedExecutionException) {
            block()
        }

    fun enqueue(
        level: String,
        tag: String,
        message: String,
        throwable: Throwable?,
    ) {
        // Waktu dicatat saat kejadian, bukan saat berkas ditulis.
        val timestamp = System.currentTimeMillis()
        try {
            writer.execute { writeNow(timestamp, level, tag, message, throwable) }
        } catch (_: RejectedExecutionException) {
            // Jangan biarkan logging itu sendiri menyebabkan crash tambahan.
        }
    }

    fun writeNow(
        timestamp: Long,
        level: String,
        tag: String,
        message: String,
        throwable: Throwable?,
    ) {
        try {
            synchronized(lock) {
                val file = logFile ?: return
                val time = timeFormat.format(Date(timestamp))
                val trace = throwable?.let { "\n${it.stackTraceToString()}" }.orEmpty()
                // Batasi ukuran berkas: buang separuh bagian lama bila melewati batas.
                if (file.exists() && file.length() > MAX_BYTES) {
                    val text = file.readText()
                    file.writeText(text.substring(text.length / 2))
                }
                file.appendText("\n[$time] $level/$tag: $message$trace\n")
            }
        } catch (_: Exception) {
            // Jangan biarkan logging itu sendiri menyebabkan crash tambahan.
        }
    }
}
