package com.campusflow.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.campusflow.app.data.remote.UserDto
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "campusflow_prefs")

enum class ThemeMode {
    DARK, LIGHT, SYSTEM
}

class TokenStore(private val context: Context) {

    private val gson = Gson()

    companion object {
        private val KEY_TOKEN = stringPreferencesKey("campusflow_token")
        private val KEY_USER_JSON = stringPreferencesKey("cached_user_json")
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val tokenFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_TOKEN]
    }

    val userFlow: Flow<UserDto?> = context.dataStore.data.map { prefs ->
        val json = prefs[KEY_USER_JSON]
        if (!json.isNullOrBlank()) {
            try {
                gson.fromJson(json, UserDto::class.java)
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }

    val themeModeFlow: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        when (prefs[KEY_THEME_MODE]) {
            "LIGHT" -> ThemeMode.LIGHT
            "SYSTEM" -> ThemeMode.SYSTEM
            else -> ThemeMode.DARK // Default to Dark mode
        }
    }

    suspend fun saveToken(token: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
        }
    }

    suspend fun getToken(): String? {
        return context.dataStore.data.map { it[KEY_TOKEN] }.first()
    }

    suspend fun saveUser(user: UserDto) {
        val json = gson.toJson(user)
        context.dataStore.edit { prefs ->
            prefs[KEY_USER_JSON] = json
        }
    }

    suspend fun getUser(): UserDto? {
        val json = context.dataStore.data.map { it[KEY_USER_JSON] }.first()
        return if (!json.isNullOrBlank()) {
            try {
                gson.fromJson(json, UserDto::class.java)
            } catch (e: Exception) {
                null
            }
        } else null
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = mode.name
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_TOKEN)
            prefs.remove(KEY_USER_JSON)
        }
    }
}

object SessionManager {
    private val _unauthorizedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val unauthorizedEvents: Flow<Unit> = _unauthorizedEvents.asSharedFlow()

    fun notifyUnauthorized() {
        _unauthorizedEvents.tryEmit(Unit)
    }
}
