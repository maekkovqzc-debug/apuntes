package com.example.apuntes.util

import com.example.apuntes.data.model.ApiError
import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

/** Convierte cualquier excepción en un mensaje entendible para el usuario. */
fun Throwable.toUserMessage(): String = when (this) {
    is HttpException -> {
        val detail = runCatching {
            Gson().fromJson(response()?.errorBody()?.string(), ApiError::class.java)?.detail
        }.getOrNull()
        detail ?: when (code()) {
            401 -> "Usuario o contraseña incorrectos"
            404 -> "No encontrado"
            409 -> "Ya existe un registro igual"
            413 -> "La foto es demasiado grande"
            else -> "Error del servidor (${code()})"
        }
    }
    is IOException -> "Sin conexión con el servidor. Revisa tu internet."
    else -> message ?: "Ocurrió un error"
}
