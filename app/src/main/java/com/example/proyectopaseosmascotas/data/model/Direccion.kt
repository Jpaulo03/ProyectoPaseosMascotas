package com.example.proyectopaseosmascotas.data.model

import com.google.gson.annotations.SerializedName

data class Direccion(
    val id: Int,
    @SerializedName("owner_id")
    val idDueno: Int? = null,
    val etiqueta: String,
    val direccion: String,
    val lat: String,
    val lng: String
)

data class SolicitudDireccion(
    val label: String,
    val address: String,
    val latitude: String,
    val longitude: String
)