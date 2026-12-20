package com.vadimus.lunami

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

private const val CLOUD_NAME = "wc0pxdy0"
private const val UPLOAD_PRESET = "lunveil_unsigned"
private const val UPLOAD_URL = "https://api.cloudinary.com/v1_1/$CLOUD_NAME/auto/upload"

private val httpClient = OkHttpClient()

data class UploadedFile(
    val url: String,
    val name: String,
    val size: Long,
    val mime: String
)

suspend fun uploadToCloudinary(context: Context, uri: Uri): UploadedFile = withContext(Dispatchers.IO) {
    val resolver = context.contentResolver
    var fileName = "file"
    var fileSize = 0L
    resolver.query(uri, null, null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (nameIdx >= 0) fileName = cursor.getString(nameIdx) ?: "file"
            if (sizeIdx >= 0) fileSize = cursor.getLong(sizeIdx)
        }
    }
    val mime = resolver.getType(uri) ?: "application/octet-stream"
    val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
        ?: throw Exception("Не удалось прочитать файл")

    val body = MultipartBody.Builder()
        .setType(MultipartBody.FORM)
        .addFormDataPart("upload_preset", UPLOAD_PRESET)
        .addFormDataPart("file", fileName, bytes.toRequestBody(mime.toMediaTypeOrNull()))
        .build()

    val request = Request.Builder().url(UPLOAD_URL).post(body).build()
    val response = httpClient.newCall(request).execute()
    response.use { res ->
        val text = res.body?.string() ?: ""
        if (!res.isSuccessful) throw Exception("Cloudinary ${res.code}: $text")
        val json = JSONObject(text)
        val url = json.optString("secure_url").ifBlank { json.optString("url") }
        if (url.isBlank()) throw Exception("Cloudinary: нет ссылки в ответе")
        UploadedFile(url, fileName, fileSize, mime)
    }
}