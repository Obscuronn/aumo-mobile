package com.aumomobile.app.journalentry

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.aumomobile.app.core.CurrencyFormatter
import com.aumomobile.app.ui.theme.AumoColors

/**
 * Kotak input Debit/Kredit dengan pemisah ribuan otomatis: user mengetik
 * digit, tampilan langsung diformat "150.000" — nilai yang dikirim ke
 * backend tetap digit mentah tanpa titik (lihat JournalLineDraft).
 */
@Composable
internal fun ThousandsAmountField(
    label: String,
    rawDigits: String,
    isEditable: Boolean,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(label, color = AumoColors.TextSecondary, fontSize = MaterialTheme.typography.labelSmall.fontSize)
        Spacer(modifier = Modifier.height(2.dp))
        val formatted = CurrencyFormatter.formatDigitsGrouped(rawDigits)
        OutlinedTextField(
            value =
                TextFieldValue(
                    text = formatted,
                    selection =
                        androidx.compose.ui.text
                            .TextRange(formatted.length),
                ),
            onValueChange = { new ->
                val digits = new.text.filter { it.isDigit() }
                onValueChange(digits)
            },
            enabled = isEditable,
            placeholder = { Text("0", color = AumoColors.TextSecondary) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = journalFieldColors(),
            shape = RoundedCornerShape(8.dp),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
