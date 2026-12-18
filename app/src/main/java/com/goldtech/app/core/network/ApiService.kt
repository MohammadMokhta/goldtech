package com.goldtech.app.core.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

@Serializable
data class ServiceCategoryDto(
    val id: String,
    val name: String,
    val slug: String = "",
    val icon: String = "",
    val description: String = "",
    @SerialName("base_price") val basePrice: Long = 0L
)

/**
 * Retrofit contract for Supabase's PostgREST/Auth REST endpoints. The Android client uses Room in
 * offline demo mode; when Supabase is configured, the same anon JWT is used by the Kotlin SDK client.
 */
interface SupabaseApi {
    @GET("rest/v1/service_categories")
    suspend fun serviceCategories(
        @Query("select") select: String = "*",
        @Query("is_active") active: String = "eq.true",
        @Header("apikey") apiKey: String
    ): List<ServiceCategoryDto>

    @GET("auth/v1/health")
    suspend fun health(@Header("apikey") apiKey: String): Response<Unit>
}
