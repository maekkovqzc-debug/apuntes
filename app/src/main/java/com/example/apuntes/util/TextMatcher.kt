package com.example.apuntes.util

import com.example.apuntes.data.model.Materia
import com.example.apuntes.data.model.Tema
import java.text.Normalizer

/**
 * Busca coincidencias entre el texto escaneado de la foto y lo que hay en la BD.
 * Ignora mayúsculas, acentos y signos de puntuación, y compara palabras completas
 * (así "apuntadores" en el texto coincide con el tema "Apuntadores").
 */
object TextMatcher {

    private val acentos = "\\p{Mn}+".toRegex()
    private val noAlfanumerico = "[^a-z0-9ñ]+".toRegex()

    fun normalize(s: String): String {
        val sinAcentos = Normalizer.normalize(s.lowercase().replace("ñ", "\u0000"), Normalizer.Form.NFD)
            .replace(acentos, "")
            .replace("\u0000", "ñ")
        return sinAcentos.replace(noAlfanumerico, " ").trim()
    }

    /** ¿El texto contiene la frase completa (como palabras completas)? */
    fun contains(textoNormalizado: String, candidato: String): Boolean {
        val c = normalize(candidato)
        if (c.length < 3) return false
        return " $textoNormalizado ".contains(" $c ")
    }

    /**
     * 1) Si el nombre de una materia aparece en el texto, gana (la coincidencia más larga).
     * 2) Si no, si aparece el nombre de un docente y solo tiene UNA materia, se elige esa.
     */
    fun matchMateria(texto: String, materias: List<Materia>): Materia? {
        val t = normalize(texto)
        if (t.isBlank()) return null

        materias.filter { contains(t, it.nombre) }
            .maxByOrNull { it.nombre.length }
            ?.let { return it }

        // Si el docente da varias materias no podemos saber cuál es: no se elige nada.
        return materias.filter { contains(t, it.docente) }.singleOrNull()
    }

    /** Tema cuyo nombre aparece en el texto (el más largo si hay varios). */
    fun matchTema(texto: String, temas: List<Tema>): Tema? {
        val t = normalize(texto)
        if (t.isBlank()) return null
        return temas.filter { contains(t, it.nombre) }.maxByOrNull { it.nombre.length }
    }
}
