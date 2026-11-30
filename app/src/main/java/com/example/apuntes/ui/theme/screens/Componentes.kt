package com.example.apuntes.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.apuntes.R
import com.example.apuntes.ui.theme.Morado
import com.example.apuntes.ui.theme.RosaBarra

/** Barra rosa de arriba: usuario a la izquierda y "Cerrar sesión" a la derecha. */
@Composable
fun BarraUsuario(nombre: String?, onCerrarSesion: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(RosaBarra)
            .statusBarsPadding()
            .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            nombre ?: "Usuario",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onCerrarSesion) {
            Text("Cerrar\nsesión", color = Color.Black, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
}

/** Botón morado (en los mockups todo lo morado es botón). */
@Composable
fun BotonMorado(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = habilitado,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Morado, contentColor = Color.White)
    ) {
        Text(texto, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

/** Botón redondo de la cámara. */
@Composable
fun BotonCamara(onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        shape = CircleShape,
        containerColor = Morado,
        modifier = Modifier.size(72.dp)
    ) {
        Icon(
            painterResource(R.drawable.ic_camera),
            contentDescription = "Cámara",
            tint = Color.White,
            modifier = Modifier.size(36.dp)
        )
    }
}

/** Etiqueta rosa "Terminada" / "En curso" (no es botón). */
@Composable
fun EtiquetaEstado(estado: String) {
    Text(
        text = if (estado == "en_curso") "En curso" else "Terminada",
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .background(RosaBarra, RoundedCornerShape(50))
            .padding(horizontal = 14.dp, vertical = 8.dp)
    )
}

/** Campo de texto con su etiqueta arriba. */
@Composable
fun Campo(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    esContrasena: Boolean = false
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(etiqueta, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = valor,
            onValueChange = onCambio,
            singleLine = true,
            visualTransformation = if (esContrasena) PasswordVisualTransformation() else VisualTransformation.None,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** Lista desplegable sencilla. */
@Composable
fun ListaDesplegable(
    opciones: List<String>,
    seleccionada: String?,
    textoVacio: String,
    onElegir: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var abierta by remember { mutableStateOf(false) }
    Box(modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .border(2.dp, Color.Black)
                .clickable { abierta = true }
                .padding(10.dp)
        ) {
            Text(seleccionada ?: textoVacio, modifier = Modifier.weight(1f))
            Text("▼")
        }
        DropdownMenu(expanded = abierta, onDismissRequest = { abierta = false }) {
            opciones.forEachIndexed { i, opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = { abierta = false; onElegir(i) }
                )
            }
        }
    }
}
