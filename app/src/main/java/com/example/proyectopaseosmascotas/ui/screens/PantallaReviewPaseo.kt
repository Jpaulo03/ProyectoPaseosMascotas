package com.example.proyectopaseosmascotas.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.proyectopaseosmascotas.ui.viewmodel.PaseoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaReviewPaseo(
    paseoViewModel: PaseoViewModel,
    idPaseo: Int,
    onNavigateBack: () -> Unit
) {
    val estadoUi by paseoViewModel.estadoUi.collectAsStateWithLifecycle()

    var calificacion by remember { mutableStateOf(5) }
    var comentario by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        paseoViewModel.limpiarError()
    }

    LaunchedEffect(estadoUi.exito) {
        if (estadoUi.exito) {
            onNavigateBack()
            paseoViewModel.limpiarExito()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calificar Paseo") },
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Tu Experiencia",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Text(
                    text = "Calificación (1-5 Estrellas):",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 24.dp)
                ) {
                    (1..5).forEach { i ->
                        val seleccionado = i <= calificacion
                        Button(
                            onClick = { calificacion = i },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (seleccionado) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (seleccionado) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.size(50.dp)
                        ) {
                            Text(text = i.toString(), style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }

                OutlinedTextField(
                    value = comentario,
                    onValueChange = { comentario = it },
                    label = { Text("Comentario (Tu opinión es importante)") },
                    placeholder = { Text("Escribe aquí tu comentario...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .padding(bottom = 32.dp),
                    enabled = !estadoUi.isLoading
                )

                if (estadoUi.error != null) {
                    Text(
                        text = estadoUi.error ?: "",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                Button(
                    onClick = {
                        if (calificacion in 1..5 && comentario.trim().isNotEmpty()) {
                            paseoViewModel.enviarReview(idPaseo, calificacion, comentario.trim())
                        } else {
                            paseoViewModel.establecerError("Por favor, selecciona una calificación y escribe un comentario.")
                        }
                    },
                    enabled = !estadoUi.isLoading && calificacion > 0 && comentario.trim().isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    if (estadoUi.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Enviar Calificación", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}