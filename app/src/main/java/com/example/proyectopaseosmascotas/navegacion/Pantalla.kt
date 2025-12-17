package com.example.proyectopaseosmascotas.navegacion

sealed class Pantalla(val ruta: String) {
    object IniciarSesion : Pantalla("iniciar_sesion")
    object Registrar : Pantalla("registrar")
    object Inicio : Pantalla("inicio")
    object Perfil : Pantalla("perfil")
    object MisMascotas : Pantalla("mis_mascotas")
    object AgregarEditarMascota : Pantalla("agregar_editar_mascota/{idMascota}") {
        fun crearRuta(idMascota: Int? = null) = if (idMascota != null) "agregar_editar_mascota/$idMascota" else "agregar_editar_mascota/0"
    }
    object Paseos : Pantalla("paseos")
    object DetallePaseo : Pantalla("detalle_paseo/{idPaseo}") {
        fun crearRuta(idPaseo: Int) = "detalle_paseo/$idPaseo"
    }
    object PaseadoresCercanos : Pantalla("paseadores_cercanos")
    object DetallePaseador : Pantalla("detalle_paseador/{idPaseador}") {
        fun crearRuta(idPaseador: Int) = "detalle_paseador/$idPaseador"
    }
    object CrearPaseo : Pantalla("crear_paseo/{idPaseador}") {
        fun crearRuta(idPaseador: Int) = "crear_paseo/$idPaseador"
    }
    object FotosPaseo : Pantalla("fotos_paseo/{idPaseo}") {
        fun crearRuta(idPaseo: Int) = "fotos_paseo/$idPaseo"
    }
    object ReviewPaseo : Pantalla("review_paseo/{idPaseo}") {
        fun crearRuta(idPaseo: Int) = "review_paseo/$idPaseo"
    }
    object RutaPaseo : Pantalla("ruta_paseo/{idPaseo}") {
        fun crearRuta(idPaseo: Int) = "ruta_paseo/$idPaseo"
    }
    object AgregarDireccion : Pantalla("agregar_direccion")
}