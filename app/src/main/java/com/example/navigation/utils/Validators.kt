package com.example.navigation.utils

import android.util.Patterns
import androidx.annotation.StringRes
import com.example.navigation.R

/**
 * Funciones de validación de los campos de formulario.
 * Devuelven el recurso de texto del error, o null si el valor es correcto.
 */
object Validators {

    @StringRes
    fun nombre(value: String): Int? = when {
        value.isBlank() -> R.string.err_name_empty
        value.trim().length < 2 -> R.string.err_name_short
        else -> null
    }

    @StringRes
    fun email(value: String): Int? = when {
        value.isBlank() -> R.string.err_email_empty
        !Patterns.EMAIL_ADDRESS.matcher(value.trim()).matches() -> R.string.err_email_format
        else -> null
    }

    @StringRes
    fun password(value: String): Int? = when {
        value.isEmpty() -> R.string.err_password_empty
        value.length < 6 -> R.string.err_password_short
        else -> null
    }
}
