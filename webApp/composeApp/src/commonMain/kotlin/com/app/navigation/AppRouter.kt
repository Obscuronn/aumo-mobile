import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.browser.window

enum class RouteAccess { Public, Protected }

data class AppRoute(
    val path: String,
    val access: RouteAccess,
    val content: @Composable (onNavigate: (String) -> Unit) -> Unit,
)

class WasmRouter(
    private val publicRoutes: List<AppRoute>,
    private val protectedRoutes: List<AppRoute>,
    private val fallbackRoute: String = "/",
    private val unauthorizedRoute: String = "/auth/login",
    private val isAuthenticated: () -> Boolean = { true },
) {
    private val routesByPath: Map<String, AppRoute> =
        (publicRoutes + protectedRoutes).associateBy { it.path.normalizePath() }

    var currentPath by mutableStateOf(readBrowserPath())
        private set

    fun navigate(to: String, replace: Boolean = false) {
        val target = to.normalizePath()
        val url = if (window.location.protocol == "file:") "#$target" else target
        if (replace) window.history.replaceState(null, "", url) else window.history.pushState(null, "", url)
        currentPath = target
    }

    fun syncWithBrowser() {
        currentPath = readBrowserPath()
    }

    @Composable
    fun Render(layout: @Composable (content: @Composable () -> Unit) -> Unit = { it() }) {
        val route = resolveRoute(currentPath)
        layout { route.content(::navigate) }
    }

    private fun resolveRoute(path: String): AppRoute {
        val route = routesByPath[path] ?: routesByPath[fallbackRoute] ?: publicRoutes.first()
        if (route.access == RouteAccess.Protected && !isAuthenticated()) {
            return routesByPath[unauthorizedRoute] ?: route
        }
        return route
    }

    private fun readBrowserPath(): String {
        val raw = if (window.location.protocol == "file:") {
            window.location.hash.removePrefix("#")
        } else {
            window.location.pathname
        }
        return raw.ifEmpty { "/" }.normalizePath()
    }
}

private fun String.normalizePath(): String {
    val clean = substringBefore("?").substringBefore("#").trim()
    if (clean.isEmpty() || clean == "/") return "/"
    return if (clean.startsWith("/")) clean.trimEnd('/') else "/$clean".trimEnd('/')
}

@Composable
fun RootLayout(content: @Composable () -> Unit) {
    content()
}

@Composable
fun rememberWasmRouter(
    publicRoutes: List<AppRoute>,
    protectedRoutes: List<AppRoute>,
    isAuthenticated: () -> Boolean = { true },
): WasmRouter = remember(publicRoutes, protectedRoutes) {
    WasmRouter(publicRoutes = publicRoutes, protectedRoutes = protectedRoutes, isAuthenticated = isAuthenticated)
}
