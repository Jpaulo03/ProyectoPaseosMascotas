package com.example.proyectopaseosmascotas.data.model

import com.google.gson.annotations.SerializedName

data class Paseador(
    val id: Int,
    @SerializedName("name")
    val nombre: String,
    @SerializedName("email")
    val email: String?,
    val rol: String?,
    @SerializedName("photoUrl")
    val urlFoto: String?,
    val extras: ExtrasPaseador?,
    val latitude: String?,
    val longitude: String?,
    @SerializedName("is_available")
    val estaDisponible: Boolean?
)

data class ExtrasPaseador(
    @SerializedName("price_hour")
    val precioHora: String?,
    @SerializedName("rating_summary")
    val resumenCalificacion: Double?
)

data class SolicitudPaseadoresCercanos(
    val latitude: String,
    val longitude: String
)