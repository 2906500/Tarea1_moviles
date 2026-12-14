package com.example.navigation.recycler

/**
 * Elemento de la lista del RecyclerView.
 * Solo guarda información (data class) y usa tipos de datos propios de Kotlin.
 */
data class Item(
    val id: Int,
    val title: String,
    val description: String,
    val fav: Boolean = false
)
