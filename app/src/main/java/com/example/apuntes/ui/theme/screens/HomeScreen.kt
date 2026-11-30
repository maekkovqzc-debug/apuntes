package com.example.apuntes.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.apuntes.data.Materia
import com.example.apuntes.data.RetrofitClient
import com.example.apuntes.mensajeError
import com.example.apuntes.ui.theme.RosaTarjeta

@Composable
fun HomeScreen(
    nombreUsuario: String?,
    onCerrarSesion: () -> Unit,
    onAbrirMateria: (Int) -> Unit,
    onAgregarMateria: () -> Unit,
    onCamara: () -> Unit
) {
    var materias by remember { mutableStateOf<List<Materia>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }

    // Se ejecuta cada vez que se entra (o se regresa) a esta pantalla
    LaunchedEffect(Unit) {
        try {
            materias = RetrofitClient.api.getMaterias()
        } catch (e: Exception) {
            error = mensajeError(e)
        }
    }

    Scaffold(
        topBar = { BarraUsuario(nombreUsuario, onCerrarSesion) },
        floatingActionButton = { BotonCamara(onCamara) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            error?.let { Text(it, color = Color.Red) }

            for (materia in materias) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(RosaTarjeta)
                        .padding(16.dp)
                ) {
                    Text("Materia: ${materia.nombre}", fontWeight = FontWeight.Bold)
                    Text("Docente: ${materia.docente}", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    BotonMorado(
                        "Apuntes",
                        onClick = { onAbrirMateria(materia.id) },
                        modifier = Modifier.fillMaxWidth(0.6f).align(Alignment.CenterHorizontally)
                    )
                }
            }

            BotonMorado("Agregar materia", onAgregarMateria, Modifier.fillMaxWidth(0.65f))
            Spacer(Modifier.height(80.dp)) // espacio para el botón de la cámara
        }
    }
}
