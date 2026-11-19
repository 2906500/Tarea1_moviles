package com.example.navigation.viewmodels

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import com.example.navigation.R
import com.example.navigation.utils.Validators
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

class RegistroViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState: StateFlow<RegistroUiState> = _uiState.asStateFlow()

    private val _effects = Channel<RegistroEffect>(Channel.BUFFERED)
    val effects: Flow<RegistroEffect> = _effects.receiveAsFlow()

    fun onEvent(event: RegistroUiEvent) {
        when (event) {
            is RegistroUiEvent.NombreChanged -> _uiState.update {
                it.copy(nombre = event.value, nombreError = validateNombre(event.value))
            }
            is RegistroUiEvent.EmailChanged -> _uiState.update {
                it.copy(email = event.value, emailError = validateEmail(event.value))
            }
            is RegistroUiEvent.PasswordChanged -> _uiState.update {
                it.copy(password = event.value, passwordError = validatePassword(event.value))
            }
            RegistroUiEvent.Submit -> submit()
        }
    }

    // ---- Validaciones ----
    @StringRes
    fun validateNombre(value: String): Int? = Validators.nombre(value)

    @StringRes
    fun validateEmail(value: String): Int? = Validators.email(value)

    @StringRes
    fun validatePassword(value: String): Int? = Validators.password(value)

    private fun submit() {
        val s = _uiState.value
        val nombreError = validateNombre(s.nombre)
        val emailError = validateEmail(s.email)
        val passwordError = validatePassword(s.password)

        _uiState.update {
            it.copy(nombreError = nombreError, emailError = emailError, passwordError = passwordError)
        }

        if (nombreError != null || emailError != null || passwordError != null) {
            _effects.trySend(RegistroEffect.ShowError(R.string.err_form_invalid))
        } else {
            _effects.trySend(RegistroEffect.Success)
        }
    }
}
