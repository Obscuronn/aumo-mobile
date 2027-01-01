package com.aumomobile.app.periods

import androidx.lifecycle.viewModelScope
import com.aumomobile.app.crashlog.AppLogger
import com.aumomobile.app.network.safeBody
import io.ktor.http.isSuccess
import kotlinx.coroutines.launch

// Dipanggil sebelum menampilkan dialog Open New Period, supaya dialog
// tahu harus menampilkan form "daftar akun baru" atau "lanjutkan akun
// lama" — sesuai kondisi belum/sudah pernah ada periode yang ditutup.
internal fun PeriodsViewModel.openNewPeriodDialog() {
    viewModelScope.launch {
        try {
            val response = api.openInfo()
            openPeriodInfo = response.safeBody<OpenPeriodInfoResponse>()
        } catch (t: Throwable) {
            AppLogger.error("PeriodsViewModel", "Error tertangkap", t)
            snackbarMessage = t.message ?: "Network error."
        }
    }
}

// Menandai periode ini sebagai yang sedang di-VIEW (ikon mata di halaman
// Periods) — semua halaman lain (Dashboard, Journal, Laporan) mengikuti
// periode mana yang IsSelected=true, bukan menerima periodId sebagai parameter.
internal fun PeriodsViewModel.select(id: Int) {
    viewModelScope.launch {
        try {
            val response = api.select(id)
            val body = response.safeBody<SimpleApiResponse>()
            if (response.status.isSuccess() && body.success) {
                load(force = true)
            } else {
                snackbarMessage = body.message.ifBlank { "Failed to switch period (HTTP ${response.status.value})." }
            }
        } catch (t: Throwable) {
            AppLogger.error("PeriodsViewModel", "Error tertangkap", t)
            snackbarMessage = t.message ?: "Network error."
        }
    }
}

internal fun PeriodsViewModel.close(id: Int) {
    viewModelScope.launch {
        try {
            val response = api.close(id)
            val body = response.safeBody<SimpleApiResponse>()
            snackbarMessage = body.message
            load(force = true)
        } catch (t: Throwable) {
            AppLogger.error("PeriodsViewModel", "Error tertangkap", t)
            snackbarMessage = t.message ?: "Network error."
        }
    }
}
