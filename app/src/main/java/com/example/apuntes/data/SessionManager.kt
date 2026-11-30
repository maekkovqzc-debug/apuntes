package com.example.apuntes.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "sesion")

/**
 * Guarda los tokens JWT y el nombre del usuario con DataStore.
 *
 * - access token: dura 1 hora (lo decide el servidor) y se renueva solo.
 * - refresh token: dura 30 días y se renueva en cada uso.
 * Si el alumno abre la app al menos una vez al mes no vuelve a iniciar sesión.
 */
class SessionManager(private val context: Context) {

    private val ACCESS = stringPreferencesKey("access_token")
    private val REFRESH = stringPreferencesKey("refresh_token")
    private val NOMBRE = stringPreferencesKey("nombre")

    val nombreUsuario: Flow<String?> = context.dataStore.data.map { it[NOMBRE] }

    suspend fun guardarSesion(respuesta: TokenResponse) {
        context.dataStore.edit {
            it[ACCESS] = respuesta.accessToken
            it[REFRESH] = respuesta.refreshToken
            it[NOMBRE] = respuesta.usuario.nombre
        }
    }

    suspend fun guardarTokens(access: String, refresh: String) {
        context.dataStore.edit {
            it[ACCESS] = access
            it[REFRESH] = refresh
        }
    }

    suspend fun getAccessToken(): String? = context.dataStore.data.first()[ACCESS]

    suspend fun getRefreshToken(): String? = context.dataStore.data.first()[REFRESH]

    suspend fun haySesion(): Boolean = getRefreshToken() != null

    suspend fun borrar() {
        context.dataStore.edit { it.clear() }
    }
}
