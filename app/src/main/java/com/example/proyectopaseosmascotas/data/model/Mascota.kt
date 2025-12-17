package com.example.proyectopaseosmascotas.data.model

import com.google.gson.annotations.SerializedName

data class Mascota(
    val id: Int,
    @SerializedName("name")
    val nombre: String?,
    @SerializedName("species")
    val tipo: String?,
    @SerializedName("notes")
    val notas: String?,
    @SerializedName("photoUrl")
    val urlFoto: String?,
    @SerializedName("owner_id")
    val idDueno: Int
)

data class SolicitudMascota(
    val name: String,
    val type: String,
    @SerializedName("notes")
    val notes: String?
)