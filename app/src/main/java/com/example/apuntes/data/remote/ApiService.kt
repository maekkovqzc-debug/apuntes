package com.example.apuntes.data.remote

import com.example.apuntes.data.model.Apunte
import com.example.apuntes.data.model.Materia
import com.example.apuntes.data.model.MateriaRequest
import com.example.apuntes.data.model.Tema
import com.example.apuntes.data.model.TemaRequest
import com.example.apuntes.data.model.Unidad
import com.example.apuntes.data.model.Usuario
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

/** Endpoints protegidos: todos llevan "Authorization: Bearer <access_token>". */
interface ApiService {

    @GET("me")
    suspend fun me(): Usuario

    // ----- Materias -----
    @GET("materias")
    suspend fun getMaterias(): List<Materia>

    @POST("materias")
    suspend fun createMateria(@Body body: MateriaRequest): Materia

    @GET("materias/{id}")
    suspend fun getMateria(@Path("id") id: Int): Materia

    // ----- Unidades -----
    @GET("materias/{id}/unidades")
    suspend fun getUnidades(@Path("id") materiaId: Int): List<Unidad>

    /** El servidor asigna el número (última + 1, o 1 si no hay). */
    @POST("materias/{id}/unidades")
    suspend fun createUnidad(@Path("id") materiaId: Int): Unidad

    @GET("unidades/{id}")
    suspend fun getUnidad(@Path("id") id: Int): Unidad

    @PATCH("unidades/{id}/cerrar")
    suspend fun cerrarUnidad(@Path("id") id: Int): Unidad

    // ----- Temas -----
    @GET("unidades/{id}/temas")
    suspend fun getTemas(@Path("id") unidadId: Int): List<Tema>

    @POST("unidades/{id}/temas")
    suspend fun createTema(@Path("id") unidadId: Int, @Body body: TemaRequest): Tema

    // ----- Apuntes -----
    @GET("unidades/{id}/apuntes")
    suspend fun getApuntes(@Path("id") unidadId: Int): List<Apunte>

    /** Sube la foto. La fecha la asigna el servidor. */
    @Multipart
    @POST("apuntes")
    suspend fun createApunte(
        @Part("tema_id") temaId: RequestBody,
        @Part("texto_ocr") textoOcr: RequestBody?,
        @Part imagen: MultipartBody.Part
    ): Apunte
}
