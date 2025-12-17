package com.example.proyectopaseosmascotas.data.repository

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream

fun uriAMultipart(context: Context, uri: Uri, fieldName: String): MultipartBody.Part? {
    val contentResolver = context.contentResolver
    val mimeType = contentResolver.getType(uri) ?: "image/*"
    val inputStream = contentResolver.openInputStream(uri)

    if (inputStream == null) {
        return null
    }

    val file = File(context.cacheDir, "upload_" + System.currentTimeMillis() + ".tmp")
    FileOutputStream(file).use { outputStream ->
        inputStream.copyTo(outputStream)
    }

    val requestFile = file.asRequestBody(mimeType.toMediaTypeOrNull())
    return MultipartBody.Part.createFormData(fieldName, file.name, requestFile)
}