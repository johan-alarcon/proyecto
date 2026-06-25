package com.example.proyecto.utils

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

fun imageToMultipart(uri: Uri?, context: Context): MultipartBody.Part? {
    if (uri == null) return null
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val bytes = inputStream.use { it.readBytes() }
        val requestBody = bytes.toRequestBody("image/*".toMediaTypeOrNull())
        MultipartBody.Part.createFormData("imagen", "image_${System.currentTimeMillis()}.jpg", requestBody)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}