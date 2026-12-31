package com.example.data

import androidx.compose.runtime.Immutable

@Immutable
data class Shayari(
    val id: Int,
    val category: String,
    val text: String,
    val poet: String
) {
    val isFinale: Boolean
        get() = id == TOTAL_SHAYARI_COUNT

    val lines: List<String>
        get() = text.split("\n")

    companion object {
        const val TOTAL_SHAYARI_COUNT = 2000
        const val ALL_CATEGORY = "سب"
        const val QAMAR_ZAMAN = "قمر زمان"
    }
}
