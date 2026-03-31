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
            Item(1, "Bohemian Rhapsody", "Queen", "Rock"),
            Item(2, "Shape of You", "Ed Sheeran", "Pop"),
            Item(3, "Lose Yourself", "Eminem", "Hip Hop"),
            Item(4, "Take Five", "Dave Brubeck", "Jazz"),
            Item(5, "Blinding Lights", "The Weeknd", "Pop")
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

    fun clearError() {
        _errorMessage.value = null
    }
}
