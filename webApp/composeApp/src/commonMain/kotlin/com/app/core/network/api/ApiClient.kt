import io.ktor.client.HttpClient
import io.ktor.client.engine.js.Js
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.cookies.HttpCookies
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.http.encodeURLParameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.browser.window
import kotlinx.serialization.json.Json

private val authExemptPaths = setOf("/auth/login", "/auth/google-login", "/auth/me")
private var isRedirecting = false

fun getBackendTarget(): String {
    val proto = window.location.protocol
    if (proto == "http:" || proto == "https:") return ""
    return "http://127.0.0.1:5000"
}

enum class ApiTag {
    AumoBackend, Auth, ChartOfAccounts, Journals, JournalEntry, Periods, Dashboard,
    Reports, Settings, Notifications, Summary, FinancialStatements, GeneralLedgers,
    Worksheet, MarketData, Health
}

data class ApiResult<T>(val data: T? = null, val status: Int? = null, val error: String? = null)

private fun isAuthExempt(path: String, method: HttpMethod): Boolean {
    val norm = path.substringBefore("?").substringBefore("#")
        .replace(Regex("^/api/v1(?=/|$)"), "").ifEmpty { "/" }
    if (norm !in authExemptPaths) return false
    return if (norm == "/auth/login" || norm == "/auth/google-login") method == HttpMethod.Post else true
}

private fun handleUnauthorized(path: String, method: HttpMethod) {
    if (isRedirecting || isAuthExempt(path, method)) return
    val isFile = window.location.protocol == "file:"
    val current = if (isFile) window.location.hash.removePrefix("#").ifEmpty { "/" } else window.location.pathname
    if (current == "/" || current.startsWith("/auth")) return
    isRedirecting = true
    val loginUrl = "/auth/login?redirectTo=${current.encodeURLParameter()}"
    if (isFile) window.location.hash = "#$loginUrl" else window.location.replace(loginUrl)
}

class AumoApiClient(
    private val json: Json = Json { ignoreUnknownKeys = true; isLenient = true }
) {
    val client = HttpClient(Js) {
        install(HttpCookies)
        install(ContentNegotiation) { json(json) }
        defaultRequest {
            url("${getBackendTarget()}/api/v1/")
            contentType(ContentType.Application.Json)
        }
        HttpResponseValidator {
            validateResponse { res: HttpResponse ->
                if (res.status.value == 401) {
                    val path = res.call.request.url.encodedPath
                    handleUnauthorized(path, res.call.request.method)
                }
            }
        }
    }

    suspend inline fun <reified T> call(
        path: String,
        method: HttpMethod = HttpMethod.Get,
        crossinline block: HttpRequestBuilder.() -> Unit = {}
    ): ApiResult<T> {
        require(path.startsWith("/")) { "[API Route Error]: Route \"$path\" wajib diawali '/'." }
        return try {
            val res = client.request(path.removePrefix("/")) {
                this.method = method
                block()
            }
            if (res.status.value == 401) handleUnauthorized(path, method)
            if (res.status.value in 200..299) ApiResult(data = res.body(), status = res.status.value)
            else ApiResult(status = res.status.value, error = res.status.description)
        } catch (e: Throwable) {
            console.warn("⚠ [Wasm API]: ${method.value} $path", e.message)
            ApiResult(error = e.message ?: "Network error")
        }
    }
}
