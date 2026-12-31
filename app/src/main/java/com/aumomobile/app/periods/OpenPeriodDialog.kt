package com.aumomobile.app.periods

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontWeight
import com.aumomobile.app.ui.theme.AumoColors

/**
 * Dialog "Open New Period" dengan dua kondisi:
 * - hasExistingPermanentAccounts == false: belum pernah ada akun Cash/Bank &
 *   Retained Earnings sama sekali -> form daftar akun baru + saldo awal
 *   (mode CreateNew).
 * - hasExistingPermanentAccounts == true: sudah ada -> user MEMILIH akun
 *   Cash, Bank, dan Retained Earnings mana yang dilanjutkan dari
 *   availableCashAndBankAccounts / availableRetainedEarningsAccounts (mode
 *   LoadExisting). Backend tidak lagi mengirim saldo carry-forward di sini —
 *   saldo berjalan otomatis mengikuti saldo ledger akun yang dipilih.
 */
@Composable
fun OpenPeriodDialog(
    info: OpenPeriodInfoResponse,
    onDismiss: () -> Unit,
    onSubmit: (CreatePeriodRequest) -> Unit,
) {
    val form = remember { OpenPeriodFormState(info.hasExistingPermanentAccounts) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AumoColors.Surface,
        title = { Text("Open New Period", color = AumoColors.TextPrimary, fontWeight = FontWeight.Bold) },
        text = { OpenPeriodFields(info, form) },
        confirmButton = {
            TextButton(onClick = { form.buildRequest()?.let(onSubmit) }) {
                Text("Open", color = AumoColors.Good, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AumoColors.TextSecondary)
            }
        },
    )
}
