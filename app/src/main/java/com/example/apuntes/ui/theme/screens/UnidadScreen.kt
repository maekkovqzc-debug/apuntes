package com.example.apuntes.ui.theme.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.apuntes.data.Apunte
import com.example.apuntes.data.RetrofitClient
import com.example.apuntes.data.Tema
import com.example.apuntes.data.Unidad
import com.example.apuntes.formatearFecha
import com.example.apuntes.mensajeError
import kotlinx.coroutines.launch

@Composable
fun UnidadScreen(
    unidadId: Int,
    nombreUsuario: String?,
    onCerrarSesion: () -> Unit,
    onAgregarTema: () -> Unit,
    onCamara: () -> Unit
) {
    var unidad by remember { mutableStateOf<Unidad?>(null) }
    var temas by remember { mutableStateOf<List<Tema>>(emptyList()) }
    var apuntes by remember { mutableStateOf<List<Apunte>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    var mostrarAlerta by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        try {
            unidad = RetrofitClient.api.getUnidad(unidadId)
            temas = RetrofitClient.api.getTemas(unidadId)
            apuntes = RetrofitClient.api.getApuntes(unidadId)
        } catch (e: Exception) {
            error = mensajeError(e)
        }
    }

    val enCurso = unidad?.estado == "en_curso"

    Scaffold(
        topBar = { BarraUsuario(nombreUsuario, onCerrarSesion) },
        floatingActionButton = { if (enCurso) BotonCamara(onCamara) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Apuntes", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Unidad ${unidad?.numero ?: ""}", fontWeight = FontWeight.Bold)
            }
            error?.let { Text(it, color = Color.Red) }

            // Por cada tema: sus apuntes agrupados por fecha
            for (tema in temas) {
                Spacer(Modifier.height(16.dp))
                Text("Tema: ${tema.nombre}", fontSize = 22.sp, fontWeight = FontWeight.Bold)

                val porFecha = apuntes.filter { it.temaId == tema.id }
                    .sortedBy { it.fecha }
                    .groupBy { it.fecha }

                if (porFecha.isEmpty()) Text("Sin apuntes todavía", color = Color.Gray)

                for ((fecha, fotos) in porFecha) {
                    Spacer(Modifier.height(8.dp))
                    Text(formatearFecha(fecha), fontWeight = FontWeight.Bold)
                    // 3 fotos por fila
                    for (fila in fotos.chunked(3)) {
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (apunte in fila) {
                                AsyncImage(
                                    model = apunte.imagenUrl,
                                    contentDescription = "Apunte",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .border(3.dp, Color.Black)
                                )
                            }
                            // Rellena los huecos para que las fotos no se estiren
                            repeat(3 - fila.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }

            // Si la unidad ya está terminada no se muestran estos botones
            if (enCurso) {
                Spacer(Modifier.height(24.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    BotonMorado("Cerrar\nunidad", onClick = { mostrarAlerta = true })
                    BotonMorado("Agregar\ntema", onClick = onAgregarTema)
                }
            }
            Spacer(Modifier.height(80.dp))
        }
    }

    if (mostrarAlerta) {
        AlertDialog(
            onDismissRequest = { mostrarAlerta = false },
            text = { Text("Si se cierra la unidad ya no podrás añadir más apuntes, ¿desea cerrar la unidad?") },
            confirmButton = {
                TextButton(onClick = {
                    mostrarAlerta = false
                    scope.launch {
                        try {
                            unidad = RetrofitClient.api.cerrarUnidad(unidadId) // estado = "terminada"
                        } catch (e: Exception) {
                            error = mensajeError(e)
                        }
                    }
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarAlerta = false }) { Text("Cancelar") }
            }
        )
    }
}
