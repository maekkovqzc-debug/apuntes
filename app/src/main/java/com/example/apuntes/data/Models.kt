package com.example.apuntes.data

import com.google.gson.annotations.SerializedName

// ---------- Autenticación ----------

data class LoginRequest(val nombre: String, val password: String)

data class RegisterRequest(val nombre: String, val password: String, val carrera: String)

data class RefreshRequest(@SerializedName("refresh_token") val refreshToken: String)

data class TokenResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    val usuario: Usuario
)

data class Usuario(val id: Int, val nombre: String, val carrera: String)

// ---------- Datos de la app ----------

data class Materia(val id: Int, val nombre: String, val docente: String)

data class MateriaRequest(val nombre: String, val docente: String)

data class Unidad(
    val id: Int,
    @SerializedName("materia_id") val materiaId: Int,
    val numero: Int,
    val estado: String // "en_curso" o "terminada"
)

data class Tema(
    val id: Int,
    @SerializedName("unidad_id") val unidadId: Int,
    val nombre: String
)

data class TemaRequest(val nombre: String)

data class Apunte(
    val id: Int,
    @SerializedName("tema_id") val temaId: Int,
    val fecha: String, // "2026-11-29", la pone el servidor
    @SerializedName("imagen_url") val imagenUrl: String
)

// Error que manda FastAPI: {"detail": "mensaje"}
data class ApiError(val detail: String?)
