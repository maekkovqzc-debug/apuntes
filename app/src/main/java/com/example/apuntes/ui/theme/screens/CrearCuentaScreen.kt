package com.example.apuntes.ui.theme.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.apuntes.data.RegisterRequest
import com.example.apuntes.data.RetrofitClient
import com.example.apuntes.mensajeError
import kotlinx.coroutines.launch

@Composable
fun CrearCuentaScreen(onCuentaCreada: () -> Unit, onRegresar: () -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf("") }
    var carrera by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var cargando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Crear cuenta", fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        Campo("Nombre", nombre, { nombre = it })
        Campo("Contraseña", contrasena, { contrasena = it }, esContrasena = true)
        Campo("Confirmar contraseña", confirmar, { confirmar = it }, esContrasena = true)
        Campo("Carrera", carrera, { carrera = it })

        error?.let { Text(it, color = Color.Red) }
        Spacer(Modifier.height(24.dp))

        BotonMorado(
            texto = if (cargando) "Creando..." else "Crear cuenta",
            habilitado = !cargando,
            modifier = Modifier.fillMaxWidth(0.7f),
            onClick = {
                error = when {
                    nombre.isBlank() || contrasena.isBlank() || carrera.isBlank() -> "Llena todos los campos"
                    contrasena.length < 8 -> "La contraseña debe tener al menos 8 caracteres"
                    contrasena != confirmar -> "Las contraseñas no coinciden"
                    else -> null
                }
                if (error != null) return@BotonMorado

                scope.launch {
                    cargando = true
                    try {
                        val respuesta = RetrofitClient.authApi.register(
                            RegisterRequest(nombre.trim(), contrasena, carrera.trim())
                        )
                        RetrofitClient.session.guardarSesion(respuesta)
                        onCuentaCreada()
                    } catch (e: Exception) {
                        error = mensajeError(e)
                    }
                    cargando = false
                }
            }
        )
        TextButton(onClick = onRegresar) { Text("Ya tengo cuenta") }
    }
}
