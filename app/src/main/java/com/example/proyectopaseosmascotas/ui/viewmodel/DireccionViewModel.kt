/*package com.example.proyectopaseosmascotas.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectopaseosmascotas.data.model.Direccion
import com.example.proyectopaseosmascotas.data.model.SolicitudDireccion
import com.example.proyectopaseosmascotas.data.repository.RepositorioDireccion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EstadoUiDireccion(
    val isLoading: Boolean = false,
    val direcciones: List<Direccion> = emptyList(),
    val error: String? = null,
    val exito: Boolean = false
)

class DireccionViewModel : ViewModel() {

    private val _estadoUi = MutableStateFlow(EstadoUiDireccion())
    val estadoUi: StateFlow<EstadoUiDireccion> = _estadoUi.asStateFlow()

    fun cargarDirecciones() {
        viewModelScope.launch {
            _estadoUi.value = _estadoUi.value.copy(isLoading = true, error = null)

            val resultado = RepositorioDireccion.obtenerDirecciones()
            resultado.fold(
                onSuccess = { direcciones ->
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        direcciones = direcciones,
                        error = null
                    )
                },
                onFailure = { excepcion ->
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        error = excepcion.message ?: "Error cargando direcciones"
                    )
                }
            )
        }
    }

    fun crearDireccion(etiqueta: String, direccion: String, lat: String, lng: String) {
        viewModelScope.launch {
            _estadoUi.value = _estadoUi.value.copy(isLoading = true, error = null)

            val solicitud = SolicitudDireccion(
                label = etiqueta,
                address = direccion,
                latitude = lat,
                longitude = lng
            )
            val resultado = RepositorioDireccion.crearDireccion(solicitud)
            resultado.fold(
                onSuccess = {
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        exito = true,
                        error = null
                    )
                    cargarDirecciones()
                },
                onFailure = { excepcion ->
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        error = excepcion.message ?: "Error creando dirección"
                    )
                }
            )
        }
    }

    fun limpiarExito() {
        _estadoUi.value = _estadoUi.value.copy(exito = false)
    }
    fun limpiarError() {
        _estadoUi.value = _estadoUi.value.copy(error = null)
    }
}*/