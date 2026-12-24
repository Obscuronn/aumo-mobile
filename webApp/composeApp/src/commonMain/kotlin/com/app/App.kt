import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf

data class AppConfig(
    val googleClientId: String = "",
    val apiClient: AumoApiClient = AumoApiClient(),
)

val LocalAppConfig = staticCompositionLocalOf { AppConfig() }

@Composable
fun App(
    googleClientId: String = "",
    apiClient: AumoApiClient = remember { AumoApiClient() },
    currentRoute: String = "/",
    onNavigate: (String) -> Unit = {},
) {
    val config = remember(googleClientId, apiClient) {
        AppConfig(googleClientId = googleClientId, apiClient = apiClient)
    }

    CompositionLocalProvider(LocalAppConfig provides config) {
        AppRouter(
            currentRoute = currentRoute,
            onNavigate = onNavigate,
        )
    }
}

@Composable
expect fun AppRouter(
    currentRoute: String,
    onNavigate: (String) -> Unit,
)
