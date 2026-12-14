package com.example.navigation.recycler


data class Item(
    val id: Int,
    val title: String,
    val description: String,
    val fav: Boolean = false
)
