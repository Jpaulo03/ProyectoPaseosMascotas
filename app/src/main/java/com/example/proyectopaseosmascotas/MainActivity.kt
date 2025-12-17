package com.example.proyectopaseosmascotas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.example.proyectopaseosmascotas.data.api.ClienteRetrofit
import com.example.proyectopaseosmascotas.navegacion.AppNavegacion
import com.example.proyectopaseosmascotas.navegacion.Pantalla
import com.example.proyectopaseosmascotas.ui.theme.ProyectoPaseosMascotasTheme
import com.example.proyectopaseosmascotas.ui.viewmodel.AutenticacionViewModel
/*import com.example.proyectopaseosmascotas.ui.viewmodel.DireccionViewModel*/
import com.example.proyectopaseosmascotas.ui.viewmodel.MascotaViewModel
import com.example.proyectopaseosmascotas.ui.viewmodel.PaseoViewModel
import com.example.proyectopaseosmascotas.ui.viewmodel.PaseadorViewModel
/*  -17.783691622610924, -63.181287583288416 */
class MainActivity : ComponentActivity() {

    private lateinit var autenticacionViewModel: AutenticacionViewModel
    private lateinit var mascotaViewModel: MascotaViewModel
    private lateinit var paseoViewModel: PaseoViewModel
    private lateinit var paseadorViewModel: PaseadorViewModel
    /*private lateinit var direccionViewModel: DireccionViewModel*/

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ClienteRetrofit.inicializar(this)

        autenticacionViewModel = AutenticacionViewModel()
        mascotaViewModel = MascotaViewModel()
        paseoViewModel = PaseoViewModel()
        paseadorViewModel = PaseadorViewModel()
        /*direccionViewModel = DireccionViewModel()*/

        enableEdgeToEdge()

        setContent {
            ProyectoPaseosMascotasTheme {
                val navController = rememberNavController()
                val estadoAuth by autenticacionViewModel.estadoUi.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) {
                    autenticacionViewModel.verificarEstadoAuth()
                }

                val destinoInicio = if (estadoAuth.estaLogueado) {
                    Pantalla.Inicio.ruta
                } else {
                    Pantalla.IniciarSesion.ruta
                }

                AppNavegacion(
                    navController = navController,
                    authViewModel = autenticacionViewModel,
                    petViewModel = mascotaViewModel,
                    walkViewModel = paseoViewModel,
                    walkerViewModel = paseadorViewModel,
                    /*addressViewModel = direccionViewModel,*/
                    startDestination = destinoInicio
                )
            }
        }
    }
}