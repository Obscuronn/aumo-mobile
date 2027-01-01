package com.aumomobile.app.update

internal fun compareVersions(
    a: String,
    b: String,
): Int {
    val partsA = a.split(".").mapNotNull { it.toIntOrNull() }
    val partsB = b.split(".").mapNotNull { it.toIntOrNull() }
    val maxLen = maxOf(partsA.size, partsB.size)
    for (i in 0 until maxLen) {
        val partA = partsA.getOrElse(i) { 0 }
        val partB = partsB.getOrElse(i) { 0 }
        if (partA != partB) return partA.compareTo(partB)
    }
    return 0
}
