package com.example.navigation.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.navigation.R
import com.example.navigation.recycler.Item
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel compartido (Activity) para ListFragment, FavFragment y MainActivity.
 * Aquí se gestiona la lista de elementos, el filtrado por texto, la ordenación
 * y los favoritos (lógica de negocio), no en el Adapter ni en el Fragment.
 */
class ListViewModel(application: Application) : AndroidViewModel(application) {

    // Lista completa de elementos (sin filtrar)
    private var allItems: List<Item> = loadItems()

    private var searchText: String = ""
    private var ascending: Boolean = true

    // Lista filtrada y ordenada que muestra ListFragment
    private val _items = MutableStateFlow<List<Item>>(emptyList())
    val items: StateFlow<List<Item>> = _items.asStateFlow()

    // Lista filtrada y ordenada de favoritos que muestra FavFragment
    private val _favItems = MutableStateFlow<List<Item>>(emptyList())
    val favItems: StateFlow<List<Item>> = _favItems.asStateFlow()

    // Visibilidad del FloatingActionButton (solo se ve en ListFragment)
    private val _fabVisible = MutableStateFlow(false)
    val fabVisible: StateFlow<Boolean> = _fabVisible.asStateFlow()

    init {
        refresh()
    }

    // Datos de prueba, tomados de strings.xml (disponibles en español e inglés)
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

    // Se llama desde la SearchView (OnQueryTextListener)
    fun setSearchText(text: String) {
        searchText = text
        refresh()
    }

    // Se llama al hacer click en el botón "sort": alterna ascendente / descendente
    fun toggleSortOrder() {
        ascending = !ascending
        refresh()
    }

    // Se llama al hacer click en el icono de favorito de un elemento
    fun toggleFavorite(item: Item) {
        allItems = allItems.map {
            if (it.id == item.id) it.copy(fav = !it.fav) else it
        }
        refresh()
    }

    fun setFabVisible(visible: Boolean) {
        _fabVisible.value = visible
    }

    // Aplica filtrado por texto y ordenación, y actualiza las dos listas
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
