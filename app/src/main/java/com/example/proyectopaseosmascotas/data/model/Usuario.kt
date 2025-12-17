package com.example.proyectopaseosmascotas.data.model

import com.google.gson.annotations.SerializedName

data class SolicitudInicioSesion(
    val email: String,
    val password: String
)

data class SolicitudRegistro(
    val name: String,
    val email: String,
    val password: String
)

data class RespuestaInicioSesion(
    @SerializedName("access_token")
    val tokenAcceso: String,
    val usuario: Usuario? = null
)

data class Usuario(
    val id: Int,
    val nombre: String,
    val email: String,
    val rol: String? = null,
    @SerializedName("photoUrl")
    val urlFoto: String? = null
)