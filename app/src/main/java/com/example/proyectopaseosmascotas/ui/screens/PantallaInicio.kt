package com.example.proyectopaseosmascotas.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.proyectopaseosmascotas.ui.viewmodel.AutenticacionViewModel
import android.net.Uri
import coil.compose.AsyncImage
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.example.proyectopaseosmascotas.data.repository.uriAMultipart

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInicio(
    authViewModel: AutenticacionViewModel,
    onNavigateToMyPets: () -> Unit,
    onNavigateToWalks: () -> Unit,
    onLogout: () -> Unit
) {
    val estadoUi by authViewModel.estadoUi.collectAsStateWithLifecycle()
    val fotoPerfilUriTemporal by authViewModel.fotoPerfilUriTemporal.collectAsStateWithLifecycle()
    val contexto = LocalContext.current

    val lanzadorImagen = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        authViewModel.setFotoPerfilUriTemporal(uri)

        if (uri != null) {
            val parteFoto = uriAMultipart(contexto, uri, fieldName = "photo")
            if (parteFoto != null) {
                authViewModel.subirFotoDueno(parteFoto)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inicio") },
                actions = {
                    IconButton(onClick = {
                        authViewModel.cerrarSesion()
                        onLogout()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, "Cerrar sesión")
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
            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { lanzadorImagen.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                val fotoPerfilUrl = estadoUi.usuario?.urlFoto

                val imageUrlToShow = fotoPerfilUriTemporal ?: fotoPerfilUrl
                val esUrlCadenaVacia = (imageUrlToShow as? String).isNullOrBlank()

                if (imageUrlToShow == null || esUrlCadenaVacia) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Foto de perfil",
                        modifier = Modifier.size(60.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    AsyncImage(
                        model = imageUrlToShow,
                        contentDescription = "Foto de perfil del usuario",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Bienvenido",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 40.dp)
            )

            MenuCard(
                title = "Mis Mascotas",
                onClick = onNavigateToMyPets
            )

            MenuCard(
                title = "Paseos",
                onClick = onNavigateToWalks
            )
        }
    }
}

@Composable
fun MenuCard(
    title: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .height(100.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}