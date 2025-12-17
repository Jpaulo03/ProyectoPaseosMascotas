/*package com.example.proyectopaseosmascotas.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.proyectopaseosmascotas.ui.viewmodel.DireccionViewModel
import com.google.android.gms.location.LocationServices

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAgregarDireccion(
    direccionViewModel: DireccionViewModel,
    onNavigateBack: () -> Unit
) {
    val contexto = LocalContext.current
    var etiqueta by remember { mutableStateOf("") }
    var direccionTexto by remember { mutableStateOf("") }
    var latitud by remember { mutableStateOf("") }
    var longitud by remember { mutableStateOf("") }
    var cargandoUbicacion by remember { mutableStateOf(false) }

    val estadoUi by direccionViewModel.estadoUi.collectAsStateWithLifecycle()

    val lanzadorPermisoUbicacion = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            obtenerUbicacion(contexto) { lat, lng ->
                latitud = lat
                longitud = lng
                cargandoUbicacion = false
            }
        } else {
            cargandoUbicacion = false
        }
    }

    fun solicitarUbicacion() {
        when {
            ContextCompat.checkSelfPermission(
                contexto,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                cargandoUbicacion = true
                obtenerUbicacion(contexto) { lat, lng ->
                    latitud = lat
                    longitud = lng
                    cargandoUbicacion = false
                }
            }
            else -> {
                cargandoUbicacion = true
                lanzadorPermisoUbicacion.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
    }

    LaunchedEffect(estadoUi.exito) {
        if (estadoUi.exito) {
            direccionViewModel.limpiarExito()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agregar Nueva Dirección") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = etiqueta,
                onValueChange = { etiqueta = it },
                label = { Text("Etiqueta (ej: Casa, Trabajo)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                enabled = !estadoUi.isLoading
            )

            OutlinedTextField(
                value = direccionTexto,
                onValueChange = { direccionTexto = it },
                label = { Text("Dirección (Calle, número)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                enabled = !estadoUi.isLoading,
                minLines = 2
            )

            OutlinedButton(
                onClick = { solicitarUbicacion() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                enabled = !estadoUi.isLoading && !cargandoUbicacion
            ) {
                if (cargandoUbicacion) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Obteniendo ubicación...")
                } else {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = "Ubicación",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Usar Mi Ubicación Actual")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = latitud,
                    onValueChange = { latitud = it },
                    label = { Text("Latitud") },
                    placeholder = { Text("-17.7670910") },
                    modifier = Modifier.weight(1f),
                    enabled = !estadoUi.isLoading && !cargandoUbicacion
                )

                OutlinedTextField(
                    value = longitud,
                    onValueChange = { longitud = it },
                    label = { Text("Longitud") },
                    placeholder = { Text("-63.1850691") },
                    modifier = Modifier.weight(1f),
                    enabled = !estadoUi.isLoading && !cargandoUbicacion
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (estadoUi.error != null) {
                Text(
                    text = estadoUi.error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            Button(
                onClick = {
                    if (etiqueta.isNotBlank() && direccionTexto.isNotBlank() &&
                        latitud.isNotBlank() && longitud.isNotBlank()) {
                        direccionViewModel.crearDireccion(etiqueta, direccionTexto, latitud, longitud)
                    } else {
                        direccionViewModel.limpiarError()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = !estadoUi.isLoading &&
                        etiqueta.isNotBlank() &&
                        direccionTexto.isNotBlank() &&
                        latitud.isNotBlank() &&
                        longitud.isNotBlank(),
                shape = MaterialTheme.shapes.medium
            ) {
                if (estadoUi.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Guardar Dirección", style = MaterialTheme.typography.titleMedium)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Consejo: La latitud y longitud son obligatorias para crear paseos.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun obtenerUbicacion(
    contexto: android.content.Context,
    onLocationObtained: (String, String) -> Unit
) {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(contexto)

    try {
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    android.util.Log.d("PantallaAgregarDireccion", "Ubicación obtenida: ${location.latitude}, ${location.longitude}")
                    onLocationObtained(
                        location.latitude.toString(),
                        location.longitude.toString()
                    )
                } else {
                    android.util.Log.e("PantallaAgregarDireccion", "Ubicación es null")
                    android.widget.Toast.makeText(
                        contexto,
                        "No se pudo obtener la ubicación. Intenta activar el GPS.",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                    onLocationObtained("", "")
                }
            }
            .addOnFailureListener { exception ->
                android.util.Log.e("PantallaAgregarDireccion", "Error obteniendo ubicación: ${exception.message}")
                android.widget.Toast.makeText(
                    contexto,
                    "Error obteniendo ubicación: ${exception.message}",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
                onLocationObtained("", "")
            }
    } catch (e: SecurityException) {
        android.util.Log.e("PantallaAgregarDireccion", "Excepción de seguridad: ${e.message}")
        android.widget.Toast.makeText(
            contexto,
            "Se necesita permiso de ubicación para usar esta función.",
            android.widget.Toast.LENGTH_SHORT
        ).show()
        onLocationObtained("", "")
    }
}*/