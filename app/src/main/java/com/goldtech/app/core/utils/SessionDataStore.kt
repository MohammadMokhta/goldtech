package com.goldtech.app.core.utils

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.sessionDataStore by preferencesDataStore(name = "goldtech_session")

class SessionStore(private val context: Context) {
    private val userIdKey = stringPreferencesKey("user_id")
    private val guestKey = booleanPreferencesKey("is_guest")

    suspend fun read(): Pair<String?, Boolean> {
        val prefs = context.sessionDataStore.data.first()
        return prefs[userIdKey] to (prefs[guestKey] ?: false)
    }

    suspend fun saveUser(userId: String) {
        context.sessionDataStore.edit {
            it[userIdKey] = userId
            it[guestKey] = false
        }
    }

    suspend fun saveGuest() {
        context.sessionDataStore.edit {
            it.remove(userIdKey)
            it[guestKey] = true
        }
    }

    suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }
}
