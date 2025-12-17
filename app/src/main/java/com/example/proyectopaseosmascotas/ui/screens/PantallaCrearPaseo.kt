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
/*import com.example.proyectopaseosmascotas.ui.viewmodel.DireccionViewModel*/
import com.example.proyectopaseosmascotas.ui.viewmodel.MascotaViewModel
import com.example.proyectopaseosmascotas.ui.viewmodel.PaseoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCrearPaseo(
    paseoViewModel: PaseoViewModel,
    mascotaViewModel: MascotaViewModel,
    /*direccionViewModel: DireccionViewModel,*/
    idPaseador: Int,
    onNavigateBack: () -> Unit,
) {
    var idMascotaSeleccionada by remember { mutableIntStateOf(0) }
    var fechaProgramada by remember { mutableStateOf("") }
    var horaProgramada by remember { mutableStateOf("") }

    /*val estadoUiDireccion by direccionViewModel.estadoUi.collectAsStateWithLifecycle()*/
    val estadoUiMascota by mascotaViewModel.estadoUi.collectAsStateWithLifecycle()

    var duracionMinutos by remember { mutableStateOf("60") }
    var notas by remember { mutableStateOf("") }

    val estadoUiPaseo by paseoViewModel.estadoUi.collectAsStateWithLifecycle()

    var latitud by remember { mutableStateOf("") }
    var longitud by remember { mutableStateOf("")}


    LaunchedEffect(estadoUiMascota.mascotas) {
        if (idMascotaSeleccionada == 0 && estadoUiMascota.mascotas.isNotEmpty()) {
            idMascotaSeleccionada = estadoUiMascota.mascotas.first().id
        }
    }

    LaunchedEffect(estadoUiPaseo.exito) {
        if (estadoUiPaseo.exito) {
            paseoViewModel.limpiarExito()
            onNavigateBack()
        }
    }

    LaunchedEffect(Unit) {
        mascotaViewModel.cargarMascotas()
        /*direccionViewModel.cargarDirecciones()*/
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Solicitar Paseo") },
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
                .padding(16.dp)
                .systemBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (estadoUiMascota.mascotas.isNotEmpty()) {
                var expandido by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = expandido,
                    onExpandedChange = { expandido = !expandido }
                ) {
                    OutlinedTextField(
                        value = estadoUiMascota.mascotas.find { it.id == idMascotaSeleccionada }?.nombre ?: "Selecciona una mascota",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Mascota") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                            .padding(bottom = 16.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandido,
                        onDismissRequest = { expandido = false }
                    ) {
                        estadoUiMascota.mascotas.forEach { mascota ->
                            DropdownMenuItem(
                                text = { Text(mascota.nombre ?: "") },
                                onClick = {
                                    idMascotaSeleccionada = mascota.id
                                    expandido = false
                                }
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = "Cargando mascotas...",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            OutlinedTextField(
                value = latitud,
                onValueChange = { latitud = it },
                label = { Text("Latitud") },
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = longitud,
                onValueChange = { longitud = it },
                label = { Text("Longitud") },
                modifier = Modifier.weight(1f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = fechaProgramada,
                    onValueChange = { fechaProgramada = it },
                    label = { Text("Fecha (AAAA-MM-DD)") },
                    placeholder = { Text("2026-01-01") },
                    modifier = Modifier.weight(1f),
                    enabled = !estadoUiPaseo.isLoading
                )

                OutlinedTextField(
                    value = horaProgramada,
                    onValueChange = { horaProgramada = it },
                    label = { Text("Hora (HH:mm)") },
                    placeholder = { Text("15:00") },
                    modifier = Modifier.weight(1f),
                    enabled = !estadoUiPaseo.isLoading
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = duracionMinutos,
                onValueChange = { duracionMinutos = it },
                label = { Text("Duración (minutos)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                enabled = !estadoUiPaseo.isLoading
            )

            OutlinedTextField(
                value = notas,
                onValueChange = { notas = it },
                label = { Text("Notas adicionales para el paseador") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                minLines = 3,
                maxLines = 5,
                enabled = !estadoUiPaseo.isLoading
            )

            if (estadoUiPaseo.error != null) {
                Text(
                    text = estadoUiPaseo.error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            Button(
                onClick = {
                    val fechaLimpia = fechaProgramada.trim()
                    val horaLimpia = horaProgramada.trim()

                    val regexFecha = """^\d{4}-\d{2}-\d{2}$""".toRegex()
                    val regexHora = """^\d{1,2}:\d{2}(:\d{2})?$""".toRegex()

                    if (!fechaLimpia.matches(regexFecha)) {
                        paseoViewModel.establecerError("Formato de fecha incorrecto. Use AAAA-MM-DD (ej: 2026-01-01)")
                        return@Button
                    }

                    if (!horaLimpia.matches(regexHora)) {
                        paseoViewModel.establecerError("Formato de hora incorrecto. Use HH:mm (ej: 15:00)")
                        return@Button
                    }

                    val horaFormateada = if (horaLimpia.count { it == ':' } == 1) {
                        "$horaLimpia:00"
                    } else {
                        horaLimpia
                    }

                    val programadoA = "$fechaLimpia $horaFormateada"
                    val duracion = duracionMinutos.toIntOrNull() ?: 60

                    paseoViewModel.crearPaseo(
                        idPaseador = idPaseador,
                        idMascota = idMascotaSeleccionada,
                        programadoA = programadoA,
                        duracionMinutos = duracion,
                        lat = latitud,
                        lng = longitud,
                        notas = notas.ifBlank { null }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = !estadoUiPaseo.isLoading &&
                        idMascotaSeleccionada > 0 &&
                        fechaProgramada.isNotBlank() &&
                        horaProgramada.isNotBlank() &&
                        duracionMinutos.toIntOrNull() != null
            ) {
                if (estadoUiPaseo.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Confirmar Solicitud de Paseo", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}