package com.aumomobile.app.reports.menu

import androidx.compose.ui.graphics.vector.ImageVector

data class ReportMenuItem(
    val title: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

data class ReportMenuSection(
    val title: String,
    val items: List<ReportMenuItem>,
)
