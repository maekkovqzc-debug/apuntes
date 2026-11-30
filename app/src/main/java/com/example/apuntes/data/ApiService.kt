package com.example.apuntes.data

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

/** Endpoints sin token (iniciar sesión, crear cuenta, renovar token). */
interface AuthApi {

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): TokenResponse

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): TokenResponse

    // Sin "suspend" porque se llama desde OkHttp al renovar el token
    @POST("auth/refresh")
    fun refresh(@Body body: RefreshRequest): Call<TokenResponse>

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshRequest)
}

/** Endpoints con token: llevan "Authorization: Bearer <token>". */
interface ApiService {

    @GET("materias")
    suspend fun getMaterias(): List<Materia>

    @POST("materias")
    suspend fun crearMateria(@Body body: MateriaRequest): Materia

    @GET("materias/{id}")
    suspend fun getMateria(@Path("id") id: Int): Materia

    @GET("materias/{id}/unidades")
    suspend fun getUnidades(@Path("id") materiaId: Int): List<Unidad>

    // El servidor pone el número (la última + 1, o 1 si no hay)
    @POST("materias/{id}/unidades")
    suspend fun crearUnidad(@Path("id") materiaId: Int): Unidad

    @GET("unidades/{id}")
    suspend fun getUnidad(@Path("id") id: Int): Unidad

    @PATCH("unidades/{id}/cerrar")
    suspend fun cerrarUnidad(@Path("id") id: Int): Unidad

    @GET("unidades/{id}/temas")
    suspend fun getTemas(@Path("id") unidadId: Int): List<Tema>

    @POST("unidades/{id}/temas")
    suspend fun crearTema(@Path("id") unidadId: Int, @Body body: TemaRequest): Tema

    @GET("unidades/{id}/apuntes")
    suspend fun getApuntes(@Path("id") unidadId: Int): List<Apunte>

    // Sube la foto; la fecha la pone el servidor
    @Multipart
    @POST("apuntes")
    suspend fun crearApunte(
        @Part("tema_id") temaId: RequestBody,
        @Part("texto_ocr") textoOcr: RequestBody,
        @Part imagen: MultipartBody.Part
    ): Apunte
}
