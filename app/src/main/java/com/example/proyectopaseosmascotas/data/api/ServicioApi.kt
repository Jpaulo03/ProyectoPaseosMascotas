package com.example.proyectopaseosmascotas.data.api

import SolicitudCrearPaseo
import com.example.proyectopaseosmascotas.data.model.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface ServicioApi {

    @POST("auth/clientlogin")
    suspend fun iniciarSesion(@Body solicitud: SolicitudInicioSesion): Response<RespuestaInicioSesion>

    @POST("auth/clientregister")
    suspend fun registrar(@Body solicitud: SolicitudRegistro): Response<RespuestaInicioSesion>

    @GET("me")
    suspend fun obtenerUsuarioActual(): Response<Usuario>

    @Multipart
    @POST("owners/photo")
    suspend fun subirFotoDueno(
        @Part foto: MultipartBody.Part
    ): Response<Usuario>

    @GET("pets")
    suspend fun obtenerMascotas(): Response<List<Mascota>>

    @POST("pets")
    suspend fun crearMascota(@Body solicitud: SolicitudMascota): Response<Mascota>

    @PUT("pets/{id}")
    suspend fun actualizarMascota(@Path("id") id: Int, @Body solicitud: SolicitudMascota): Response<Mascota>

    @DELETE("pets/{id}")
    suspend fun eliminarMascota(@Path("id") id: Int): Response<Unit>

    @Multipart
    @POST("pets/{id}/photo")
    suspend fun subirFotoMascota(
        @Path("id") id: Int,
        @Part foto: MultipartBody.Part
    ): Response<Mascota>

    @POST("walkers/nearby")
    suspend fun obtenerPaseadoresCercanos(@Body solicitud: SolicitudPaseadoresCercanos): Response<List<Paseador>>

    @GET("walkers/{id}")
    suspend fun obtenerPaseadorPorId(@Path("id") id: Int): Response<Paseador>

    @GET("walks")
    suspend fun obtenerPaseos(): Response<List<Paseo>>

    @GET("walks/{id}")
    suspend fun obtenerPaseoPorId(@Path("id") id: Int): Response<Paseo>

    /*@POST("walks")
    suspend fun crearPaseo(
        @Body solicitud: SolicitudPaseo
    ): Response<Paseo>*/

    @GET("walks/{id}/photos")
    suspend fun obtenerFotosPaseo(@Path("id") id: Int): Response<List<FotoPaseo>>

    @POST("walks/{id}/review")
    suspend fun enviarReview(@Path("id") id: Int, @Body solicitud: SolicitudReview): Response<Unit>

    /*@GET("addresses")
    suspend fun obtenerDirecciones(): Response<List<Direccion>>*/

    @POST("addresses")
    suspend fun crearDireccion(@Body solicitud: SolicitudDireccion): Response<Direccion>

    /*@DELETE("addresses/{id}")
    suspend fun eliminarDireccion(@Path("id") id: Int): Response<Unit>*/

    @POST("walks")
    suspend fun crearPaseo(
        @Body solicitud: SolicitudCrearPaseo
    ): Response<Paseo>
}