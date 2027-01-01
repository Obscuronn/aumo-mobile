package com.aumomobile.app.reports.journals

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aumomobile.app.core.CurrencyFormatter
import com.aumomobile.app.ui.theme.AumoColors

// Lebar indentasi/tab nomor referensi baris kredit — dipakai juga untuk
// menggeser mundur (backspace) nominal debit sejauh jarak yang sama, supaya
// nominal debit & kredit sengaja tidak sejajar.
private const val CREDIT_INDENT = "        "

// Nama akun + deskripsi (pemisah " - "); nominal tanpa "Rp" (mata uang
// sudah dinyatakan sekali di header halaman). Debit & kredit sama-sama
// rata kanan. Kredit mepet penuh ke tepi; nominal debit sengaja digeser
// mundur (backspace) sejauh lebar CREDIT_INDENT — dicapai dengan spasi
// kosong di akhir teks nominal debit.
@Composable
internal fun JournalLineRow(line: JournalReportLine) {
    val label =
        buildString {
            append(line.referenceNumber).append(" - ").append(line.accountName)
            if (!line.lineDescription.isNullOrBlank()) {
                append(" - ").append(line.lineDescription)
            }
        }
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp)) {
        if (line.debit > 0) {
            Text(
                text = label,
                color = AumoColors.TextPrimary,
                fontSize = MaterialTheme.typography.bodySmall.fontSize,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = CurrencyFormatter.formatBare(line.debit) + CREDIT_INDENT,
                color = AumoColors.TextPrimary,
                fontSize = MaterialTheme.typography.bodySmall.fontSize,
            )
        } else {
            // Kredit: indentasi satu tab (spasi) dari debit, nominal di
            // kolom kanan mepet penuh ke tepi.
            Text(
                text = "$CREDIT_INDENT$label",
                color = AumoColors.TextPrimary,
                fontSize = MaterialTheme.typography.bodySmall.fontSize,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = CurrencyFormatter.formatBare(line.credit),
                color = AumoColors.TextPrimary,
                fontSize = MaterialTheme.typography.bodySmall.fontSize,
            )
        }
    }
}
