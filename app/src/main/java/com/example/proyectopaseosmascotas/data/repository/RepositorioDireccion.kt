/*package com.example.proyectopaseosmascotas.data.repository

import com.example.proyectopaseosmascotas.data.api.ClienteRetrofit
import com.example.proyectopaseosmascotas.data.model.Direccion
import com.example.proyectopaseosmascotas.data.model.SolicitudDireccion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object RepositorioDireccion {

    suspend fun obtenerDirecciones(): Result<List<Direccion>> = withContext(Dispatchers.IO) {
        try {
            val response = ClienteRetrofit.servicioApi.obtenerDirecciones()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Error al obtener direcciones: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun crearDireccion(solicitud: SolicitudDireccion): Result<Direccion> = withContext(Dispatchers.IO) {
        try {
            val response = ClienteRetrofit.servicioApi.crearDireccion(solicitud)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al crear dirección: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun eliminarDireccion(id: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = ClienteRetrofit.servicioApi.eliminarDireccion(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error al eliminar dirección: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}*/