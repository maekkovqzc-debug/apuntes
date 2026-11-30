package com.example.apuntes.ui.theme.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.apuntes.data.MateriaRequest
import com.example.apuntes.data.RetrofitClient
import com.example.apuntes.data.TemaRequest
import com.example.apuntes.mensajeError
import kotlinx.coroutines.launch

/**
 * Una sola pantalla para registrar:
 *  - tipo "materia": pide nombre y docente.
 *  - tipo "unidad":  id = materia. El número es automático (última + 1, o 1).
 *  - tipo "tema":    id = unidad actual. Pide el nombre.
 */
@Composable
fun RegistroScreen(
    tipo: String,
    id: Int,
    nombreUsuario: String?,
    onCerrarSesion: () -> Unit,
    onListo: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var docente by remember { mutableStateOf("") }
    var info by remember { mutableStateOf("") } // texto informativo (materia / unidad)
    var error by remember { mutableStateOf<String?>(null) }
    var guardando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Datos que solo se muestran
    LaunchedEffect(Unit) {
        try {
            if (tipo == "unidad") {
                val materia = RetrofitClient.api.getMateria(id)
                val unidades = RetrofitClient.api.getUnidades(id)
                val siguiente = (unidades.maxOfOrNull { it.numero } ?: 0) + 1
                info = "Materia: ${materia.nombre}\nSe creará la Unidad $siguiente"
            }
            if (tipo == "tema") {
                val unidad = RetrofitClient.api.getUnidad(id)
                info = "Unidad ${unidad.numero}"
            }
        } catch (e: Exception) {
            error = mensajeError(e)
        }
    }

    Scaffold(topBar = { BarraUsuario(nombreUsuario, onCerrarSesion) }) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(32.dp))
            Text(
                "Registro $tipo",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(24.dp))

            if (tipo == "materia") {
                Campo("Nombre", nombre, { nombre = it })
                Campo("Docente", docente, { docente = it })
            }
            if (tipo == "tema") {
                Campo("Nombre", nombre, { nombre = it })
            }
            if (info.isNotEmpty()) {
                Text(info, fontSize = 18.sp, modifier = Modifier.fillMaxWidth())
            }

            error?.let { Text(it, color = Color.Red) }
            Spacer(Modifier.height(32.dp))

            BotonMorado(
                texto = if (guardando) "Guardando..." else "Registrar",
                habilitado = !guardando,
                modifier = Modifier.fillMaxWidth(0.6f),
                onClick = {
                    if (tipo != "unidad" && nombre.isBlank() || tipo == "materia" && docente.isBlank()) {
                        error = "Llena todos los campos"
                        return@BotonMorado
                    }
                    scope.launch {
                        guardando = true
                        error = null
                        try {
                            when (tipo) {
                                "materia" -> RetrofitClient.api.crearMateria(MateriaRequest(nombre.trim(), docente.trim()))
                                "unidad" -> RetrofitClient.api.crearUnidad(id)
                                "tema" -> RetrofitClient.api.crearTema(id, TemaRequest(nombre.trim()))
                            }
                            onListo()
                        } catch (e: Exception) {
                            error = mensajeError(e)
                        }
                        guardando = false
                    }
                }
            )
        }
    }
}
