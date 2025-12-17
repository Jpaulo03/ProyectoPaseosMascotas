package com.example.proyectopaseosmascotas.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectopaseosmascotas.data.model.Paseador
import com.example.proyectopaseosmascotas.data.repository.RepositorioPaseador
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EstadoUiPaseador(
    val isLoading: Boolean = false,
    val paseadores: List<Paseador> = emptyList(),
    val paseadorSeleccionado: Paseador? = null,
    val error: String? = null
)

class PaseadorViewModel : ViewModel() {

    private val _estadoUi = MutableStateFlow(EstadoUiPaseador())
    val estadoUi: StateFlow<EstadoUiPaseador> = _estadoUi.asStateFlow()

    fun cargarPaseadoresCercanos(latitud: String, longitud: String) {
        viewModelScope.launch {
            android.util.Log.d("PaseadorViewModel", "Loading nearby walkers: lat=$latitud, lng=$longitud")
            _estadoUi.value = _estadoUi.value.copy(isLoading = true, error = null)

            val resultado = RepositorioPaseador.obtenerPaseadoresCercanos(latitud, longitud)
            resultado.fold(
                onSuccess = { paseadores ->
                    android.util.Log.d("PaseadorViewModel", "Found ${paseadores.size} walkers nearby")
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        paseadores = paseadores,
                        error = null
                    )
                },
                onFailure = { excepcion ->
                    android.util.Log.e("PaseadorViewModel", "Error loading walkers: ${excepcion.message}")
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        error = excepcion.message ?: "Error cargando paseadores"
                    )
                }
            )
        }
    }

    fun cargarPaseadorPorId(id: Int) {
        viewModelScope.launch {
            _estadoUi.value = _estadoUi.value.copy(isLoading = true, error = null)

            val resultado = RepositorioPaseador.obtenerPaseadorPorId(id)
            resultado.fold(
                onSuccess = { paseador ->
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        paseadorSeleccionado = paseador,
                        error = null
                    )
                },
                onFailure = { excepcion ->
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        error = excepcion.message ?: "Error cargando paseador"
                    )
                }
            )
        }
    }

    fun limpiarError() {
        _estadoUi.value = _estadoUi.value.copy(error = null)
    }
}