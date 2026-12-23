package com.aumomobile.app.home

/** Satu tujuan pada floating bar. */
data class HomeNavItem(
    val label: String,
    val icon: String,
    val onClick: () -> Unit,
)
