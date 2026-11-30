package com.example.apuntes.ui.theme.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.apuntes.buscarMateria
import com.example.apuntes.buscarTema
import com.example.apuntes.data.Materia
import com.example.apuntes.data.RetrofitClient
import com.example.apuntes.data.Tema
import com.example.apuntes.data.Unidad
import com.example.apuntes.leerTextoDeFoto
import com.example.apuntes.mensajeError
import com.example.apuntes.reducirFoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

/**
 * Registro de apunte. Se "autocompleta":
 *  - Materia: la de la pantalla donde se tomó la foto, o la que encuentre el escáner
 *    (por nombre de materia o de docente).
 *  - Unidad: la que esté en curso.
 *  - Tema: si su nombre aparece en el texto de la foto. Si no, queda sin elegir.
 *  - Fecha: la pone el servidor.
 */
@Composable
fun RegistroApunteScreen(
    rutaFoto: String,
    materiaIdInicial: Int, // -1 si la foto no se tomó dentro de una materia
    nombreUsuario: String?,
    onCerrarSesion: () -> Unit,
    onListo: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var foto by remember { mutableStateOf(File(rutaFoto)) }
    var textoFoto by remember { mutableStateOf("") }
    var materias by remember { mutableStateOf<List<Materia>>(emptyList()) }
    var materia by remember { mutableStateOf<Materia?>(null) }
    var unidad by remember { mutableStateOf<Unidad?>(null) }
    var temas by remember { mutableStateOf<List<Tema>>(emptyList()) }
    var tema by remember { mutableStateOf<Tema?>(null) }
    var mensaje by remember { mutableStateOf<String?>("Escaneando apunte...") }
    var guardando by remember { mutableStateOf(false) }

    // Al elegir una materia: busca su unidad en curso, sus temas y sugiere el tema
    suspend fun elegirMateria(m: Materia) {
        materia = m
        unidad = null
        temas = emptyList()
        tema = null
        mensaje = null
        try {
            val enCurso = RetrofitClient.api.getUnidades(m.id).find { it.estado == "en_curso" }
            if (enCurso == null) {
                mensaje = "Esta materia no tiene una unidad en curso"
                return
            }
            unidad = enCurso
            temas = RetrofitClient.api.getTemas(enCurso.id)
            if (temas.isEmpty()) mensaje = "La unidad no tiene temas, agrega uno primero"
            tema = buscarTema(textoFoto, temas)
        } catch (e: Exception) {
            mensaje = mensajeError(e)
        }
    }

    // Al abrir la pantalla: reducir foto, escanear texto y autocompletar
    LaunchedEffect(Unit) {
        try {
            val original = File(rutaFoto)
            foto = withContext(Dispatchers.IO) {
                reducirFoto(original, File(context.cacheDir, "subir_${original.name}"))
            }
            textoFoto = leerTextoDeFoto(context, foto)
            materias = RetrofitClient.api.getMaterias()
            mensaje = null

            val sugerida = materias.find { it.id == materiaIdInicial } ?: buscarMateria(textoFoto, materias)
            if (sugerida != null) elegirMateria(sugerida)
        } catch (e: Exception) {
            mensaje = mensajeError(e)
        }
    }

    Scaffold(topBar = { BarraUsuario(nombreUsuario, onCerrarSesion) }) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text("Registro de apunte", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))

            AsyncImage(
                model = foto,
                contentDescription = "Foto del apunte",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().aspectRatio(1f).border(3.dp, Color.Black)
            )

            Spacer(Modifier.height(16.dp))
            Text("Materia", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            ListaDesplegable(
                opciones = materias.map { "${it.nombre} - ${it.docente}" },
                seleccionada = materia?.let { "${it.nombre} - ${it.docente}" },
                textoVacio = "Selecciona una materia",
                onElegir = { i -> scope.launch { elegirMateria(materias[i]) } },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))
            Text("Unidad ${unidad?.numero ?: "-"}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Tema:", fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                ListaDesplegable(
                    opciones = temas.map { it.nombre },
                    seleccionada = tema?.nombre,
                    textoVacio = "Selecciona un tema",
                    onElegir = { i -> tema = temas[i] },
                    modifier = Modifier.weight(1f)
                )
            }

            mensaje?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = Color.Red)
            }

            Spacer(Modifier.height(28.dp))
            BotonMorado(
                texto = if (guardando) "Guardando..." else "Registrar",
                habilitado = tema != null && !guardando,
                modifier = Modifier.fillMaxWidth(0.6f).align(Alignment.CenterHorizontally),
                onClick = {
                    val temaElegido = tema ?: return@BotonMorado
                    scope.launch {
                        guardando = true
                        try {
                            val texto = "text/plain".toMediaType()
                            val imagen = MultipartBody.Part.createFormData(
                                "imagen", foto.name, foto.asRequestBody("image/jpeg".toMediaType())
                            )
                            RetrofitClient.api.crearApunte(
                                temaId = temaElegido.id.toString().toRequestBody(texto),
                                textoOcr = textoFoto.take(5000).toRequestBody(texto),
                                imagen = imagen
                            )
                            File(rutaFoto).delete()
                            foto.delete()
                            onListo()
                        } catch (e: Exception) {
                            mensaje = mensajeError(e)
                        }
                        guardando = false
                    }
                }
            )
        }
    }
}
