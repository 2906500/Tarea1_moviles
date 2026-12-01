package com.example.navigation.viewmodels

import androidx.annotation.StringRes

sealed interface LoginUiEvent {
    data class EmailChanged(val value: String) : LoginUiEvent
    data class PasswordChanged(val value: String) : LoginUiEvent
    data object Submit : LoginUiEvent
}

sealed interface LoginEffect {
    data object Success : LoginEffect
    data class ShowError(@StringRes val messageRes: Int) : LoginEffect
}
