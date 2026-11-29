package com.example.data.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.platformPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "himilo_platform_prefs"
)

interface PlatformPreferencesStore {
    fun observeRoleplayWatchlist(): Flow<Boolean>
    suspend fun setRoleplayWatchlist(enabled: Boolean)
}

class PlatformPreferencesStorage(
    private val context: Context
) : PlatformPreferencesStore {

    override fun observeRoleplayWatchlist(): Flow<Boolean> =
        context.platformPrefsDataStore.data.map { prefs ->
            prefs[KEY_ROLEPLAY_WATCHLIST] ?: false
        }

    override suspend fun setRoleplayWatchlist(enabled: Boolean) {
        context.platformPrefsDataStore.edit { prefs ->
            prefs[KEY_ROLEPLAY_WATCHLIST] = enabled
        }
    }

    private companion object {
        val KEY_ROLEPLAY_WATCHLIST = booleanPreferencesKey("himilo_roleplay_watchlist")
    }
}
