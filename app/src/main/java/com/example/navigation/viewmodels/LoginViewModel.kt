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

class LoginViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _effects = Channel<LoginEffect>(Channel.BUFFERED)
    val effects: Flow<LoginEffect> = _effects.receiveAsFlow()

    fun onEvent(event: LoginUiEvent) {
        when (event) {
            is LoginUiEvent.EmailChanged -> _uiState.update {
                it.copy(email = event.value, emailError = validateEmail(event.value))
            }
            is LoginUiEvent.PasswordChanged -> _uiState.update {
                it.copy(password = event.value, passwordError = validatePassword(event.value))
            }
            LoginUiEvent.Submit -> submit()
        }
    }

    // ---- Validaciones ----
    @StringRes
    fun validateEmail(value: String): Int? = Validators.email(value)

    @StringRes
    fun validatePassword(value: String): Int? = Validators.password(value)

    private fun submit() {
        val s = _uiState.value
        val emailError = validateEmail(s.email)
        val passwordError = validatePassword(s.password)

        _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }

        if (emailError != null || passwordError != null) {
            _effects.trySend(LoginEffect.ShowError(R.string.err_form_invalid))
        } else {
            _effects.trySend(LoginEffect.Success)
        }
    }
}
