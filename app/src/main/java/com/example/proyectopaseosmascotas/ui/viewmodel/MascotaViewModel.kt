package com.example.proyectopaseosmascotas.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectopaseosmascotas.data.model.Mascota
import com.example.proyectopaseosmascotas.data.repository.RepositorioMascota
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

data class EstadoUiMascota(
    val isLoading: Boolean = false,
    val mascotas: List<Mascota> = emptyList(),
    val mascotaSeleccionada: Mascota? = null,
    val error: String? = null,
    val exito: Boolean = false
)

class MascotaViewModel : ViewModel() {

    private val _estadoUi = MutableStateFlow(EstadoUiMascota())
    val estadoUi: StateFlow<EstadoUiMascota> = _estadoUi.asStateFlow()

    companion object { private const val TAG = "MascotaViewModel" }

    fun cargarMascotas() {
        viewModelScope.launch {
            _estadoUi.value = _estadoUi.value.copy(isLoading = true, error = null)

            val resultado = RepositorioMascota.obtenerMascotas()
            resultado.fold(
                onSuccess = { mascotas ->
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        mascotas = mascotas,
                        error = null
                    )
                },
                onFailure = { excepcion ->
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        error = excepcion.message ?: "Error cargando mascotas"
                    )
                }
            )
        }
    }

    fun crearMascota(nombre: String, tipo: String, notas: String?, parteFoto: MultipartBody.Part? = null) {
        viewModelScope.launch {
            _estadoUi.value = _estadoUi.value.copy(isLoading = true, error = null)

            val resultado = RepositorioMascota.crearMascota(nombre, tipo, notas)
            resultado.fold(
                onSuccess = { mascota ->
                    if (parteFoto != null) {
                        val resultadoSubida = RepositorioMascota.subirFotoMascota(mascota.id, parteFoto)
                        resultadoSubida.fold(onSuccess = {
                            Log.i(TAG, "Subida de foto exitosa para idMascota=${mascota.id}")
                        }, onFailure = { ex ->
                            Log.e(TAG, "Fallo al subir foto", ex)
                            _estadoUi.value = _estadoUi.value.copy(isLoading = false, error = ex.message ?: "Error subiendo foto")
                            return@launch
                        })
                    }
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        exito = true,
                        error = null
                    )
                    cargarMascotas()
                },
                onFailure = { excepcion ->
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        error = excepcion.message ?: "Error creando mascota"
                    )
                }
            )
        }
    }

    fun actualizarMascota(id: Int, nombre: String, tipo: String, notas: String?, parteFoto: MultipartBody.Part? = null) {
        viewModelScope.launch {
            _estadoUi.value = _estadoUi.value.copy(isLoading = true, error = null)

            val resultado = RepositorioMascota.actualizarMascota(id, nombre, tipo, notas)
            resultado.fold(
                onSuccess = { mascota ->
                    if (parteFoto != null) {
                        val resultadoSubida = RepositorioMascota.subirFotoMascota(mascota.id, parteFoto)
                        resultadoSubida.fold(onSuccess = {
                            Log.i(TAG, "Subida de foto exitosa para idMascota=${mascota.id}")
                        }, onFailure = { ex ->
                            Log.e(TAG, "Fallo al subir foto", ex)
                            _estadoUi.value = _estadoUi.value.copy(isLoading = false, error = ex.message ?: "Error subiendo foto")
                            return@launch
                        })
                    }
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        exito = true,
                        error = null
                    )
                    cargarMascotas()
                },
                onFailure = { excepcion ->
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        error = excepcion.message ?: "Error actualizando mascota"
                    )
                }
            )
        }
    }

    fun eliminarMascota(id: Int) {
        viewModelScope.launch {
            _estadoUi.value = _estadoUi.value.copy(isLoading = true, error = null)

            val resultado = RepositorioMascota.eliminarMascota(id)
            resultado.fold(
                onSuccess = {
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        error = null
                    )
                    cargarMascotas()
                },
                onFailure = { excepcion ->
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        error = excepcion.message ?: "Error eliminando mascota"
                    )
                }
            )
        }
    }

    fun seleccionarMascota(mascota: Mascota) {
        _estadoUi.value = _estadoUi.value.copy(mascotaSeleccionada = mascota)
    }

    fun limpiarExito() {
        _estadoUi.value = _estadoUi.value.copy(exito = false)
    }

    fun limpiarError() {
        _estadoUi.value = _estadoUi.value.copy(error = null)
    }
}