package com.example.myplaylistapp

import androidx.compose.runtime.Stable

@Stable
data class Item(
    val id: Int = System.currentTimeMillis().hashCode(),
    val title: String,
    val artist: String,
    val genre: String,
    val description: String? = null,
    val isFavorite: Boolean = false
) {
    val genreEmoji: String
        get() = when (genre.lowercase()) {
            "rock" -> "🎸"
            "pop" -> "🎤"
            "hip hop", "rap" -> "🎧"
            "jazz" -> "🎷"
            else -> "🎵"
        }
}
