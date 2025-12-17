package com.example.proyectopaseosmascotas.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.rememberAsyncImagePainter
import com.example.proyectopaseosmascotas.ui.viewmodel.MascotaViewModel
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import android.util.Log
import androidx.compose.foundation.clickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAgregarEditarMascota(
    mascotaViewModel: MascotaViewModel,
    idMascota: Int?,
    onNavigateBack: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }
    var urlFotoMostrar by remember { mutableStateOf<Uri?>(null) }
    var urlFotoSubir by remember { mutableStateOf<Uri?>(null) }

    val estadoUi by mascotaViewModel.estadoUi.collectAsStateWithLifecycle()
    val estaEditando = idMascota != null && idMascota > 0
    val contexto = LocalContext.current

    val lanzadorImagen = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        urlFotoMostrar = uri
        urlFotoSubir = uri
    }

    LaunchedEffect(idMascota) {
        if (estaEditando) {
            mascotaViewModel.cargarMascotas()
        }
    }

    LaunchedEffect(estadoUi.mascotas) {
        if (estaEditando && estadoUi.mascotas.isNotEmpty()) {
            estadoUi.mascotas.find { it.id == idMascota }?.let { mascota ->
                nombre = mascota.nombre ?: ""
                tipo = mascota.tipo ?: ""
                notas = mascota.notas ?: ""
                urlFotoMostrar = mascota.urlFoto?.toUri()
                urlFotoSubir = null // No subimos la foto si no se cambia
            }
        }
    }

    LaunchedEffect(estadoUi.exito) {
        if (estadoUi.exito) {
            mascotaViewModel.limpiarExito()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (estaEditando) "Editar Mascota" else "Agregar Mascota") },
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
                .verticalScroll(rememberScrollState()) // Permite el scroll si hay muchos campos
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(160.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .align(Alignment.CenterHorizontally)
                    .clickable { lanzadorImagen.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (urlFotoMostrar != null) {
                    val pintor = rememberAsyncImagePainter(urlFotoMostrar)
                    Image(
                        painter = pintor,
                        contentDescription = "Imagen de la mascota",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.AddAPhoto,
                                contentDescription = "Seleccionar foto",
                                modifier = Modifier.size(50.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Text(
                    text = if (urlFotoMostrar != null) "Tocar para cambiar" else "Añadir Foto",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre de la Mascota") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                enabled = !estadoUi.isLoading
            )

            OutlinedTextField(
                value = tipo,
                onValueChange = { tipo = it },
                label = { Text("Tipo (Perro, Gato, etc.)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                enabled = !estadoUi.isLoading
            )

            OutlinedTextField(
                value = notas,
                onValueChange = { notas = it },
                label = { Text("Notas de Cuidado/Comportamiento") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                minLines = 3,
                maxLines = 5,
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
                    if (nombre.isNotBlank() && tipo.isNotBlank()) {
                        val parteFoto = urlFotoSubir?.let { uri ->
                            uriAMultipart(contexto, uri)
                        }

                        Log.i("PantallaAgregarEditarMascota", "onSave click: urlFotoSubir=$urlFotoSubir parteFotoIsNull=${parteFoto == null}")

                        if (estaEditando) {
                            mascotaViewModel.actualizarMascota(idMascota!!, nombre, tipo, notas.ifBlank { null }, parteFoto)
                        } else {
                            mascotaViewModel.crearMascota(nombre, tipo, notas.ifBlank { null }, parteFoto)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = !estadoUi.isLoading && nombre.isNotBlank() && tipo.isNotBlank(),
                shape = MaterialTheme.shapes.medium
            ) {
                if (estadoUi.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (estaEditando) "Actualizar Mascota" else "Guardar Mascota", style = MaterialTheme.typography.titleMedium)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private fun uriAMultipart(contexto: Context, uri: Uri): MultipartBody.Part? {
    return try {
        val contentResolver = contexto.contentResolver
        val tipoMime = contentResolver.getType(uri) ?: "image/*"
        var nombreArchivo = "upload"

        contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val indice = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (indice >= 0) nombreArchivo = cursor.getString(indice)
            }
        }

        val extension = tipoMime.substringAfterLast('/', "jpg")
        val archivoTemp = File.createTempFile("upload", ".${extension}")

        contexto.contentResolver.openInputStream(uri)?.use { inputStream ->
            FileOutputStream(archivoTemp).use { output ->
                inputStream.copyTo(output)
            }
        }

        Log.i("PantallaAgregarEditarMascota", "uriAMultipart: tipoMime=$tipoMime nombreArchivo=$nombreArchivo tamaño=${archivoTemp.length()}")

        val cuerpoSolicitud = archivoTemp.asRequestBody(tipoMime.toMediaTypeOrNull())

        MultipartBody.Part.createFormData("photo", nombreArchivo, cuerpoSolicitud)
    } catch (e: Exception) {
        Log.e("PantallaAgregarEditarMascota", "Error preparando imagen para subir: ${e.message}", e)
        null
    }
}