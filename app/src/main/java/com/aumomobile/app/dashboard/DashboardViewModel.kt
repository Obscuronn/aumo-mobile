package com.aumomobile.app.dashboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aumomobile.app.crashlog.AppLogger
import com.aumomobile.app.network.SingleFlight
import com.aumomobile.app.network.safeBody
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException

// State Compose (mutableStateOf), bukan LiveData.
class DashboardViewModel : ViewModel() {
    private val api = DashboardApi()
    private val flight = SingleFlight()

    var summary: DashboardSummary? by mutableStateOf(null)
        private set

    // summary null + loadFailed false berarti masih memuat.
    var loadFailed: Boolean by mutableStateOf(false)
        private set

    // force = true membatalkan request lama, dipakai saat server baru tersambung.
    fun load(force: Boolean = false) {
        flight.launch(viewModelScope, replace = force) {
            loadFailed = false
            try {
                val response = api.getSummary()
                check(response.status.isSuccess()) { "Dashboard gagal (HTTP ${response.status.value})" }
                summary = response.safeBody<DashboardSummary>()
            } catch (t: Throwable) {
                if (t is CancellationException) throw t
                AppLogger.error("DashboardViewModel", "Error tertangkap", t)
                // Data terakhir dipertahankan; layar menandainya belum diperbarui.
                loadFailed = true
            }
        }
    }
}
