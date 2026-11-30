package com.example.apuntes.data.repository

import android.content.Context
import android.net.Uri
import com.example.apuntes.data.local.SessionManager
import com.example.apuntes.data.model.Apunte
import com.example.apuntes.data.model.EstadoUnidad
import com.example.apuntes.data.model.Materia
import com.example.apuntes.data.model.Tema
import com.example.apuntes.data.model.TokenResponse
import com.example.apuntes.data.model.Unidad
import com.example.apuntes.data.model.Usuario
import kotlinx.coroutines.delay
import java.io.File
import java.time.LocalDate
import java.time.ZoneId

/**
 * Backend falso EN MEMORIA para ver y probar la interfaz sin servidor.
 * Imita las mismas reglas que tendrá el backend real.
 * Se activa con USE_FAKE_BACKEND = true en app/build.gradle.kts.
 */
class FakeApuntesRepository(
    private val context: Context,
    private val session: SessionManager
) : ApuntesRepository {

    private val materias = mutableListOf(
        Materia(1, "Estructura de datos", "Juan Pérez"),
        Materia(2, "Cálculo integral", "María López")
    )
    private val unidades = mutableListOf(
        Unidad(1, 1, 1, EstadoUnidad.TERMINADA),
        Unidad(2, 1, 2, EstadoUnidad.EN_CURSO),
        Unidad(3, 2, 1, EstadoUnidad.EN_CURSO)
    )
    private val temas = mutableListOf(
        Tema(1, 1, "Arreglos"),
        Tema(2, 2, "Apuntadores"),
        Tema(3, 2, "Listas enlazadas"),
        Tema(4, 3, "Integral indefinida")
    )
    private val apuntes = mutableListOf<Apunte>()
    private var nextId = 100

    private suspend fun simulaRed() = delay(300)

    private fun error(msg: String): Nothing = throw IllegalStateException(msg)

    override suspend fun login(nombre: String, password: String) {
        simulaRed()
        if (nombre.isBlank() || password.isBlank()) error("Escribe tu nombre y contraseña")
        session.saveSession(
            TokenResponse("fake-access", "fake-refresh", "bearer", 3600, Usuario(1, nombre.trim(), "Ingeniería"))
        )
    }

    override suspend fun register(nombre: String, password: String, carrera: String) {
        simulaRed()
        session.saveSession(
            TokenResponse("fake-access", "fake-refresh", "bearer", 3600, Usuario(1, nombre.trim(), carrera.trim()))
        )
    }

    override suspend fun logout() = session.clear()

    override suspend fun getMaterias(): List<Materia> { simulaRed(); return materias.toList() }

    override suspend fun getMateria(id: Int) = materias.firstOrNull { it.id == id } ?: error("Materia no encontrada")

    override suspend fun createMateria(nombre: String, docente: String): Materia {
        simulaRed()
        if (materias.any { it.nombre.equals(nombre.trim(), true) && it.docente.equals(docente.trim(), true) })
            error("Esa materia ya está registrada")
        return Materia(nextId++, nombre.trim(), docente.trim()).also { materias += it }
    }

    override suspend fun getUnidades(materiaId: Int): List<Unidad> {
        simulaRed(); return unidades.filter { it.materiaId == materiaId }.sortedBy { it.numero }
    }

    override suspend fun getUnidad(id: Int) = unidades.firstOrNull { it.id == id } ?: error("Unidad no encontrada")

    override suspend fun createUnidad(materiaId: Int): Unidad {
        simulaRed()
        val deMateria = unidades.filter { it.materiaId == materiaId }
        if (deMateria.any { it.enCurso }) error("Primero termina la unidad en curso")
        val numero = (deMateria.maxOfOrNull { it.numero } ?: 0) + 1
        return Unidad(nextId++, materiaId, numero, EstadoUnidad.EN_CURSO).also { unidades += it }
    }

    override suspend fun cerrarUnidad(id: Int): Unidad {
        simulaRed()
        val i = unidades.indexOfFirst { it.id == id }
        if (i < 0) error("Unidad no encontrada")
        unidades[i] = unidades[i].copy(estado = EstadoUnidad.TERMINADA)
        return unidades[i]
    }

    override suspend fun getTemas(unidadId: Int): List<Tema> {
        simulaRed(); return temas.filter { it.unidadId == unidadId }
    }

    override suspend fun createTema(unidadId: Int, nombre: String): Tema {
        simulaRed()
        if (getUnidad(unidadId).enCurso.not()) error("La unidad ya está terminada")
        return Tema(nextId++, unidadId, nombre.trim()).also { temas += it }
    }

    override suspend fun getApuntes(unidadId: Int): List<Apunte> {
        simulaRed()
        val ids = temas.filter { it.unidadId == unidadId }.map { it.id }.toSet()
        return apuntes.filter { it.temaId in ids }
    }

    override suspend fun createApunte(temaId: Int, imagen: File, textoOcr: String?): Apunte {
        simulaRed()
        val tema = temas.firstOrNull { it.id == temaId } ?: error("Tema no encontrado")
        if (!getUnidad(tema.unidadId).enCurso) error("La unidad ya está terminada")
        // Copia la foto a almacenamiento interno para que no se borre con la caché
        val dir = File(context.filesDir, "apuntes_fake").apply { mkdirs() }
        val destino = File(dir, "apunte_${nextId}.jpg")
        imagen.copyTo(destino, overwrite = true)
        val fecha = LocalDate.now(ZoneId.of("America/Mexico_City")).toString()
        return Apunte(nextId++, temaId, fecha, Uri.fromFile(destino).toString()).also { apuntes += it }
    }
}
