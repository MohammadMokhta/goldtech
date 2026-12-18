package com.goldtech.app.core.network

import com.goldtech.app.BuildConfig
import com.goldtech.app.domain.repository.RemoteBackend
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseRemoteBackend @Inject constructor(
    private val provider: SupabaseClientProvider,
    private val okHttpClient: OkHttpClient
) : RemoteBackend {

    override val isConfigured: Boolean get() = provider.isConfigured

    override suspend fun signOut() {
        val client = provider.client ?: return
        runCatching { client.auth.signOut() }
    }

    override suspend fun uploadImage(bucket: String, path: String, bytes: ByteArray): Result<String> = runCatching {
        val client = provider.client ?: throw IllegalStateException("Supabase پیکربندی نشده است.")
        val storage = client.storage.from(bucket)
        storage.upload(path, bytes, true)
        storage.publicUrl(path)
    }

    override suspend fun ping(): Boolean = withContext(Dispatchers.IO) {
        if (!provider.isConfigured) return@withContext false
        runCatching {
            val request = Request.Builder()
                .url(BuildConfig.SUPABASE_URL.trimEnd('/') + "/auth/v1/health")
                .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
                .get()
                .build()
            okHttpClient.newCall(request).execute().use { it.isSuccessful }
        }.getOrDefault(false)
    }
}
