package com.example.apuntes.data.repository

import com.example.apuntes.data.model.Apunte
import com.example.apuntes.data.model.Materia
import com.example.apuntes.data.model.Tema
import com.example.apuntes.data.model.Unidad
import java.io.File

/**
 * Contrato único que usan las pantallas. Hay dos implementaciones:
 *  - RemoteApuntesRepository: habla con el backend (FastAPI + Neon).
 *  - FakeApuntesRepository: datos en memoria para probar la interfaz sin servidor.
 */
interface ApuntesRepository {
    suspend fun login(nombre: String, password: String)
    suspend fun register(nombre: String, password: String, carrera: String)
    suspend fun logout()

    suspend fun getMaterias(): List<Materia>
    suspend fun getMateria(id: Int): Materia
    suspend fun createMateria(nombre: String, docente: String): Materia

    suspend fun getUnidades(materiaId: Int): List<Unidad>
    suspend fun getUnidad(id: Int): Unidad
    suspend fun createUnidad(materiaId: Int): Unidad
    suspend fun cerrarUnidad(id: Int): Unidad

    suspend fun getTemas(unidadId: Int): List<Tema>
    suspend fun createTema(unidadId: Int, nombre: String): Tema

    suspend fun getApuntes(unidadId: Int): List<Apunte>
    suspend fun createApunte(temaId: Int, imagen: File, textoOcr: String?): Apunte
}
