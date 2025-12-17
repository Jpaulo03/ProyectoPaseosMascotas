package com.example.proyectopaseosmascotas.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectopaseosmascotas.data.model.Usuario
import com.example.proyectopaseosmascotas.data.repository.RepositorioAutenticacion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import android.net.Uri

data class EstadoUiAutenticacion(
    val isLoading: Boolean = false,
    val estaLogueado: Boolean = false,
    val usuario: Usuario? = null,
    val error: String? = null
)

class AutenticacionViewModel : ViewModel() {

    private val _estadoUi = MutableStateFlow(EstadoUiAutenticacion())
    val estadoUi: StateFlow<EstadoUiAutenticacion> = _estadoUi.asStateFlow()

    private val _fotoPerfilUriTemporal = MutableStateFlow<Uri?>(null)
    val fotoPerfilUriTemporal: StateFlow<Uri?> = _fotoPerfilUriTemporal.asStateFlow()

    fun iniciarSesion(email: String, password: String) {
        viewModelScope.launch {
            _estadoUi.value = _estadoUi.value.copy(isLoading = true, error = null)

            val resultado = RepositorioAutenticacion.iniciarSesion(email, password)
            resultado.fold(
                onSuccess = { respuestaLogin ->
                    val resultadoUsuario = RepositorioAutenticacion.obtenerUsuarioActual()
                    resultadoUsuario.fold(
                        onSuccess = { usuario ->
                            _estadoUi.value = _estadoUi.value.copy(
                                isLoading = false,
                                estaLogueado = true,
                                usuario = usuario,
                                error = null
                            )
                        },
                        onFailure = {
                            _estadoUi.value = _estadoUi.value.copy(
                                isLoading = false,
                                estaLogueado = true,
                                usuario = respuestaLogin.usuario,
                                error = null
                            )
                        }
                    )
                },
                onFailure = { excepcion ->
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        error = excepcion.message ?: "Error en el inicio de sesión"
                    )
                }
            )
        }
    }

    fun registrar(nombre: String, email: String, password: String) {
        viewModelScope.launch {
            _estadoUi.value = _estadoUi.value.copy(isLoading = true, error = null)

            val resultado = RepositorioAutenticacion.registrar(nombre, email, password)
            resultado.fold(
                onSuccess = { respuestaLogin ->
                    val resultadoUsuario = RepositorioAutenticacion.obtenerUsuarioActual()
                    resultadoUsuario.fold(
                        onSuccess = { usuario ->
                            _estadoUi.value = _estadoUi.value.copy(
                                isLoading = false,
                                estaLogueado = true,
                                usuario = usuario,
                                error = null
                            )
                        },
                        onFailure = {
                            _estadoUi.value = _estadoUi.value.copy(
                                isLoading = false,
                                estaLogueado = true,
                                usuario = respuestaLogin.usuario,
                                error = null
                            )
                        }
                    )
                },
                onFailure = { excepcion ->
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        error = excepcion.message ?: "Error en el registro"
                    )
                }
            )
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            RepositorioAutenticacion.cerrarSesion()
            _estadoUi.value = EstadoUiAutenticacion()
        }
    }

    fun limpiarError() {
        _estadoUi.value = _estadoUi.value.copy(error = null)
    }

    fun verificarEstadoAuth() {
        viewModelScope.launch {
            val resultado = RepositorioAutenticacion.obtenerUsuarioActual()
            resultado.fold(
                onSuccess = { usuario ->
                    _estadoUi.value = _estadoUi.value.copy(
                        estaLogueado = true,
                        usuario = usuario
                    )
                },
                onFailure = {
                    _estadoUi.value = _estadoUi.value.copy(estaLogueado = false)
                }
            )
        }
    }

    fun setFotoPerfilUriTemporal(uri: Uri?) {
        _fotoPerfilUriTemporal.value = uri
    }

    fun subirFotoDueno(foto: MultipartBody.Part) {
        viewModelScope.launch {
            _estadoUi.value = _estadoUi.value.copy(isLoading = true, error = null)

            val resultado = RepositorioAutenticacion.subirFotoDueno(foto)
            resultado.fold(
                onSuccess = { usuarioActualizado ->
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        usuario = usuarioActualizado,
                        error = null
                    )
                    _fotoPerfilUriTemporal.value = null
                },
                onFailure = { excepcion ->
                    _estadoUi.value = _estadoUi.value.copy(
                        isLoading = false,
                        error = excepcion.message ?: "Error subiendo foto"
                    )
                }
            )
        }
    }
}