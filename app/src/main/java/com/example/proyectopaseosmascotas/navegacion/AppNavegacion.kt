package com.example.proyectopaseosmascotas.navegacion

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.proyectopaseosmascotas.ui.screens.PantallaCrearPaseo
import com.example.proyectopaseosmascotas.ui.screens.PantallaMisMascotas
import com.example.proyectopaseosmascotas.ui.screens.*
/*import com.example.proyectopaseosmascotas.ui.viewmodel.DireccionViewModel*/
import com.example.proyectopaseosmascotas.ui.viewmodel.AutenticacionViewModel
import com.example.proyectopaseosmascotas.ui.viewmodel.MascotaViewModel
import com.example.proyectopaseosmascotas.ui.viewmodel.PaseoViewModel
import com.example.proyectopaseosmascotas.ui.viewmodel.PaseadorViewModel

@Composable
fun AppNavegacion(
    navController: NavHostController,
    authViewModel: AutenticacionViewModel,
    petViewModel: MascotaViewModel,
    walkViewModel: PaseoViewModel,
    walkerViewModel: PaseadorViewModel,
    /*addressViewModel: DireccionViewModel,*/
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Pantalla.IniciarSesion.ruta) {
            PantallaLogin(
                authViewModel = authViewModel,
                onNavigateToRegister = {
                    navController.navigate(Pantalla.Registrar.ruta)
                },
                onNavigateToHome = {
                    navController.navigate(Pantalla.Inicio.ruta) {
                        popUpTo(Pantalla.IniciarSesion.ruta) { inclusive = true }
                    }
                }
            )
        }

        composable(Pantalla.Registrar.ruta) {
            PantallaRegistro(
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate(Pantalla.Inicio.ruta) {
                        popUpTo(Pantalla.IniciarSesion.ruta) { inclusive = true }
                    }
                }
            )
        }

        composable(Pantalla.Inicio.ruta) {
            PantallaInicio(
                authViewModel = authViewModel,
                onNavigateToMyPets = {
                    navController.navigate(Pantalla.MisMascotas.ruta)
                },
                onNavigateToWalks = {
                    navController.navigate(Pantalla.Paseos.ruta)
                },
                onLogout = {
                    navController.navigate(Pantalla.IniciarSesion.ruta) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Pantalla.MisMascotas.ruta) {
            PantallaMisMascotas(
                mascotaViewModel = petViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddPet = {
                    navController.navigate(Pantalla.AgregarEditarMascota.crearRuta())
                },
                onNavigateToEditPet = { idMascota ->
                    navController.navigate(Pantalla.AgregarEditarMascota.crearRuta(idMascota))
                }
            )
        }

        composable(
            route = Pantalla.AgregarEditarMascota.ruta,
            arguments = listOf(navArgument("idMascota") { type = NavType.IntType })
        ) { backStackEntry ->
            val idMascota = backStackEntry.arguments?.getInt("idMascota")
            PantallaAgregarEditarMascota(
                mascotaViewModel = petViewModel,
                idMascota = if (idMascota == 0) null else idMascota,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Pantalla.Paseos.ruta) {
            PantallaPaseos(
                paseoViewModel = walkViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToWalkDetail = { idPaseo ->
                    navController.navigate(Pantalla.DetallePaseo.crearRuta(idPaseo))
                },
                onNavigateToNearbyWalkers = {
                    navController.navigate(Pantalla.PaseadoresCercanos.ruta)
                }
            )
        }

        composable(
            route = Pantalla.DetallePaseo.ruta,
            arguments = listOf(navArgument("idPaseo") { type = NavType.IntType })
        ) { backStackEntry ->
            val idPaseo = backStackEntry.arguments?.getInt("idPaseo") ?: 0
            PantallaDetallePaseo(
                paseoViewModel = walkViewModel,
                idPaseo = idPaseo,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPhotos = { id ->
                    navController.navigate(Pantalla.FotosPaseo.crearRuta(id))
                },
                onNavigateToReview = { id ->
                    navController.navigate(Pantalla.ReviewPaseo.crearRuta(id))
                },
                onNavigateToRoute = { id ->
                    navController.navigate(Pantalla.RutaPaseo.crearRuta(id))
                }
            )
        }

        composable(
            route = Pantalla.FotosPaseo.ruta,
            arguments = listOf(navArgument("idPaseo") { type = NavType.IntType })
        ) { backStackEntry ->
            val idPaseo = backStackEntry.arguments?.getInt("idPaseo") ?: 0
            PantallaFotosPaseo(
                paseoViewModel = walkViewModel,
                idPaseo = idPaseo,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Pantalla.ReviewPaseo.ruta,
            arguments = listOf(navArgument("idPaseo") { type = NavType.IntType })
        ) { backStackEntry ->
            val idPaseo = backStackEntry.arguments?.getInt("idPaseo") ?: 0
            PantallaReviewPaseo(
                paseoViewModel = walkViewModel,
                idPaseo = idPaseo,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Pantalla.RutaPaseo.ruta,
            arguments = listOf(navArgument("idPaseo") { type = NavType.IntType })
        ) { backStackEntry ->
            val idPaseo = backStackEntry.arguments?.getInt("idPaseo") ?: 0
            PantallaRutaPaseo(
                paseoViewModel = walkViewModel,
                idPaseo = idPaseo,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Pantalla.PaseadoresCercanos.ruta) {
            PantallaPaseadoresCercanos(
                paseadorViewModel = walkerViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToWalkerDetail = { idPaseador ->
                    navController.navigate(Pantalla.DetallePaseador.crearRuta(idPaseador))
                }
            )
        }

        composable(
            route = Pantalla.DetallePaseador.ruta,
            arguments = listOf(navArgument("idPaseador") { type = NavType.IntType })
        ) { backStackEntry ->
            val idPaseador = backStackEntry.arguments?.getInt("idPaseador") ?: 0
            PantallaDetallePaseador(
                paseadorViewModel = walkerViewModel,
                idPaseador = idPaseador,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCreateWalk = { id ->
                    navController.navigate(Pantalla.CrearPaseo.crearRuta(id))
                }
            )
        }

        composable(
            route = Pantalla.CrearPaseo.ruta,
            arguments = listOf(navArgument("idPaseador") { type = NavType.IntType })
        ) { backStackEntry ->
            val idPaseador = backStackEntry.arguments?.getInt("idPaseador") ?: 0
            PantallaCrearPaseo(
                paseoViewModel = walkViewModel,
                mascotaViewModel = petViewModel,
                /*direccionViewModel = addressViewModel,*/
                idPaseador = idPaseador,
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable(Pantalla.AgregarDireccion.ruta) {
            /*PantallaAgregarDireccion(
                direccionViewModel = addressViewModel,
                onNavigateBack = { navController.popBackStack() }
            )*/
        }
    }
}