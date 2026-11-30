package com.example.apuntes.util

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

/**
 * Detecta una sacudida del teléfono con el acelerómetro.
 * Umbral 2.7 g y espera de 1.5 s entre sacudidas para no abrir la cámara dos veces.
 */
class ShakeDetector(private val onShake: () -> Unit) : SensorEventListener {

    private var ultimaSacudida = 0L

    override fun onSensorChanged(event: SensorEvent) {
        val (x, y, z) = event.values
        val gX = x / SensorManager.GRAVITY_EARTH
        val gY = y / SensorManager.GRAVITY_EARTH
        val gZ = z / SensorManager.GRAVITY_EARTH
        val fuerzaG = sqrt(gX * gX + gY * gY + gZ * gZ)

        if (fuerzaG > UMBRAL_G) {
            val ahora = System.currentTimeMillis()
            if (ahora - ultimaSacudida > ESPERA_MS) {
                ultimaSacudida = ahora
                onShake()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    companion object {
        private const val UMBRAL_G = 2.7f
        private const val ESPERA_MS = 1500L
    }
}
