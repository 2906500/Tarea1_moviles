package com.example.navigation.viewmodels

import androidx.annotation.StringRes

data class RegistroUiState(
    val nombre: String = "",
    val email: String = "",
    val password: String = "",
    @StringRes val nombreError: Int? = null,
    @StringRes val emailError: Int? = null,
    @StringRes val passwordError: Int? = null
)
