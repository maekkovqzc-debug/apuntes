package com.example.apuntes

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import com.example.apuntes.data.ApiError
import com.example.apuntes.data.Materia
import com.example.apuntes.data.Tema
import com.google.gson.Gson
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import retrofit2.HttpException
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.Normalizer
import kotlin.coroutines.resume

// ======================= Mensajes de error =======================

fun mensajeError(e: Exception): String = when (e) {
    is HttpException -> {
        // FastAPI manda {"detail": "mensaje"}
        val detalle = try {
            Gson().fromJson(e.response()?.errorBody()?.string(), ApiError::class.java)?.detail
        } catch (ex: Exception) {
            null
        }
        detalle ?: "Error del servidor (${e.code()})"
    }
    is IOException -> "Sin conexión con el servidor"
    else -> e.message ?: "Ocurrió un error"
}

// ======================= Fechas =======================

/** "2026-11-29" -> "29/11/2026" */
fun formatearFecha(fecha: String): String {
    val partes = fecha.take(10).split("-")
    return if (partes.size == 3) "${partes[2]}/${partes[1]}/${partes[0]}" else fecha
}

// ======================= Coincidencias del escáner =======================

/** Quita mayúsculas, acentos y signos: "Apuntadores." -> "apuntadores" */
fun normalizar(texto: String): String {
    val sinAcentos = Normalizer.normalize(texto.lowercase(), Normalizer.Form.NFD)
        .replace("\\p{Mn}+".toRegex(), "")
    return sinAcentos.replace("[^a-z0-9]+".toRegex(), " ").trim()
}

/** ¿La palabra o frase aparece completa dentro del texto? */
fun contiene(texto: String, buscar: String): Boolean {
    val b = normalizar(buscar)
    if (b.length < 3) return false
    return " ${normalizar(texto)} ".contains(" $b ")
}

/** Busca primero el nombre de la materia; si no, el docente (solo si tiene una materia). */
fun buscarMateria(texto: String, materias: List<Materia>): Materia? {
    val porNombre = materias.filter { contiene(texto, it.nombre) }
    if (porNombre.isNotEmpty()) return porNombre.maxByOrNull { it.nombre.length }

    val porDocente = materias.filter { contiene(texto, it.docente) }
    return if (porDocente.size == 1) porDocente[0] else null
}

/** Tema cuyo nombre aparece en el texto, o null si no hay ninguno. */
fun buscarTema(texto: String, temas: List<Tema>): Tema? =
    temas.filter { contiene(texto, it.nombre) }.maxByOrNull { it.nombre.length }

// ======================= Escáner (ML Kit) =======================

/** Lee el texto de la foto. Devuelve "" si no encuentra nada. */
suspend fun leerTextoDeFoto(context: Context, foto: File): String {
    val imagen = InputImage.fromFilePath(context, Uri.fromFile(foto))
    val lector = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    return suspendCancellableCoroutine { cont ->
        lector.process(imagen)
            .addOnSuccessListener { cont.resume(it.text) }
            .addOnFailureListener { cont.resume("") }
    }
}

// ======================= Reducir la foto =======================

/**
 * Achica la foto (máx. 1600 px) y la guarda en JPEG al 80 %.
 * Pesa unos 300–700 KB: así cabe en el límite de 4.5 MB de Vercel.
 */
fun reducirFoto(original: File, destino: File): File {
    // 1. Leer la foto en tamaño reducido
    val opciones = BitmapFactory.Options()
    opciones.inJustDecodeBounds = true
    BitmapFactory.decodeFile(original.path, opciones)
    var escala = 1
    while (maxOf(opciones.outWidth, opciones.outHeight) / (escala * 2) >= 1600) escala *= 2
    opciones.inJustDecodeBounds = false
    opciones.inSampleSize = escala
    val bitmap = BitmapFactory.decodeFile(original.path, opciones) ?: return original

    // 2. Enderezar según cómo se tomó la foto
    val orientacion = ExifInterface(original.path)
        .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
    val grados = when (orientacion) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
    }
    val matriz = Matrix()
    matriz.postRotate(grados)
    val derecha = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matriz, true)

    // 3. Guardar en JPEG
    FileOutputStream(destino).use { derecha.compress(Bitmap.CompressFormat.JPEG, 80, it) }
    return destino
}
