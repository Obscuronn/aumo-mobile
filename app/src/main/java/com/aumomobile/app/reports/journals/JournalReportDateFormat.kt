package com.aumomobile.app.reports.journals

import java.text.SimpleDateFormat
import java.util.Locale

private val inputDateTimeFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
private val displayDateFormat = SimpleDateFormat("dd MMMM yyyy", Locale("in", "ID"))
private val displayTimestampFormat = SimpleDateFormat("dd/MM HH:mm", Locale("in", "ID"))

internal fun formatDateLabel(dateKey: String): String =
    try {
        displayDateFormat.format(inputDateTimeFormat.parse("${dateKey}T00:00:00")!!)
    } catch (e: Exception) {
        dateKey
    }

// Timestamp created/edited, ditaruh compact di sebelah kanan baris nomor
// transaksi (tepat di bawah tanggal entri). Hanya tampilkan "Diubah" jika
// entry pernah diedit (updatedAt beda dari createdAt).
internal fun formatTimestampLabel(entry: JournalReportEntry): String {
    val createdLabel = formatTimestamp(entry.createdAt)
    val updated = entry.updatedAt
    return if (updated != null && updated != entry.createdAt) {
        "Dibuat $createdLabel \u00B7 Diubah ${formatTimestamp(updated)}"
    } else {
        "Dibuat $createdLabel"
    }
}

private fun formatTimestamp(raw: String): String =
    try {
        val normalized = raw.substringBefore(".").let { if (it.length == 10) "${it}T00:00:00" else it }
        displayTimestampFormat.format(inputDateTimeFormat.parse(normalized)!!)
    } catch (e: Exception) {
        raw
    }
