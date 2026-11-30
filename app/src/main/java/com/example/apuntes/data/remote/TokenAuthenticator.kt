package com.example.apuntes.data.remote

import com.example.apuntes.data.local.SessionManager
import com.example.apuntes.data.model.RefreshRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

/**
 * OkHttp llama a esto cuando el servidor responde 401 (access token vencido).
 * Pide un token nuevo con el refresh token y repite la petición original.
 * Si el refresh token también venció, cierra la sesión.
 */
class TokenAuthenticator(
    private val session: SessionManager,
    private val authApi: AuthApi
) : Authenticator {

    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        // Evita ciclos infinitos: si ya se reintentó, se rinde.
        if (response.priorResponse != null) return null

        val failedToken = response.request.header("Authorization")?.removePrefix("Bearer ")

        synchronized(lock) {
            // ¿Otro hilo ya renovó el token mientras esperábamos?
            val current = runBlocking { session.getAccessToken() }
            if (current != null && current != failedToken) {
                return response.request.withToken(current)
            }

            val refresh = runBlocking { session.getRefreshToken() } ?: run {
                runBlocking { session.forceLogout() }
                return null
            }

            val result = try {
                authApi.refresh(RefreshRequest(refresh)).execute()
            } catch (e: IOException) {
                return null // sin red: no cerramos sesión
            }

            val body = result.body()
            if (!result.isSuccessful || body == null) {
                if (result.code() == 401 || result.code() == 403) {
                    runBlocking { session.forceLogout() }
                }
                return null
            }

            runBlocking { session.saveTokens(body.accessToken, body.refreshToken, body.expiresIn) }
            return response.request.withToken(body.accessToken)
        }
    }

    private fun Request.withToken(token: String): Request =
        newBuilder().header("Authorization", "Bearer $token").build()
}
