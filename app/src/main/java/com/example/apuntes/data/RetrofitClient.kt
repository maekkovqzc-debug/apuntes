package com.example.apuntes.data

import android.content.Context
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Cambia esta URL por la de tu backend en Vercel (debe terminar en "/").
    // Para el backend en tu PC con el emulador usa: "http://10.0.2.2:8000/"
    private const val BASE_URL = "https://TU-PROYECTO.vercel.app/"

    lateinit var session: SessionManager
    lateinit var authApi: AuthApi
    lateinit var api: ApiService

    // MainActivity la usa para regresar al login cuando la sesión vence
    var alVencerSesion: (() -> Unit)? = null

    fun init(context: Context) {
        session = SessionManager(context.applicationContext)

        // Cliente sin token (login, registro, refresh)
        val clienteBase = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()

        authApi = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(clienteBase)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuthApi::class.java)

        // Cliente con token: agrega el Bearer y lo renueva cuando vence
        val clienteConToken = clienteBase.newBuilder()
            .addInterceptor { chain ->
                val token = runBlocking { session.getAccessToken() }
                val peticion = chain.request().newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
                chain.proceed(peticion)
            }
            .authenticator(RenovarToken())
            .build()

        api = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(clienteConToken)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    /**
     * OkHttp llama a esto cuando el servidor responde 401 (token vencido).
     * Pide un token nuevo con el refresh token y repite la petición.
     */
    private class RenovarToken : Authenticator {
        override fun authenticate(route: Route?, response: Response): Request? {
            // Si ya se intentó una vez, no se insiste
            if (response.priorResponse != null) return null

            synchronized(this) {
                // Si otra petición ya renovó el token mientras esperábamos, se usa ese
                val tokenFallido = response.request.header("Authorization")?.removePrefix("Bearer ")
                val tokenActual = runBlocking { session.getAccessToken() }
                if (tokenActual != null && tokenActual != tokenFallido) {
                    return response.request.newBuilder()
                        .header("Authorization", "Bearer $tokenActual")
                        .build()
                }

                val refresh = runBlocking { session.getRefreshToken() } ?: return null
                val resultado = try {
                    authApi.refresh(RefreshRequest(refresh)).execute()
                } catch (e: Exception) {
                    return null // sin internet: no se cierra la sesión
                }

                val tokens = resultado.body()
                if (!resultado.isSuccessful || tokens == null) {
                    // El refresh token venció (30 días sin usar la app): cerrar sesión
                    runBlocking { session.borrar() }
                    alVencerSesion?.invoke()
                    return null
                }

                runBlocking { session.guardarTokens(tokens.accessToken, tokens.refreshToken) }
                return response.request.newBuilder()
                    .header("Authorization", "Bearer ${tokens.accessToken}")
                    .build()
            }
        }
    }
}
