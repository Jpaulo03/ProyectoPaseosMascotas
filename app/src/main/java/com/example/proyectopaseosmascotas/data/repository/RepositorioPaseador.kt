package com.example.proyectopaseosmascotas.data.repository

import com.example.proyectopaseosmascotas.data.api.ClienteRetrofit
import com.example.proyectopaseosmascotas.data.model.SolicitudPaseadoresCercanos
import com.example.proyectopaseosmascotas.data.model.Paseador
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object RepositorioPaseador {

    suspend fun obtenerPaseadoresCercanos(latitud: String, longitud: String): Result<List<Paseador>> = withContext(Dispatchers.IO) {
        try {
            val response = ClienteRetrofit.servicioApi.obtenerPaseadoresCercanos(SolicitudPaseadoresCercanos(latitud, longitud))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error obteniendo paseadores: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerPaseadorPorId(id: Int): Result<Paseador> = withContext(Dispatchers.IO) {
        try {
            val response = ClienteRetrofit.servicioApi.obtenerPaseadorPorId(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error obteniendo paseador: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}