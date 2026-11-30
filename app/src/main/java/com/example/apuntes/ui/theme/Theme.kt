package com.example.apuntes.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Colores de los mockups
val RosaBarra = Color(0xFFFF6699)   // barra de arriba y estado de la unidad
val RosaTarjeta = Color(0xFFFFB3CC) // tarjetas
val Morado = Color(0xFFA349A4)      // todos los botones

@Composable
fun ApuntesTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Morado,
            onPrimary = Color.White,
            secondary = RosaBarra,
            background = Color.White,
            surface = Color.White
        ),
        content = content
    )
}
