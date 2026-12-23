package com.app.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute {

    // Public routes
    @Serializable
    data object Landing : AppRoute

    @Serializable
    data object Login : AppRoute

    @Serializable
    data object Register : AppRoute

    // Protected routes
    @Serializable
    data object Home : AppRoute

    @Serializable
    data object Dashboard : AppRoute

    @Serializable
    data object ChartOfAccounts : AppRoute

    @Serializable
    data object JournalEntry : AppRoute

    @Serializable
    data object Periods : AppRoute

    @Serializable
    data object ReportsHub : AppRoute

    @Serializable
    data class ReportDetail(val slug: String) : AppRoute

    @Serializable
    data object Settings : AppRoute

    companion object {
        val publicRoutes: Set<String> = setOf(
            Landing::class.qualifiedName.orEmpty(),
            Login::class.qualifiedName.orEmpty(),
            Register::class.qualifiedName.orEmpty(),
        )

        fun isPublicRoute(routeName: String?): Boolean {
            if (routeName == null) return false
            return publicRoutes.any { routeName.startsWith(it) }
        }
    }
}
