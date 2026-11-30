package com.example.apuntes.ui.theme.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.example.apuntes.data.LoginRequest
import com.example.apuntes.data.RetrofitClient
import com.example.apuntes.mensajeError
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(onEntrar: () -> Unit, onCrearCuenta: () -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var cargando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(80.dp))
        Text("Inicio de sesión", fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(48.dp))

        Campo("Nombre", nombre, { nombre = it })
        Campo("Contraseña", contrasena, { contrasena = it }, esContrasena = true)

        error?.let { Text(it, color = Color.Red) }
        Spacer(Modifier.height(32.dp))

        BotonMorado(
            texto = if (cargando) "Entrando..." else "Iniciar sesión",
            habilitado = !cargando,
            modifier = Modifier.fillMaxWidth(0.7f),
            onClick = {
                if (nombre.isBlank() || contrasena.isBlank()) {
                    error = "Escribe tu nombre y contraseña"
                    return@BotonMorado
                }
                scope.launch {
                    cargando = true
                    error = null
                    try {
                        val respuesta = RetrofitClient.authApi.login(LoginRequest(nombre.trim(), contrasena))
                        RetrofitClient.session.guardarSesion(respuesta)
                        onEntrar()
                    } catch (e: Exception) {
                        error = mensajeError(e)
                    }
                    cargando = false
                }
            }
        )
        TextButton(onClick = onCrearCuenta) {
            Text("¿No tienes cuenta? Crear cuenta")
        }
    }
}
