package com.example.apuntes.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val formatoMx = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", Locale("es", "MX"))

/** "2026-11-29" -> "domingo 29 de noviembre de 2026" */
fun formatearFecha(iso: String): String =
    runCatching { LocalDate.parse(iso.take(10)).format(formatoMx).replaceFirstChar { it.uppercase() } }
        .getOrDefault(iso)
