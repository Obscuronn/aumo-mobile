package com.aumomobile.app.periods

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Calendar

internal class OpenPeriodFormState(
    val hasExisting: Boolean,
) {
    private val now = Calendar.getInstance()
    var month by mutableStateOf((now.get(Calendar.MONTH) + 1).toString())
    var year by mutableStateOf(now.get(Calendar.YEAR).toString())

    var selectedCashAccount by mutableStateOf<AvailableAccount?>(null)
    var selectedBankAccount by mutableStateOf<AvailableAccount?>(null)
    var selectedRetainedAccount by mutableStateOf<AvailableAccount?>(null)

    var cashCode by mutableStateOf("")
    var cashName by mutableStateOf("")
    var cashBalance by mutableStateOf("")
    var bankCode by mutableStateOf("")
    var bankName by mutableStateOf("")
    var bankBalance by mutableStateOf("")
    var retainedCode by mutableStateOf("")
    var retainedName by mutableStateOf("")

    // Pesan validasi lokal — sebelumnya tombol "Open" diam saja bila ada field kosong.
    var errorText by mutableStateOf<String?>(null)
}
