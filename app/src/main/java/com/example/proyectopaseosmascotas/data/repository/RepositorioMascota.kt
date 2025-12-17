package com.example.proyectopaseosmascotas.data.repository

import android.util.Log
import com.example.proyectopaseosmascotas.data.api.ClienteRetrofit
import com.example.proyectopaseosmascotas.data.model.Mascota
import com.example.proyectopaseosmascotas.data.model.SolicitudMascota
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody

object RepositorioMascota {

    private const val IMAGE_BASE = "https://apimascotas.jmacboy.com"
    private const val TAG = "RepositorioMascota"

    private fun limpiarRuta(raw: String?): String? {
        if (raw == null) return null
        var s = raw.trim()
        if ((s.startsWith("\"") && s.endsWith("\"")) || (s.startsWith("'") && s.endsWith("'"))) {
            s = s.substring(1, s.length - 1)
        }
        s = s.replace("\\/", "/")
        if (s.equals("null", ignoreCase = true)) return null
        return s
    }

    private fun aUrlAbsoluta(raw: String?): String? {
        val cleaned = limpiarRuta(raw) ?: return null
        if (cleaned.isBlank()) return null
        return if (cleaned.startsWith("http", ignoreCase = true)) cleaned else if (cleaned.startsWith("/")) IMAGE_BASE + cleaned else IMAGE_BASE + "/" + cleaned
    }

    private fun normalizarMascota(mascota: Mascota): Mascota {
        val normalized = aUrlAbsoluta(mascota.urlFoto)
        Log.i(TAG, "Mascota id=${mascota.id} raw=")
        Log.i(TAG, "    rawValue='${mascota.urlFoto}' normalized='${normalized}'")
        return mascota.copy(urlFoto = normalized)
    }

    suspend fun obtenerMascotas(): Result<List<Mascota>> = withContext(Dispatchers.IO) {
        try {
            val response = ClienteRetrofit.servicioApi.obtenerMascotas()
            if (response.isSuccessful && response.body() != null) {
                val list = response.body()!!.map { normalizarMascota(it) }
                Result.success(list)
            } else {
                Result.failure(Exception("Error obteniendo mascotas: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun crearMascota(nombre: String, tipo: String, notas: String?): Result<Mascota> = withContext(Dispatchers.IO) {
        try {
            val response = ClienteRetrofit.servicioApi.crearMascota(SolicitudMascota(nombre, tipo, notas))
            if (response.isSuccessful && response.body() != null) {
                Result.success(normalizarMascota(response.body()!!))
            } else {
                Result.failure(Exception("Error creando mascota: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun actualizarMascota(id: Int, nombre: String, tipo: String, notas: String?): Result<Mascota> = withContext(Dispatchers.IO) {
        try {
            val response = ClienteRetrofit.servicioApi.actualizarMascota(id, SolicitudMascota(nombre, tipo, notas))
            if (response.isSuccessful && response.body() != null) {
                Result.success(normalizarMascota(response.body()!!))
            } else {
                Result.failure(Exception("Error actualizando mascota: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun eliminarMascota(id: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = ClienteRetrofit.servicioApi.eliminarMascota(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error eliminando mascota: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun subirFotoMascota(id: Int, foto: MultipartBody.Part): Result<Mascota> = withContext(Dispatchers.IO) {
        try {
            val response = ClienteRetrofit.servicioApi.subirFotoMascota(id, foto)
            Log.i(TAG, "subirFotoMascota response: code=${response.code()} message=${response.message()}")
            if (response.isSuccessful && response.body() != null) {
                val mascota = normalizarMascota(response.body()!!)
                Log.i(TAG, "subirFotoMascota success for petId=${mascota.id} photoUrl=${mascota.urlFoto}")
                Result.success(mascota)
            } else {
                val err = response.errorBody()?.string()
                Log.e(TAG, "subirFotoMascota failed code=${response.code()} body=$err")
                Result.failure(Exception("Error subiendo foto: ${response.message()} - $err"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "subirFotoMascota exception", e)
            Result.failure(e)
        }
    }
}