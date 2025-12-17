package com.example.proyectopaseosmascotas.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.proyectopaseosmascotas.ui.viewmodel.PaseoViewModel
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRutaPaseo(
    paseoViewModel: PaseoViewModel,
    idPaseo: Int,
    onNavigateBack: () -> Unit
) {
    val estadoUi by paseoViewModel.estadoUi.collectAsStateWithLifecycle()

    LaunchedEffect(idPaseo) {
        android.util.Log.d("PantallaRutaPaseo", "Loading walk $idPaseo for route display")
        paseoViewModel.cargarPaseoPorId(idPaseo)
    }

    LaunchedEffect(estadoUi.paseoSeleccionado?.estado) {
        val paseo = estadoUi.paseoSeleccionado
        if (paseo != null) {
            val estadoNormalizado = paseo.estado.orEmpty().lowercase().trim()
            if (estadoNormalizado in listOf("accepted", "in_progress", "aceptado", "en curso")) {
                android.util.Log.d("PantallaRutaPaseo", "Walk is in progress, starting polling")
                paseoViewModel.iniciarSondeoPaseo(idPaseo)
            } else {
                paseoViewModel.detenerSondeoPaseo()
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            android.util.Log.d("PantallaRutaPaseo", "Screen disposed, stopping polling")
            paseoViewModel.detenerSondeoPaseo()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recorrido del Paseo") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                estadoUi.isLoading && estadoUi.paseoSeleccionado == null -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                estadoUi.paseoSeleccionado == null -> {
                    Text(
                        text = "No se pudo cargar el paseo",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    val paseo = estadoUi.paseoSeleccionado!!
                    val rutaPuntos = paseo.ruta

                    val puntos = rutaPuntos?.mapNotNull {
                        try {
                            val lat = it.latitude.toDouble()
                            val lng = it.longitude.toDouble()
                            LatLng(lat, lng)
                        } catch (e: Exception) {
                            android.util.Log.e("PantallaRutaPaseo", "Error parsing point: ${e.message}")
                            null
                        }
                    } ?: emptyList()

                    if (puntos.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Aún no hay recorrido disponible",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "El mapa se actualizará cuando el paseador inicie el paseo.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize()) {
                            val primerPunto = puntos.first()
                            val ultimoPunto = puntos.last()

                            val estadoCamara = rememberCameraPositionState {
                                position = CameraPosition.fromLatLngZoom(ultimoPunto, 15f)
                            }

                            GoogleMap(
                                modifier = Modifier.fillMaxSize(),
                                cameraPositionState = estadoCamara
                            ) {
                                Polyline(
                                    points = puntos,
                                    color = Color(0xFF1E88E5),
                                    width = 12f
                                )

                                Marker(
                                    state = rememberMarkerState(position = primerPunto),
                                    title = "Inicio del Paseo",
                                    snippet = paseo.iniciadoA ?: "Hora de inicio"
                                )

                                Marker(
                                    state = rememberMarkerState(position = ultimoPunto),
                                    title = if (paseo.estado.orEmpty().trim() in listOf("finished", "finalizado", "completed"))
                                        "Fin del Paseo"
                                    else
                                        "Posición Actual",
                                    snippet = paseo.finalizadoA ?: "Última actualización",
                                    icon = if (paseo.estado.orEmpty().trim() in listOf("in_progress", "en curso"))
                                        BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
                                    else
                                        BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)

                                )
                            }

                            Card(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "Puntos de Ruta",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "${puntos.size}",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }

                                        val estadoNorm = paseo.estado.orEmpty().trim()
                                        if (estadoNorm in listOf("in_progress", "accepted", "aceptado", "en curso")) {
                                            Column(horizontalAlignment = Alignment.End) {
                                                if (estadoUi.estaSondeando) {
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        CircularProgressIndicator(
                                                            modifier = Modifier.size(16.dp),
                                                            strokeWidth = 2.dp,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                        Text(
                                                            text = "Actualizando...",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = "SEGUIMIENTO EN VIVO",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.secondary
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = "FINALIZADO",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        if (paseo.iniciadoA != null) {
                                            Column {
                                                Text(
                                                    text = "Inicio",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = paseo.iniciadoA.substringAfter(" ").substringBeforeLast(":"),
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        }

                                        if (paseo.finalizadoA != null) {
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = "Fin",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = paseo.finalizadoA.substringAfter(" ").substringBeforeLast(":"),
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}