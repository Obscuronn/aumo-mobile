package com.aumomobile.app.journalentry

import androidx.lifecycle.viewModelScope
import com.aumomobile.app.network.safeBody
import io.ktor.http.isSuccess
import kotlinx.coroutines.launch

internal fun JournalEntryViewModel.create(request: CreateJournalEntryRequest) {
    viewModelScope.launch {
        try {
            val response = api.create(request)
            val body = response.safeBody<CreateJournalEntryResponse>()
            if (response.status.isSuccess() && body.success) {
                saveResult = body
            } else {
                errorMessage = body.message.ifBlank { "Gagal menyimpan entri (${response.status.value})" }
            }
        } catch (t: Throwable) {
            logJournalEntryError(t)
            errorMessage = t.message ?: "Koneksi gagal"
        }
    }
}

internal fun JournalEntryViewModel.createCorrecting(
    sourceId: Int,
    request: CreateCorrectingEntryRequest,
) {
    viewModelScope.launch {
        try {
            val response = api.createCorrecting(sourceId, request)
            val body = response.safeBody<CreateJournalEntryResponse>()
            if (response.status.isSuccess() && body.success) {
                saveResult = body
            } else {
                errorMessage = body.message.ifBlank { "Gagal menyimpan correcting entry (${response.status.value})" }
            }
        } catch (t: Throwable) {
            logJournalEntryError(t)
            errorMessage = t.message ?: "Koneksi gagal"
        }
    }
}

internal fun JournalEntryViewModel.update(
    id: Int,
    request: UpdateJournalEntryRequest,
) {
    viewModelScope.launch {
        try {
            val response = api.update(id, request)
            val body = response.safeBody<SimpleApiResponse>()
            if (response.status.isSuccess() && body.success) {
                updateResult = true
            } else {
                errorMessage = body.message.ifBlank { "Gagal memperbarui entri (${response.status.value})" }
            }
        } catch (t: Throwable) {
            logJournalEntryError(t)
            errorMessage = t.message ?: "Koneksi gagal"
        }
    }
}
