package com.example.apuntes

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.apuntes.data.RefreshRequest
import com.example.apuntes.data.RetrofitClient
import com.example.apuntes.ui.theme.ApuntesTheme
import com.example.apuntes.ui.theme.screens.CamaraScreen
import com.example.apuntes.ui.theme.screens.CrearCuentaScreen
import com.example.apuntes.ui.theme.screens.HomeScreen
import com.example.apuntes.ui.theme.screens.LoginScreen
import com.example.apuntes.ui.theme.screens.MateriaScreen
import com.example.apuntes.ui.theme.screens.RegistroApunteScreen
import com.example.apuntes.ui.theme.screens.RegistroScreen
import com.example.apuntes.ui.theme.screens.UnidadScreen
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.math.sqrt

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var navController: NavHostController
    private lateinit var sensorManager: SensorManager
    private var ultimaSacudida = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        RetrofitClient.init(this)
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager

        // Si el refresh token vence, regresar al inicio de sesión
        RetrofitClient.alVencerSesion = { runOnUiThread { irALogin() } }

        val haySesion = runBlocking { RetrofitClient.session.haySesion() }

        setContent {
            ApuntesTheme {
                Surface {
                    Navegacion(if (haySesion) "home" else "login")
                }
            }
        }
    }

    private fun irALogin() {
        navController.navigate("login") {
            // borra todas las pantallas anteriores
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    // ======================= Pantallas =======================

    @Composable
    private fun Navegacion(inicio: String) {
        navController = rememberNavController()
        val nav = navController
        val scope = rememberCoroutineScope()
        val usuario by RetrofitClient.session.nombreUsuario.collectAsState(initial = null)

        val cerrarSesion: () -> Unit = {
            scope.launch {
                try {
                    val refresh = RetrofitClient.session.getRefreshToken()
                    if (refresh != null) RetrofitClient.authApi.logout(RefreshRequest(refresh))
                } catch (e: Exception) {
                    // aunque falle en el servidor, se borra la sesión en el teléfono
                }
                RetrofitClient.session.borrar()
                irALogin()
            }
        }

        NavHost(navController = nav, startDestination = inicio) {

            composable("login") {
                LoginScreen(
                    onEntrar = { nav.navigate("home") { popUpTo(nav.graph.id) { inclusive = true } } },
                    onCrearCuenta = { nav.navigate("crearCuenta") }
                )
            }

            composable("crearCuenta") {
                CrearCuentaScreen(
                    onCuentaCreada = { nav.navigate("home") { popUpTo(nav.graph.id) { inclusive = true } } },
                    onRegresar = { nav.popBackStack() }
                )
            }

            composable("home") {
                HomeScreen(
                    nombreUsuario = usuario,
                    onCerrarSesion = cerrarSesion,
                    onAbrirMateria = { id -> nav.navigate("materia/$id") },
                    onAgregarMateria = { nav.navigate("registro/materia/0") },
                    onCamara = { nav.navigate("camara/-1") }
                )
            }

            composable("materia/{materiaId}") { entrada ->
                val materiaId = entrada.arguments!!.getString("materiaId")!!.toInt()
                MateriaScreen(
                    materiaId = materiaId,
                    nombreUsuario = usuario,
                    onCerrarSesion = cerrarSesion,
                    onAbrirUnidad = { unidadId -> nav.navigate("unidad/$materiaId/$unidadId") },
                    onAgregarUnidad = { nav.navigate("registro/unidad/$materiaId") },
                    onCamara = { nav.navigate("camara/$materiaId") }
                )
            }

            composable("unidad/{materiaId}/{unidadId}") { entrada ->
                val materiaId = entrada.arguments!!.getString("materiaId")!!.toInt()
                val unidadId = entrada.arguments!!.getString("unidadId")!!.toInt()
                UnidadScreen(
                    unidadId = unidadId,
                    nombreUsuario = usuario,
                    onCerrarSesion = cerrarSesion,
                    onAgregarTema = { nav.navigate("registro/tema/$unidadId") },
                    onCamara = { nav.navigate("camara/$materiaId") }
                )
            }

            // tipo = materia | unidad | tema
            composable("registro/{tipo}/{id}") { entrada ->
                RegistroScreen(
                    tipo = entrada.arguments!!.getString("tipo")!!,
                    id = entrada.arguments!!.getString("id")!!.toInt(),
                    nombreUsuario = usuario,
                    onCerrarSesion = cerrarSesion,
                    onListo = { nav.popBackStack() }
                )
            }

            composable("camara/{materiaId}") { entrada ->
                val materiaId = entrada.arguments!!.getString("materiaId")!!
                CamaraScreen(
                    onCancelar = { nav.popBackStack() },
                    onFotoAceptada = { foto ->
                        nav.navigate("apunte/$materiaId/${Uri.encode(foto.path)}") {
                            // la cámara se quita: al terminar se regresa a donde estaba
                            popUpTo("camara/{materiaId}") { inclusive = true }
                        }
                    }
                )
            }

            composable("apunte/{materiaId}/{foto}") { entrada ->
                RegistroApunteScreen(
                    rutaFoto = entrada.arguments!!.getString("foto")!!,
                    materiaIdInicial = entrada.arguments!!.getString("materiaId")!!.toInt(),
                    nombreUsuario = usuario,
                    onCerrarSesion = cerrarSesion,
                    onListo = { nav.popBackStack() }
                )
            }
        }
    }

    // ======================= Sacudir para abrir la cámara =======================

    override fun onResume() {
        super.onResume()
        val acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (acelerometro != null) {
            sensorManager.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val x = event.values[0] / SensorManager.GRAVITY_EARTH
        val y = event.values[1] / SensorManager.GRAVITY_EARTH
        val z = event.values[2] / SensorManager.GRAVITY_EARTH
        val fuerza = sqrt(x * x + y * y + z * z)

        val ahora = System.currentTimeMillis()
        if (fuerza > 2.7f && ahora - ultimaSacudida > 1500) {
            ultimaSacudida = ahora
            abrirCamaraPorSacudida()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun abrirCamaraPorSacudida() {
        if (!::navController.isInitialized) return
        val pantalla = navController.currentBackStackEntry ?: return
        val ruta = pantalla.destination.route ?: return

        // No abrir la cámara en estas pantallas
        if (ruta == "login" || ruta == "crearCuenta" ||
            ruta.startsWith("camara") || ruta.startsWith("apunte")
        ) return

        // Si estás dentro de una materia o unidad, se preselecciona esa materia
        val materiaId = pantalla.arguments?.getString("materiaId") ?: "-1"
        navController.navigate("camara/$materiaId")
    }
}
