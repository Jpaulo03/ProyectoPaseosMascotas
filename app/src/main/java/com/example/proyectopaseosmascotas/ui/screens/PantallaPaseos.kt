package com.example.proyectopaseosmascotas.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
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
import com.example.proyectopaseosmascotas.data.model.Paseo
import com.example.proyectopaseosmascotas.ui.viewmodel.PaseoViewModel
import android.util.Log


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPaseos(
    paseoViewModel: PaseoViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToWalkDetail: (Int) -> Unit,
    onNavigateToNearbyWalkers: () -> Unit
) {
    val estadoUi by paseoViewModel.estadoUi.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        paseoViewModel.cargarPaseos()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Todos mis Paseos") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                }
            )
        },

        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToNearbyWalkers) {
                Icon(Icons.Default.Add, "Nuevo paseo")
            }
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
                estadoUi.listaPaseos.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No tienes paseos registrados.",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(estadoUi.listaPaseos) { paseo ->
                            ItemPaseo(
                                paseo = paseo,
                                onClick = { onNavigateToWalkDetail(paseo.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ItemPaseo(
    paseo: Paseo,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (paseo.mascota?.urlFoto.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = "Sin foto", modifier = Modifier.size(32.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                AsyncImage(
                    model = paseo.mascota?.urlFoto,
                    contentDescription = paseo.mascota.nombre ?: "",
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = paseo.mascota?.nombre ?: "Mascota",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Paseador: ${paseo.paseador?.nombre ?: "N/A"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Fecha: ${paseo.programadoA?.split(" ")?.first() ?: ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            StatusChip(estado = paseo.estado)
        }
    }
}

@Composable
fun StatusChip(estado: String?) {
    val estadoNormalizado = estado.orEmpty().lowercase().trim()

    Log.d("StatusDebug", "Estado API: '$estado' | Normalizado: '$estadoNormalizado'")

    val textoEstado = when (estadoNormalizado) {
        "pending" -> "Pendiente"
        "accepted" -> "Aceptado"
        "in_progress" -> "En Curso"
        "completed", "finished" -> "Finalizado"
        "rejected" -> "Rechazado"
        else -> "Desconocido"
    }

    val colorContenedor = MaterialTheme.colorScheme.surfaceVariant

    val colorTexto = when (estadoNormalizado) {
        "pending" -> MaterialTheme.colorScheme.onTertiaryContainer
        "accepted" -> MaterialTheme.colorScheme.onSecondaryContainer
        "in_progress" -> MaterialTheme.colorScheme.onPrimaryContainer
        "completed", "finished" -> MaterialTheme.colorScheme.onSurfaceVariant
        "rejected" -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        color = colorContenedor,
        shape = MaterialTheme.shapes.extraSmall
    ) {
        Text(
            text = textoEstado,
            color = colorTexto,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall
        )
    }
}