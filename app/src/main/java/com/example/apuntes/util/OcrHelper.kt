package com.example.apuntes.util

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import kotlin.coroutines.resume

/** Escáner de texto en el dispositivo (ML Kit). No necesita internet. */
object OcrHelper {

    private val recognizer by lazy { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }

    /** Devuelve el texto encontrado en la imagen, o "" si no se pudo leer. */
    suspend fun leerTexto(context: Context, file: File): String {
        val image = runCatching { InputImage.fromFilePath(context, Uri.fromFile(file)) }
            .getOrElse { return "" }
        return suspendCancellableCoroutine { cont ->
            recognizer.process(image)
                .addOnSuccessListener { cont.resume(it.text) }
                .addOnFailureListener { cont.resume("") }
        }
    }
}
