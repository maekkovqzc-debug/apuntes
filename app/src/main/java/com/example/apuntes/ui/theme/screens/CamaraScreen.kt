package com.example.apuntes.ui.theme.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import java.io.File

/**
 * Pide permiso, muestra la cámara, toma la foto y enseña una vista previa
 * con "Repetir" o "Aceptar" antes de pasar al registro del apunte.
 */
@Composable
fun CamaraScreen(onCancelar: () -> Unit, onFotoAceptada: (File) -> Unit) {
    val context = LocalContext.current
    val activity = context as ComponentActivity

    var tienePermiso by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        tienePermiso = it
    }
    LaunchedEffect(Unit) {
        if (!tienePermiso) pedirPermiso.launch(Manifest.permission.CAMERA)
    }

    var foto by remember { mutableStateOf<File?>(null) }
    val imageCapture = remember { ImageCapture.Builder().build() }

    // Apaga la cámara al salir de la pantalla
    DisposableEffect(Unit) {
        onDispose { ProcessCameraProvider.getInstance(context).get().unbindAll() }
    }

    Box(Modifier.fillMaxSize().background(Color.Black).systemBarsPadding()) {
        val fotoTomada = foto

        if (!tienePermiso) {
            // ---- Sin permiso ----
            Column(
                Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Se necesita permiso para usar la cámara", color = Color.White)
                BotonMorado("Dar permiso", { pedirPermiso.launch(Manifest.permission.CAMERA) })
                BotonMorado("Cancelar", onCancelar)
            }
        } else if (fotoTomada == null) {
            // ---- Cámara en vivo ----
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val proveedorFuturo = ProcessCameraProvider.getInstance(ctx)
                    proveedorFuturo.addListener({
                        val proveedor = proveedorFuturo.get()
                        val preview = Preview.Builder().build()
                        preview.setSurfaceProvider(previewView.surfaceProvider)
                        proveedor.unbindAll()
                        proveedor.bindToLifecycle(
                            activity, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture
                        )
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                }
            )
            Row(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BotonMorado("Cancelar", onCancelar)
                BotonMorado("Tomar foto", onClick = {
                    val archivo = File(context.cacheDir, "foto_${System.currentTimeMillis()}.jpg")
                    val opciones = ImageCapture.OutputFileOptions.Builder(archivo).build()
                    imageCapture.takePicture(
                        opciones,
                        ContextCompat.getMainExecutor(context),
                        object : ImageCapture.OnImageSavedCallback {
                            override fun onImageSaved(resultado: ImageCapture.OutputFileResults) {
                                foto = archivo
                            }

                            override fun onError(e: ImageCaptureException) {}
                        }
                    )
                })
            }
        } else {
            // ---- Vista previa de la foto ----
            AsyncImage(
                model = fotoTomada,
                contentDescription = "Vista previa",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
            Row(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BotonMorado("Repetir", onClick = {
                    fotoTomada.delete()
                    foto = null
                })
                BotonMorado("Aceptar", onClick = { onFotoAceptada(fotoTomada) })
            }
        }
    }
}
