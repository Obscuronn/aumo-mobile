package com.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.app.navigation.AppRoute

@Composable
fun App(
    onNavHostReady: (NavHostController) -> Unit = {},
) {
    val navController = rememberNavController()
    var navBound by remember { mutableStateOf(false) }

    // Ganti dengan StateFlow dari AppStore / AuthRepository milikmu
    val isAuthenticated by remember { mutableStateOf(false) }
    val isSessionChecked by remember { mutableStateOf(true) }

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRouteName = currentBackStackEntry?.destination?.route

    LaunchedEffect(navController) {
        if (!navBound) {
            navBound = true
            onNavHostReady(navController)
        }
    }

    // Session guard setara protected.tsx / public.tsx
    LaunchedEffect(isSessionChecked, isAuthenticated, currentRouteName) {
        if (!isSessionChecked || currentRouteName == null) return@LaunchedEffect

        val isPublic = AppRoute.isPublicRoute(currentRouteName)
        if (!isAuthenticated && !isPublic) {
            navController.navigate(AppRoute.Login) {
                popUpTo(navController.graph.startDestinationId) {
                    inclusive = false
                }
                launchSingleTop = true
            }
        } else if (
            isAuthenticated &&
            (currentRouteName.endsWith("Landing") || currentRouteName.endsWith("Login"))
        ) {
            navController.navigate(AppRoute.Dashboard) {
                popUpTo(AppRoute.Landing) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            if (!isSessionChecked) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
                return@Surface
            }

            NavHost(
                navController = navController,
                startDestination = if (isAuthenticated) AppRoute.Dashboard else AppRoute.Landing,
                modifier = Modifier.fillMaxSize(),
            ) {
                composable<AppRoute.Landing> {
                    PlaceholderScreen(
                        title = "Landing",
                        onNavigate = { route -> navController.navigate(route) },
                    )
                }

                composable<AppRoute.Login> {
                    PlaceholderScreen(
                        title = "Login",
                        onNavigate = { route -> navController.navigate(route) },
                    )
                }

                composable<AppRoute.Register> {
                    PlaceholderScreen(
                        title = "Register",
                        onNavigate = { route -> navController.navigate(route) },
                    )
                }

                composable<AppRoute.Home> {
                    PlaceholderScreen(
                        title = "Home",
                        onNavigate = { route -> navController.navigate(route) },
                    )
                }

                composable<AppRoute.Dashboard> {
                    PlaceholderScreen(
                        title = "Dashboard",
                        onNavigate = { route -> navController.navigate(route) },
                    )
                }

                composable<AppRoute.ChartOfAccounts> {
                    PlaceholderScreen(
                        title = "Chart of Accounts",
                        onNavigate = { route -> navController.navigate(route) },
                    )
                }

                composable<AppRoute.JournalEntry> {
                    PlaceholderScreen(
                        title = "Journal Entry",
                        onNavigate = { route -> navController.navigate(route) },
                    )
                }

                composable<AppRoute.Periods> {
                    PlaceholderScreen(
                        title = "Periods",
                        onNavigate = { route -> navController.navigate(route) },
                    )
                }

                composable<AppRoute.ReportsHub> {
                    PlaceholderScreen(
                        title = "Reports Hub",
                        onNavigate = { route -> navController.navigate(route) },
                    )
                }

                composable<AppRoute.ReportDetail> { backStackEntry ->
                    val detail: AppRoute.ReportDetail = backStackEntry.toRoute()
                    PlaceholderScreen(
                        title = "Report: ${detail.slug}",
                        onNavigate = { route -> navController.navigate(route) },
                    )
                }

                composable<AppRoute.Settings> {
                    PlaceholderScreen(
                        title = "Settings",
                        onNavigate = { route -> navController.navigate(route) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(
    title: String,
    onNavigate: (AppRoute) -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = title)
    }
}
