package com.example.proyectopaseosmascotas.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectopaseosmascotas.data.model.Paseo
import com.example.proyectopaseosmascotas.data.model.FotoPaseo
import com.example.proyectopaseosmascotas.data.repository.RepositorioPaseo
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EstadoUiPaseo(
    val isLoading: Boolean = false,
    val listaPaseos: List<Paseo> = emptyList(),
    val paseoSeleccionado: Paseo? = null,
    val fotosPaseo: List<FotoPaseo> = emptyList(),
    val error: String? = null,
    val exito: Boolean = false,
    val estaSondeando: Boolean = false
)

class PaseoViewModel : ViewModel() {

    private val _estadoUi = MutableStateFlow(EstadoUiPaseo())
    val estadoUi: StateFlow<EstadoUiPaseo> = _estadoUi.asStateFlow()

    private var trabajoSondeo: Job? = null

    fun cargarPaseos() {
        viewModelScope.launch {
            _estadoUi.value = _estadoUi.value.copy(isLoading = true, error = null)

            val resultado = RepositorioPaseo.obtenerPaseos()
            resultado.fold(
                onSuccess = { paseos ->
                    android.util.Log.d("PaseoViewModel", "Total paseos: ${paseos.size}")

                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        listaPaseos = paseos,
                        error = null
                    )
                },
                onFailure = { excepcion ->
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        error = excepcion.message ?: "Error cargando paseos"
                    )
                }
            )
        }
    }

    fun cargarPaseoPorId(id: Int) {
        viewModelScope.launch {
            _estadoUi.value = _estadoUi.value.copy(isLoading = true, error = null)

            val resultado = RepositorioPaseo.obtenerPaseoPorId(id)
            resultado.fold(
                onSuccess = { paseo ->
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        paseoSeleccionado = paseo,
                        error = null
                    )
                },
                onFailure = { excepcion ->
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        error = excepcion.message ?: "Error cargando paseo"
                    )
                }
            )
        }
    }

    fun crearPaseo(
        idPaseador: Int,
        idMascota: Int,
        programadoA: String,
        duracionMinutos: Int,
        lat: String,
        lng: String,
        notas: String?
    ) {
        viewModelScope.launch {
            _estadoUi.value = _estadoUi.value.copy(isLoading = true, error = null)

            val resultado = RepositorioPaseo.crearPaseoConCoordenadasUnificadas(
                idPaseador, idMascota, programadoA, duracionMinutos, lat, lng, notas
            )
            resultado.fold(

                onSuccess = {
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        exito = true,
                        error = null,
                    )
                },
                onFailure = { e -> _estadoUi.value = _estadoUi.value.copy(isLoading = false, error = e.message) }
            )
        }
    }

    fun cargarFotosPaseo(idPaseo: Int) {
        viewModelScope.launch {
            _estadoUi.value = _estadoUi.value.copy(isLoading = true, error = null)

            val resultado = RepositorioPaseo.obtenerFotosPaseo(idPaseo)
            resultado.fold(
                onSuccess = { fotos ->
                    android.util.Log.d("PaseoViewModel", "Loaded ${fotos.size} photos for walk $idPaseo")
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        fotosPaseo = fotos,
                        error = null
                    )
                },
                onFailure = { excepcion ->
                    android.util.Log.e("PaseoViewModel", "Error loading photos: ${excepcion.message}")
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        error = excepcion.message ?: "Error cargando fotos"
                    )
                }
            )
        }
    }

    fun enviarReview(idPaseo: Int, calificacion: Int, comentario: String) {
        viewModelScope.launch {
            _estadoUi.value = _estadoUi.value.copy(isLoading = true, error = null)

            val resultado = RepositorioPaseo.enviarReview(idPaseo, calificacion, comentario)
            resultado.fold(
                onSuccess = {
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        exito = true,
                        error = null
                    )
                },
                onFailure = { excepcion ->
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        error = excepcion.message ?: "Error enviando review"
                    )
                }
            )
        }
    }

    fun limpiarExito() {
        _estadoUi.value = _estadoUi.value.copy(exito = false)
    }


    fun establecerError(mensaje: String) {
        _estadoUi.value = _estadoUi.value.copy(error = mensaje)
    }

    fun limpiarError() {
        _estadoUi.value = _estadoUi.value.copy(error = null)
    }


    fun iniciarSondeoPaseo(idPaseo: Int) {
        android.util.Log.d("PaseoViewModel", "Starting polling for walk $idPaseo")

        detenerSondeoPaseo()

        _estadoUi.value = _estadoUi.value.copy(estaSondeando = true)

        trabajoSondeo = viewModelScope.launch {
            while (true) {
                try {
                    android.util.Log.d("PaseoViewModel", "Polling walk $idPaseo...")
                    val resultado = RepositorioPaseo.obtenerPaseoPorId(idPaseo)

                    resultado.fold(
                        onSuccess = { paseo ->
                            val tamanoRutaPrevia = _estadoUi.value.paseoSeleccionado?.ruta?.size ?: 0
                            val nuevoTamanoRuta = paseo.ruta?.size ?: 0

                            if (nuevoTamanoRuta > tamanoRutaPrevia) {
                                android.util.Log.d("PaseoViewModel", "Route updated: $tamanoRutaPrevia -> $nuevoTamanoRuta puntos")
                            }

                            _estadoUi.value = _estadoUi.value.copy(
                                paseoSeleccionado = paseo,
                                error = null
                            )

                            val estado = paseo.estado.orEmpty().lowercase().trim()
                            if (estado !in listOf("accepted", "in_progress", "aceptado", "en curso")) {
                                android.util.Log.d("PaseoViewModel", "Walk status changed to '$estado', stopping polling")
                                detenerSondeoPaseo()
                                return@launch
                            }
                        },
                        onFailure = { excepcion ->
                            android.util.Log.e("PaseoViewModel", "Error polling walk: ${excepcion.message}")

                        }
                    )
                } catch (e: Exception) {
                    android.util.Log.e("PaseoViewModel", "Exception during polling: ${e.message}")
                }

                delay(60_000)
            }
        }
    }

    fun detenerSondeoPaseo() {
        android.util.Log.d("PaseoViewModel", "Stopping polling")
        trabajoSondeo?.cancel()
        trabajoSondeo = null
        _estadoUi.value = _estadoUi.value.copy(estaSondeando = false)
    }

    override fun onCleared() {
        super.onCleared()
        detenerSondeoPaseo()
    }
}