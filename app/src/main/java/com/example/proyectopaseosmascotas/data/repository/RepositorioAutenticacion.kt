package com.example.proyectopaseosmascotas.data.repository

import com.example.proyectopaseosmascotas.data.api.ClienteRetrofit
import com.example.proyectopaseosmascotas.data.model.*
import com.example.proyectopaseosmascotas.data.preferences.PreferenciasManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody

object RepositorioAutenticacion {

    suspend fun iniciarSesion(email: String, password: String): Result<RespuestaInicioSesion> = withContext(Dispatchers.IO) {
        try {
            val response = ClienteRetrofit.servicioApi.iniciarSesion(SolicitudInicioSesion(email, password))
            if (response.isSuccessful && response.body() != null) {
                val respuestaLogin = response.body()!!
                PreferenciasManager.establecerTokenAuth(respuestaLogin.tokenAcceso)
                Result.success(respuestaLogin)
            } else {
                Result.failure(Exception("Error en el inicio de sesión: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registrar(nombre: String, email: String, password: String): Result<RespuestaInicioSesion> = withContext(Dispatchers.IO) {
        try {
            val response = ClienteRetrofit.servicioApi.registrar(SolicitudRegistro(nombre, email, password))
            if (response.isSuccessful && response.body() != null) {
                val respuestaLogin = response.body()!!
                PreferenciasManager.establecerTokenAuth(respuestaLogin.tokenAcceso)
                Result.success(respuestaLogin)
            } else {
                Result.failure(Exception("Error en el registro: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun cerrarSesion() {
        PreferenciasManager.limpiarTokenAuth()
    }

    suspend fun obtenerUsuarioActual(): Result<Usuario> = withContext(Dispatchers.IO) {
        try {
            val response = ClienteRetrofit.servicioApi.obtenerUsuarioActual()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error obteniendo usuario: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun subirFotoDueno(foto: MultipartBody.Part): Result<Usuario> = withContext(Dispatchers.IO) {
        try {
            val response = ClienteRetrofit.servicioApi.subirFotoDueno(foto)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error subiendo foto: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}