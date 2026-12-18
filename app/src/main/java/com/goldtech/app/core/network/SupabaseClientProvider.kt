package com.goldtech.app.core.network

import com.goldtech.app.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Creates the Supabase client only when URL and anon key are configured in local.properties.
 * Only the anon key belongs in the Android app. Service-role keys must never be shipped.
 */
@Singleton
class SupabaseClientProvider @Inject constructor() {
    val isConfigured: Boolean =
        BuildConfig.SUPABASE_URL.startsWith("http") && BuildConfig.SUPABASE_ANON_KEY.isNotBlank()

    val client: SupabaseClient? by lazy {
        if (!isConfigured) null else createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL.trimEnd('/'),
            supabaseKey = BuildConfig.SUPABASE_ANON_KEY
        ) {
            install(Auth) {
                alwaysAutoRefresh = false
            }
            install(Postgrest)
            install(Storage)
        }
    }
}
