package com.example.proyectopaseosmascotas.data.model

import com.google.gson.annotations.SerializedName

data class Paseo(
    val id: Int,
    @SerializedName("walker_id")
    val idPaseador: Int,
    @SerializedName("pet_id")
    val idMascota: Int,
    @SerializedName("scheduled_at")
    val programadoA: String,
    @SerializedName("duration_minutes")
    val duracionMinutos: Int,
    @SerializedName("user_address_id")
    val idDireccionUsuario: Int?,
    val notas: String?,
    @SerializedName("status")
    val estado: String?,
    @SerializedName("started_at")
    val iniciadoA: String?,
    @SerializedName("ended_at")
    val finalizadoA: String?,
    @SerializedName("walker")
    val paseador: Paseador?,
    @SerializedName("pet")
    val mascota: Mascota?,
    val ruta: List<PuntoRuta>?
)

data class PuntoRuta(
    val latitude: String,
    val longitude: String,
    @SerializedName("recorded_at")
    val grabadoA: String
)

data class SolicitudPaseo(
    @SerializedName("walker_id")
    val idPaseador: Int,
    @SerializedName("pet_id")
    val idMascota: Int,
    @SerializedName("scheduled_at")
    val programadoA: String,
    @SerializedName("duration_minutes")
    val duracionMinutos: Int,
    @SerializedName("user_address_id")
    val idDireccionUsuario: Int?,
    val notes: String?
)

data class SolicitudReview(
    val rating: Int,
    val comment: String
)

data class FotoPaseo(
    val id: Int,
    @SerializedName("walk_id")
    val idPaseo: Int,
    val foto: String?,
    @SerializedName("taken_at")
    val tomadaA: String?,
    @SerializedName("photoUrl")
    val urlFoto: String?
)