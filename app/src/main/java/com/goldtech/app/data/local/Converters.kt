package com.goldtech.app.data.local

import androidx.room.TypeConverter
import com.goldtech.app.domain.model.Address
import com.goldtech.app.domain.model.OrderItem
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @TypeConverter
    fun fromStringList(value: List<String>?): String = json.encodeToString(value ?: emptyList())

    @TypeConverter
    fun toStringList(value: String?): List<String> =
        runCatching { json.decodeFromString<List<String>>(value ?: "[]") }.getOrDefault(emptyList())

    @TypeConverter
    fun fromStringMap(value: Map<String, String>?): String = json.encodeToString(value ?: emptyMap())

    @TypeConverter
    fun toStringMap(value: String?): Map<String, String> =
        runCatching { json.decodeFromString<Map<String, String>>(value ?: "{}") }.getOrDefault(emptyMap())

    @TypeConverter
    fun fromOrderItems(value: List<OrderItem>?): String = json.encodeToString(value ?: emptyList())

    @TypeConverter
    fun toOrderItems(value: String?): List<OrderItem> =
        runCatching { json.decodeFromString<List<OrderItem>>(value ?: "[]") }.getOrDefault(emptyList())

    @TypeConverter
    fun fromAddress(value: Address?): String? = value?.let { json.encodeToString(it) }

    @TypeConverter
    fun toAddress(value: String?): Address? =
        value?.let { runCatching { json.decodeFromString<Address>(it) }.getOrNull() }
}
