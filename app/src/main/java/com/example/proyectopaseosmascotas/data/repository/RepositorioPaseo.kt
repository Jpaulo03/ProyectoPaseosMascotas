package com.example.proyectopaseosmascotas.data.repository

import SolicitudCrearPaseo
import com.example.proyectopaseosmascotas.data.api.ClienteRetrofit
import com.example.proyectopaseosmascotas.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object RepositorioPaseo {

    suspend fun obtenerPaseos(): Result<List<Paseo>> = withContext(Dispatchers.IO) {
        try {
            val response = ClienteRetrofit.servicioApi.obtenerPaseos()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error obteniendo paseos: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerPaseoPorId(id: Int): Result<Paseo> = withContext(Dispatchers.IO) {
        try {
            val response = ClienteRetrofit.servicioApi.obtenerPaseoPorId(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error obteniendo paseo: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /*suspend fun crearPaseo(
        idPaseador: Int,
        idMascota: Int,
        programadoA: String,
        duracionMinutos: Int,
        idDireccionUsuario: Int?,
        notas: String?
    ): Result<Paseo> = withContext(Dispatchers.IO) {
        try {
            val solicitud = SolicitudPaseo(idPaseador, idMascota, programadoA, duracionMinutos, idDireccionUsuario, notas)
            val response = ClienteRetrofit.servicioApi.crearPaseo(solicitud)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val cuerpoError = response.errorBody()?.string()
                val mensajeError = if (cuerpoError != null) {
                    "Error creando paseo (${response.code()}): $cuerpoError"
                } else {
                    "Error creando paseo: ${response.message()}"
                }
                Result.failure(Exception(mensajeError))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de red: ${e.message}"))
        }
    }*/

    suspend fun obtenerFotosPaseo(id: Int): Result<List<FotoPaseo>> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("RepositorioPaseo", "Fetching photos for walk $id")
            val response = ClienteRetrofit.servicioApi.obtenerFotosPaseo(id)
            android.util.Log.d("RepositorioPaseo", "Response code: ${response.code()}, isSuccessful: ${response.isSuccessful}")

            if (response.isSuccessful && response.body() != null) {
                val fotos = response.body()!!
                android.util.Log.d("RepositorioPaseo", "Received ${fotos.size} photos")
                fotos.forEach { foto ->
                    android.util.Log.d("RepositorioPaseo", "Photo ${foto.id}: walkId=${foto.idPaseo}, photoUrl='${foto.urlFoto}'")
                }
                Result.success(fotos)
            } else {
                val errorMsg = "Error obteniendo fotos: ${response.code()} - ${response.message()}"
                android.util.Log.e("RepositorioPaseo", errorMsg)
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            android.util.Log.e("RepositorioPaseo", "Exception fetching photos: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun enviarReview(id: Int, calificacion: Int, comentario: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = ClienteRetrofit.servicioApi.enviarReview(id, SolicitudReview(calificacion, comentario))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error enviando review: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun crearPaseoConCoordenadasUnificadas(
        idPaseador: Int,
        idMascota: Int,
        programadoA: String,
        duracionMinutos: Int,
        lat: String,
        lng: String,
        notas: String?
    ): Result<Paseo> {
        return try {
            val solicitudDireccion = SolicitudDireccion(
                label = "Ubicación Paseo",
                address = "Lat: $lat, Lng: $lng",
                latitude = lat,
                longitude = lng
            )

            val respuestaDireccion = ClienteRetrofit.servicioApi.crearDireccion(solicitudDireccion)

            if (!respuestaDireccion.isSuccessful || respuestaDireccion.body() == null) {
                return Result.failure(Exception("La API no aceptó las coordenadas de la dirección"))
            }

            val idGenerado = respuestaDireccion.body()!!.id

            val solicitudPaseo = SolicitudCrearPaseo(
                walker_id = idPaseador,
                pet_id = idMascota,
                scheduled_at = programadoA,
                duration_minutes = duracionMinutos,
                user_address_id = idGenerado,
                notes = notas
            )

            val respuestaPaseo = ClienteRetrofit.servicioApi.crearPaseo(solicitudPaseo)

            if (respuestaPaseo.isSuccessful) {
                Result.success(respuestaPaseo.body()!!)
            } else {
                Result.failure(Exception("Error al confirmar el paseo con el ID generado"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}