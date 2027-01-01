package com.aumomobile.app.periods

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aumomobile.app.crashlog.AppLogger
import com.aumomobile.app.data.DbConnectionManager
import com.aumomobile.app.network.SingleFlight
import com.aumomobile.app.network.safeBody
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// State Compose (mutableStateOf), bukan LiveData.
class PeriodsViewModel : ViewModel() {
    internal val api = PeriodsApi()

    var periods: List<Period> by mutableStateOf(emptyList())
        private set
    var selectedPeriodId: Int? by mutableStateOf(null)
        private set

    // Non-null berarti dialog "Open New Period" sedang ditampilkan; isinya
    // memberi tahu kondisi mana yang berlaku (belum/sudah pernah ada periode
    // yang ditutup) dan daftar akun yang tersedia untuk kondisi kedua.
    var openPeriodInfo: OpenPeriodInfoResponse? by mutableStateOf(null)
        internal set

    // Pesan sukses/gagal terakhir dari backend, ditampilkan sebagai Snackbar lalu
    // dibersihkan lewat clearSnackbar() — supaya kegagalan (mis. "period already
    // exists") terlihat oleh pengguna.
    var snackbarMessage: String? by mutableStateOf(null)
        internal set

    // Mencegah double-tap pada tombol "Open" yang memicu dua POST sekaligus.
    var isSubmitting: Boolean by mutableStateOf(false)
        internal set

    // Menjaga satu pemuatan daftar periode pada satu waktu (lihat SingleFlight).
    private val loadFlight = SingleFlight()

    // force = false: diabaikan bila pemuatan sebelumnya masih berjalan, sebab
    // onCreate dan onResume sama-sama memanggil load() sehingga tanpa ini setiap
    // pembukaan layar mengirim dua request identik. force = true: dipakai setelah
    // data berubah (open/select/close); request lama dibatalkan supaya respons
    // lama tidak menimpa respons baru.
    fun load(force: Boolean = false) {
        loadFlight.launch(viewModelScope, replace = force) {
            try {
                val response = api.list()
                val body = response.safeBody<PeriodsResponse>()
                periods = body.periods
                selectedPeriodId = body.selectedPeriodId
                // Request ke backend TERBUKTI berhasil di sini — berarti server Render
                // sudah bangun. Tandai langsung supaya indikator di Home ikut hijau
                // tanpa harus menunggu ping Home selesai sendiri.
                DbConnectionManager.markConnected()
            } catch (t: Throwable) {
                // Pembatalan (load baru menggantikan yang lama, atau sesi berakhir)
                // bukan kegagalan: jangan kosongkan daftar periode.
                if (t is CancellationException) throw t
                AppLogger.error("PeriodsViewModel", "Error tertangkap", t)
                periods = emptyList()
                snackbarMessage = "Gagal memuat periode. Periksa koneksi atau coba lagi."
            }
        }
    }

    fun dismissOpenPeriodDialog() {
        openPeriodInfo = null
    }

    fun clearSnackbar() {
        snackbarMessage = null
    }
}
