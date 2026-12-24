import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.ErrorEvent
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLPreElement
import org.w3c.events.Event

private fun renderFatalError(title: String, detail: String) {
    console.error("[Renderer Fatal] $title: $detail")
    val root = document.getElementById("root") as? HTMLElement ?: return
    if (root.childElementCount == 0) {
        val pre = (document.createElement("pre") as HTMLPreElement).apply {
            setAttribute(
                "style",
                "padding:16px;margin:16px;font-size:12px;line-height:1.5;white-space:pre-wrap;" +
                    "word-break:break-word;color:#dc2626;background:#fef2f2;border:1px solid #fecaca;" +
                    "border-radius:8px;font-family:ui-monospace,SFMono-Regular,Menlo,Monaco,Consolas,monospace;"
            )
            textContent = "[$title]\n$detail"
        }
        root.appendChild(pre)
    }
}

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    window.addEventListener("error", { event: Event ->
        val err = event as? ErrorEvent
        renderFatalError("Uncaught Error", err?.message ?: "Unknown error")
    })
    window.addEventListener("unhandledrejection", { event: Event ->
        val reason = js("event.reason ? (event.reason.stack || event.reason.message || String(event.reason)) : 'Unknown'") as? String
        renderFatalError("Unhandled Promise Rejection", reason ?: "Unknown rejection")
    })

    val rootElement = document.getElementById("root") as? HTMLElement ?: return
    if (rootElement.childElementCount == 0) {
        try {
            val apiClient = AumoApiClient()
            val googleClientId = (js("globalThis.__AUMO_ENV__?.googleClientId || ''") as? String).orEmpty()
            ComposeViewport(viewportContainerId = "root") {
                App(googleClientId = googleClientId, apiClient = apiClient)
            }
        } catch (err: Throwable) {
            renderFatalError("Compose Root Render Error", err.message ?: "Unknown error")
        }
    }
}
