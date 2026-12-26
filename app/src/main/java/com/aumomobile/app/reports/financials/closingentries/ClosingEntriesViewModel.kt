package com.aumomobile.app.reports.financials.closingentries

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aumomobile.app.network.SingleFlight
import com.aumomobile.app.network.safeBody
import com.aumomobile.app.reports.financials.ClosingEntriesReport
import com.aumomobile.app.reports.financials.FinancialsApi

class ClosingEntriesViewModel : ViewModel() {
    private val api = FinancialsApi()
    private val flight = SingleFlight()

    var report: ClosingEntriesReport? by mutableStateOf(null)
        private set

    fun load() {
        flight.launch(viewModelScope) {
            report =
                try {
                    api.getClosingEntries().safeBody<ClosingEntriesReport>()
                } catch (t: Throwable) {
                    com.aumomobile.app.crashlog.AppLogger
                        .error("ClosingEntriesViewModel", "Error tertangkap", t)
                    null
                }
        }
    }
}
