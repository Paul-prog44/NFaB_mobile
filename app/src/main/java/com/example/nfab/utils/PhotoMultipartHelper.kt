package com.example.nfab.utils

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

private const val MAX_PHOTO_BYTES = 5 * 1024 * 1024 // 5 Mo

private val ALLOWED_MIME_TO_EXT = mapOf(
    "image/jpeg" to "jpg",
    "image/jpg" to "jpg",
    "image/png" to "png",
    "image/webp" to "webp"
)

fun uriToPhotoPart(
    context: Context,
    uri: Uri,
    friendId: Int
): Result<MultipartBody.Part> {
    val rawMime = context.contentResolver.getType(uri)?.lowercase() ?: "image/jpeg"
    val ext = ALLOWED_MIME_TO_EXT[rawMime]
        ?: return Result.failure(IllegalArgumentException("Format non supporté : $rawMime"))

    val mimeType = if (rawMime == "image/jpg") "image/jpeg" else rawMime

    val bytes = try {
        context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
    } catch (e: IOException) {
        return Result.failure(e)
    } ?: return Result.failure(IOException("Impossible d'ouvrir le flux de la photo"))

    if (bytes.isEmpty()) {
        return Result.failure(IllegalArgumentException("Le fichier photo est vide"))
    }
    if (bytes.size > MAX_PHOTO_BYTES) {
        return Result.failure(IllegalArgumentException("La photo dépasse 5 Mo"))
    }

    val mediaType = mimeType.toMediaTypeOrNull()
    val requestBody = bytes.toRequestBody(mediaType)
    val part = MultipartBody.Part.createFormData(
        "file",
        "friend_${friendId}.$ext",
        requestBody
    )

    return Result.success(part)
}