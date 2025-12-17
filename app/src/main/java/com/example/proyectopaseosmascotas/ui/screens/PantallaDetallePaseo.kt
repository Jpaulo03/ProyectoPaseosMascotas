package com.example.proyectopaseosmascotas.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.proyectopaseosmascotas.ui.viewmodel.PaseoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetallePaseo(
    paseoViewModel: PaseoViewModel,
    idPaseo: Int,
    onNavigateBack: () -> Unit,
    onNavigateToPhotos: (Int) -> Unit,
    onNavigateToReview: (Int) -> Unit,
    onNavigateToRoute: (Int) -> Unit
) {
    val estadoUi by paseoViewModel.estadoUi.collectAsStateWithLifecycle()

    LaunchedEffect(idPaseo) {
        paseoViewModel.cargarPaseoPorId(idPaseo)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Paseo") },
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
                estadoUi.paseoSeleccionado != null -> {
                    val paseo = estadoUi.paseoSeleccionado!!
                    val estadoNormalizado = paseo.estado?.lowercase()?.trim()

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp)
                            ) {
                                Text(
                                    text = "Estado: ",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                                StatusChip(estado = paseo.estado)

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = "Mascota: ${paseo.mascota?.nombre ?: "N/A"}",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = "Paseador: ${paseo.paseador?.nombre ?: "N/A"}",
                                    style = MaterialTheme.typography.bodyLarge
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "Programado para: ${paseo.programadoA}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Duración Estimada: ${paseo.duracionMinutos} minutos",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                paseo.notas?.let {
                                    if (it.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "Notas: ${it}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val paseoActivo = estadoNormalizado in listOf("accepted", "in_progress", "aceptado", "en curso", "finished", "finalizado", "completed")
                            val paseoFinalizado = estadoNormalizado in listOf("finished", "finalizado", "completed")

                            if (paseoActivo) {
                                Button(
                                    onClick = { onNavigateToRoute(paseo.id) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    shape = MaterialTheme.shapes.medium
                                ) {
                                    Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Ver Recorrido en Mapa")
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (paseoActivo) {
                                    OutlinedButton(
                                        onClick = { onNavigateToPhotos(paseo.id) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Fotos del Paseo")
                                    }
                                }

                                if (paseoFinalizado) {
                                    Button(
                                        onClick = { onNavigateToReview(paseo.id) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Dejar Review")
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    Text(
                        text = "No se pudo cargar la información del paseo",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}