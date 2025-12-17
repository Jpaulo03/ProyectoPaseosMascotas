package com.example.proyectopaseosmascotas.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.proyectopaseosmascotas.ui.viewmodel.PaseadorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetallePaseador(
    paseadorViewModel: PaseadorViewModel,
    idPaseador: Int,
    onNavigateBack: () -> Unit,
    onNavigateToCreateWalk: (Int) -> Unit
) {
    val estadoUi by paseadorViewModel.estadoUi.collectAsStateWithLifecycle()

    LaunchedEffect(idPaseador) {
        paseadorViewModel.cargarPaseadorPorId(idPaseador)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Paseador") },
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
                estadoUi.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                estadoUi.paseadorSeleccionado != null -> {
                    val paseador = estadoUi.paseadorSeleccionado!!

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (paseador.urlFoto.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .size(150.dp)
                                    .clip(CircleShape)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = "Sin foto", modifier = Modifier.size(75.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            AsyncImage(
                                model = paseador.urlFoto,
                                contentDescription = paseador.nombre ?: "",
                                modifier = Modifier
                                    .size(150.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = paseador.nombre ?: "",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Spacer(modifier = Modifier.height(32.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "Tarifa por hora",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = paseador.extras?.precioHora ?: "No especificado",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        Button(
                            onClick = { onNavigateToCreateWalk(paseador.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text("Solicitar Paseo", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
                else -> {
                    Text(
                        text = "No se pudo cargar la información del paseador",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}