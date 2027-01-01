package com.aumomobile.app.periods

import androidx.lifecycle.viewModelScope
import com.aumomobile.app.crashlog.AppLogger
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal fun PeriodsViewModel.open(request: CreatePeriodRequest) {
    if (isSubmitting) return
    isSubmitting = true
    viewModelScope.launch {
        try {
            val response = api.open(request)
            val (success, message) = parseOpenResult(response)
            snackbarMessage = message
            if (success) {
                openPeriodInfo = null
                load(force = true)
            }
        } catch (t: Throwable) {
            AppLogger.error("PeriodsViewModel", "Error tertangkap", t)
            snackbarMessage = t.message ?: "Network error."
        } finally {
            isSubmitting = false
        }
    }
}

// Backend membalas dua bentuk: {success,message} (hasil service) atau ProblemDetails
// FluentValidation {title, errors:{Field:[msg]}} untuk HTTP 400 — keduanya dibaca di sini.
// Membaca teks dan mem-parse JSON di Dispatchers.IO, bukan di Main thread.
private suspend fun PeriodsViewModel.parseOpenResult(response: HttpResponse): Pair<Boolean, String> =
    withContext(Dispatchers.IO) {
        val raw = runCatching { response.bodyAsText() }.getOrDefault("")
        val json: JsonObject? = runCatching { JsonParser.parseString(raw).asJsonObject }.getOrNull()
        val ok = response.status.isSuccess() && json?.get("success")?.asBoolean != false
        val message =
            json?.get("message")?.takeIf { !it.isJsonNull }?.asString
                ?: json
                    ?.getAsJsonObject("errors")
                    ?.entrySet()
                    ?.firstOrNull()
                    ?.value
                    ?.asJsonArray
                    ?.firstOrNull()
                    ?.asString
                ?: json?.get("title")?.takeIf { !it.isJsonNull }?.asString
        ok to (
            message?.takeIf { it.isNotBlank() }
                ?: if (ok) "Period opened." else "Failed to open period (HTTP ${response.status.value})."
        )
    }
