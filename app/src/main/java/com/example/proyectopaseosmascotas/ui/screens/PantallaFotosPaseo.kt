package com.example.proyectopaseosmascotas.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.proyectopaseosmascotas.ui.viewmodel.PaseoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaFotosPaseo(
    paseoViewModel: PaseoViewModel,
    idPaseo: Int,
    onNavigateBack: () -> Unit
) {
    val estadoUi by paseoViewModel.estadoUi.collectAsStateWithLifecycle()

    LaunchedEffect(idPaseo) {
        android.util.Log.d("PantallaFotosPaseo", "Loading photos for walk $idPaseo")
        paseoViewModel.cargarFotosPaseo(idPaseo)
    }

    LaunchedEffect(estadoUi.fotosPaseo) {
        android.util.Log.d("PantallaFotosPaseo", "UI received ${estadoUi.fotosPaseo.size} photos")
        estadoUi.fotosPaseo.forEach { foto ->
            android.util.Log.d("PantallaFotosPaseo", "Photo ${foto.id}: URL='${foto.urlFoto}'")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Fotos del Paseo") },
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
                    android.util.Log.d("PantallaFotosPaseo", "Loading...")
                }
                estadoUi.fotosPaseo.isEmpty() -> {
                    Text(
                        text = "No hay fotos disponibles para este paseo",
                        modifier = Modifier.align(Alignment.Center),
                        style = MaterialTheme.typography.titleMedium
                    )
                    android.util.Log.d("PantallaFotosPaseo", "No photos to display")
                }
                else -> {
                    android.util.Log.d("PantallaFotosPaseo", "Displaying ${estadoUi.fotosPaseo.size} photos in grid")
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(estadoUi.fotosPaseo) { foto ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                            ) {
                                val urlImagen = foto.urlFoto?.takeIf { it != "null" && it.isNotBlank() }

                                if (urlImagen == null) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Sin foto", style = MaterialTheme.typography.bodySmall)
                                            Text("ID: ${foto.id}", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                    android.util.Log.w("PantallaFotosPaseo", "Photo ${foto.id} has no valid URL")
                                } else {
                                    AsyncImage(
                                        model = urlImagen,
                                        contentDescription = "Foto del paseo ${foto.idPaseo}",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                        onError = { error ->
                                            android.util.Log.e("PantallaFotosPaseo", "Error loading image $urlImagen: ${error.result.throwable.message}")
                                        },
                                        onSuccess = {
                                            android.util.Log.d("PantallaFotosPaseo", "Successfully loaded: $urlImagen")
                                        }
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