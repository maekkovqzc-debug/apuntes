package com.example.apuntes.data.remote

import com.example.apuntes.data.model.LoginRequest
import com.example.apuntes.data.model.RefreshRequest
import com.example.apuntes.data.model.RegisterRequest
import com.example.apuntes.data.model.TokenResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

/** Endpoints públicos (no llevan el header Authorization). */
interface AuthApi {

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): TokenResponse

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): TokenResponse

    /** Síncrono porque se llama dentro del Authenticator de OkHttp. */
    @POST("auth/refresh")
    fun refresh(@Body body: RefreshRequest): Call<TokenResponse>

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshRequest)
}
