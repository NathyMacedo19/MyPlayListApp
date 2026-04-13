package com.example.myplaylistapp

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ItemViewModel : ViewModel() {

    private val _items = MutableStateFlow(getSampleItems())
    val items: StateFlow<List<Item>> = _items.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private fun getSampleItems(): List<Item> {
        return listOf(
            Item(1, "Thunderstruck", "AC/DC", "Rock", "Thunderstruck is a high-energy rock anthem by AC/DC, known for its electrifying guitar riff, powerful vocals, and lyrics depicting overwhelming excitement and wild experiences."),
            Item(2, "Time", "Creed", "Rock", "A pop song with dancehall and tropical house influences, focusing on the formation of a relationship."),
            Item(3, "Lose Yourself", "Eminem", "Hip Hop"),
            Item(4, "Lose Control", "Teddy Swims", "Pop"),
            Item(5, "At Last", "Etta James", "R&B")
        )
    }

    fun addItem(title: String, artist: String, genre: String) {
        val error = when {
            title.isBlank() -> "Title is required"
            artist.isBlank() -> "Artist is required"
            genre.isBlank() -> "Genre is required"
            else -> null
        }

        if (error != null) {
            _errorMessage.value = error
            return
        }

        _errorMessage.value = null
        val newItem = Item(
            title = title.trim(),
            artist = artist.trim(),
            genre = genre.trim()
        )
        _items.value = _items.value + newItem
    }

    fun deleteItem(itemId: Int) {
        _items.value = _items.value.filter { it.id != itemId }
    }

    fun toggleFavorite(itemId: Int) {
        _items.value = _items.value.map {
            if (it.id == itemId) it.copy(isFavorite = !it.isFavorite) else it
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
