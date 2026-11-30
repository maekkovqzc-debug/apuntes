package com.example.apuntes.data.repository

import com.example.apuntes.data.local.SessionManager
import com.example.apuntes.data.model.Apunte
import com.example.apuntes.data.model.LoginRequest
import com.example.apuntes.data.model.Materia
import com.example.apuntes.data.model.MateriaRequest
import com.example.apuntes.data.model.RefreshRequest
import com.example.apuntes.data.model.RegisterRequest
import com.example.apuntes.data.model.Tema
import com.example.apuntes.data.model.TemaRequest
import com.example.apuntes.data.model.Unidad
import com.example.apuntes.data.remote.AuthApi
import com.example.apuntes.data.remote.ApiService
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class RemoteApuntesRepository(
    private val authApi: AuthApi,
    private val api: ApiService,
    private val session: SessionManager
) : ApuntesRepository {

    override suspend fun login(nombre: String, password: String) {
        session.saveSession(authApi.login(LoginRequest(nombre.trim(), password)))
    }

    override suspend fun register(nombre: String, password: String, carrera: String) {
        session.saveSession(authApi.register(RegisterRequest(nombre.trim(), password, carrera.trim())))
    }

    override suspend fun logout() {
        val refresh = session.getRefreshToken()
        // Se intenta revocar en el servidor; aunque falle, se borra la sesión local.
        runCatching { if (refresh != null) authApi.logout(RefreshRequest(refresh)) }
        session.clear()
    }

    override suspend fun getMaterias() = api.getMaterias()
    override suspend fun getMateria(id: Int) = api.getMateria(id)
    override suspend fun createMateria(nombre: String, docente: String) =
        api.createMateria(MateriaRequest(nombre.trim(), docente.trim()))

    override suspend fun getUnidades(materiaId: Int) = api.getUnidades(materiaId)
    override suspend fun getUnidad(id: Int) = api.getUnidad(id)
    override suspend fun createUnidad(materiaId: Int) = api.createUnidad(materiaId)
    override suspend fun cerrarUnidad(id: Int) = api.cerrarUnidad(id)

    override suspend fun getTemas(unidadId: Int) = api.getTemas(unidadId)
    override suspend fun createTema(unidadId: Int, nombre: String) =
        api.createTema(unidadId, TemaRequest(nombre.trim()))

    override suspend fun getApuntes(unidadId: Int) = api.getApuntes(unidadId)

    override suspend fun createApunte(temaId: Int, imagen: File, textoOcr: String?): Apunte {
        val text = "text/plain".toMediaType()
        val part = MultipartBody.Part.createFormData(
            "imagen", imagen.name, imagen.asRequestBody("image/jpeg".toMediaType())
        )
        return api.createApunte(
            temaId = temaId.toString().toRequestBody(text),
            textoOcr = textoOcr?.take(5000)?.toRequestBody(text),
            imagen = part
        )
    }
}
