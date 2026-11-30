package com.example.apuntes.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.FileOutputStream

object ImageUtils {

    /**
     * Reduce la foto (lado mayor máx. 1600 px, JPEG 80%) y la endereza según EXIF.
     * Resultado típico: 300–700 KB, legible para apuntes y muy por debajo del
     * límite de 4.5 MB por petición de Vercel.
     */
    fun prepararParaSubir(original: File, destino: File, maxLado: Int = 1600, calidad: Int = 80): File {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(original.absolutePath, bounds)

        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxLado) sample *= 2

        val decoded = BitmapFactory.decodeFile(
            original.absolutePath,
            BitmapFactory.Options().apply { inSampleSize = sample }
        ) ?: return original

        val escala = maxLado.toFloat() / maxOf(decoded.width, decoded.height)
        val matrix = Matrix().apply {
            if (escala < 1f) postScale(escala, escala)
            postRotate(rotacionExif(original).toFloat())
        }
        val resultado = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)

        FileOutputStream(destino).use { resultado.compress(Bitmap.CompressFormat.JPEG, calidad, it) }
        if (resultado !== decoded) decoded.recycle()
        resultado.recycle()
        return destino
    }

    private fun rotacionExif(file: File): Int = when (
        ExifInterface(file.absolutePath).getAttributeInt(
            ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
        )
    ) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90
        ExifInterface.ORIENTATION_ROTATE_180 -> 180
        ExifInterface.ORIENTATION_ROTATE_270 -> 270
        else -> 0
    }
}
