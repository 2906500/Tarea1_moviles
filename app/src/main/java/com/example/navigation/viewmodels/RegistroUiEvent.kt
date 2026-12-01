package com.example.navigation.viewmodels

import androidx.annotation.StringRes

sealed interface RegistroUiEvent {
    data class NombreChanged(val value: String) : RegistroUiEvent
    data class EmailChanged(val value: String) : RegistroUiEvent
    data class PasswordChanged(val value: String) : RegistroUiEvent
    data object Submit : RegistroUiEvent
}

sealed interface RegistroEffect {
    data object Success : RegistroEffect
    data class ShowError(@StringRes val messageRes: Int) : RegistroEffect
}
