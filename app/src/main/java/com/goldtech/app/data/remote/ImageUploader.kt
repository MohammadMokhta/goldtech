package com.goldtech.app.data.remote

import android.content.Context
import android.net.Uri
import com.goldtech.app.domain.repository.RemoteBackend
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Uploads picked content:// images to Supabase Storage when a backend is configured.
 * In offline demo mode, or if an upload fails, the local URI is kept so the workflow never blocks.
 */
@Singleton
class ImageUploader @Inject constructor(
    @ApplicationContext private val context: Context,
    private val remoteBackend: RemoteBackend
) {
    suspend fun uploadAll(uris: List<String>, folder: String, bucket: String = "equipment-images"): List<String> {
        if (!remoteBackend.isConfigured) return uris
        return uris.map { uri ->
            if (!uri.startsWith("content://")) return@map uri
            runCatching {
                val bytes = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(Uri.parse(uri))?.use { it.readBytes() }
                } ?: return@map uri
                remoteBackend.uploadImage(bucket, "$folder/${UUID.randomUUID()}.jpg", bytes).getOrElse { uri }
            }.getOrDefault(uri)
        }
    }
}
