package com.example.apuntes.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.unit.sp
import com.example.apuntes.data.Materia
import com.example.apuntes.data.RetrofitClient
import com.example.apuntes.data.Unidad
import com.example.apuntes.mensajeError
import com.example.apuntes.ui.theme.RosaTarjeta

@Composable
fun MateriaScreen(
    materiaId: Int,
    nombreUsuario: String?,
    onCerrarSesion: () -> Unit,
    onAbrirUnidad: (Int) -> Unit,
    onAgregarUnidad: () -> Unit,
    onCamara: () -> Unit
) {
    var materia by remember { mutableStateOf<Materia?>(null) }
    var unidades by remember { mutableStateOf<List<Unidad>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            materia = RetrofitClient.api.getMateria(materiaId)
            unidades = RetrofitClient.api.getUnidades(materiaId).sortedBy { it.numero }
        } catch (e: Exception) {
            error = mensajeError(e)
        }
        cargando = false
    }

    // No se puede agregar unidad si hay una en curso
    val hayUnidadEnCurso = unidades.any { it.estado == "en_curso" }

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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                materia?.nombre ?: "",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )
            error?.let { Text(it, color = Color.Red) }

            for (unidad in unidades) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(RosaTarjeta)
                        .padding(20.dp)
                ) {
                    Text("Unidad ${unidad.numero}", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EtiquetaEstado(unidad.estado)
                        BotonMorado("Mostrar", onClick = { onAbrirUnidad(unidad.id) })
                    }
                }
            }

            BotonMorado(
                "Agregar unidad",
                onClick = onAgregarUnidad,
                habilitado = !cargando && !hayUnidadEnCurso,
                modifier = Modifier.fillMaxWidth(0.65f)
            )
            if (hayUnidadEnCurso) {
                Text("Cierra la unidad en curso para agregar otra", fontSize = 12.sp)
            }
            Spacer(Modifier.height(80.dp))
        }
    }
}
