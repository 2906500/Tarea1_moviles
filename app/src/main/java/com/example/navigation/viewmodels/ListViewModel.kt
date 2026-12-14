package com.example.navigation.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.navigation.R
import com.example.navigation.recycler.Item
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow


class ListViewModel(application: Application) : AndroidViewModel(application) {

    private var allItems: List<Item> = loadItems()

    private var searchText: String = ""
    private var ascending: Boolean = true

    private val _items = MutableStateFlow<List<Item>>(emptyList())
    val items: StateFlow<List<Item>> = _items.asStateFlow()

    private val _favItems = MutableStateFlow<List<Item>>(emptyList())
    val favItems: StateFlow<List<Item>> = _favItems.asStateFlow()

    private val _fabVisible = MutableStateFlow(false)
    val fabVisible: StateFlow<Boolean> = _fabVisible.asStateFlow()

    init {
        refresh()
    }

    private fun loadItems(): List<Item> {
        val app = getApplication<Application>()
        return listOf(
            Item(1, app.getString(R.string.item_1_title), app.getString(R.string.item_1_desc), true),
            Item(2, app.getString(R.string.item_2_title), app.getString(R.string.item_2_desc)),
            Item(3, app.getString(R.string.item_3_title), app.getString(R.string.item_3_desc)),
            Item(4, app.getString(R.string.item_4_title), app.getString(R.string.item_4_desc), true),
            Item(5, app.getString(R.string.item_5_title), app.getString(R.string.item_5_desc)),
            Item(6, app.getString(R.string.item_6_title), app.getString(R.string.item_6_desc)),
            Item(7, app.getString(R.string.item_7_title), app.getString(R.string.item_7_desc)),
            Item(8, app.getString(R.string.item_8_title), app.getString(R.string.item_8_desc))
        )
    }

    fun setSearchText(text: String) {
        searchText = text
        refresh()
    }

    fun toggleSortOrder() {
        ascending = !ascending
        refresh()
    }

    fun toggleFavorite(item: Item) {
        allItems = allItems.map {
            if (it.id == item.id) it.copy(fav = !it.fav) else it
        }
        refresh()
    }

    fun setFabVisible(visible: Boolean) {
        _fabVisible.value = visible
    }

    private fun refresh() {
        val filtered = if (searchText.isBlank()) {
            allItems
        } else {
            allItems.filter { it.title.contains(searchText, ignoreCase = true) }
        }

        val sorted = if (ascending) {
            filtered.sortedBy { it.title.lowercase() }
        } else {
            filtered.sortedByDescending { it.title.lowercase() }
        }

        _items.value = sorted
        _favItems.value = sorted.filter { it.fav }
    }
}
