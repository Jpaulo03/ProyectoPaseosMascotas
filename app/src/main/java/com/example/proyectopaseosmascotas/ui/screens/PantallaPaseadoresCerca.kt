package com.example.proyectopaseosmascotas.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.proyectopaseosmascotas.data.model.Paseador
import com.example.proyectopaseosmascotas.ui.viewmodel.PaseadorViewModel
import com.google.android.gms.location.LocationServices

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPaseadoresCercanos(
    paseadorViewModel: PaseadorViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToWalkerDetail: (Int) -> Unit
) {
    val estadoUi by paseadorViewModel.estadoUi.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var tienePermisoUbicacion by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val lanzadorPermisos = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        tienePermisoUbicacion = concedido
        if (concedido) {
            cargarPaseadoresCercanos(context, paseadorViewModel)
        }
    }

    LaunchedEffect(tienePermisoUbicacion) {
        if (tienePermisoUbicacion) {
            cargarPaseadoresCercanos(context, paseadorViewModel)
        } else {
            lanzadorPermisos.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Paseadores") },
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
                !tienePermisoUbicacion -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Se necesita permiso de ubicación para ver paseadores", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = {
                            lanzadorPermisos.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                        }) {
                            Text("Otorgar permiso")
                        }
                    }
                }
                estadoUi.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                estadoUi.error != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Error: ${estadoUi.error}",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        Button(onClick = {
                            cargarPaseadoresCercanos(context, paseadorViewModel)
                        }) {
                            Text("Reintentar")
                        }
                    }
                }
                estadoUi.paseadores.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "No hay paseadores disponibles cerca",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        Button(onClick = {
                            cargarPaseadoresCercanos(context, paseadorViewModel)
                        }) {
                            Text("Buscar de nuevo")
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(estadoUi.paseadores) { paseador ->
                            ItemPaseador(
                                paseador = paseador,
                                onClick = { onNavigateToWalkerDetail(paseador.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ItemPaseador(
    paseador: Paseador,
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
            if (paseador.urlFoto.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = "Sin foto", modifier = Modifier.size(32.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                AsyncImage(
                    model = paseador.urlFoto,
                    contentDescription = paseador.nombre ?: "",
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
                    text = paseador.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

            }
        }
    }
}

private fun cargarPaseadoresCercanos(context: android.content.Context, paseadorViewModel: PaseadorViewModel) {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    try {
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    android.util.Log.d("PantallaPaseadoresCercanos", "Location found: ${location.latitude}, ${location.longitude}")
                    paseadorViewModel.cargarPaseadoresCercanos(
                        location.latitude.toString(),
                        location.longitude.toString()
                    )
                } else {
                    android.util.Log.e("PantallaPaseadoresCercanos", "Location is null, using default coordinates")
                    paseadorViewModel.cargarPaseadoresCercanos("-17.7833", "-63.1821")
                }
            }
            .addOnFailureListener { exception ->
                android.util.Log.e("PantallaPaseadoresCercanos", "Failed to get location: ${exception.message}")
                paseadorViewModel.cargarPaseadoresCercanos("-17.7833", "-63.1821")
            }
    } catch (e: SecurityException) {
        android.util.Log.e("PantallaPaseadoresCercanos", "Security exception: ${e.message}")
        paseadorViewModel.cargarPaseadoresCercanos("-17.7833", "-63.1821")
    }
}