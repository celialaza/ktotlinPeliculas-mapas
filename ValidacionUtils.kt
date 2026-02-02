package com.example.ud9cp1

import android.util.Patterns

object ValidacionUtils {

    // Valida que el email tenga formato a@b.c
    fun esEmailValido(email: String): Boolean {
        if (email.isBlank()) return false
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    // Valida longitud mínima de contraseña
    fun esPasswordValida(password: String): Boolean {
        return password.length >= 8
    }
}