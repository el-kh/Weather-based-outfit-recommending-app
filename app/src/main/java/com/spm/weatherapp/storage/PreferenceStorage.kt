package com.spm.weatherapp.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.spm.weatherapp.util.SH_PREF_NAME
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PreferenceStorage(private val context: Context) : KeyValueStorage {

    // to make sure there's only one instance
    companion object {
        private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(SH_PREF_NAME)
    }

    override suspend fun saveBoolean(key: String, value: Boolean) {
        context.dataStore.edit { preference ->
            preference[booleanPreferencesKey(key)] = value
        }
    }

    override suspend fun saveString(key: String, value: String) {
        context.dataStore.edit { preference ->
            preference[stringPreferencesKey(key)] = value
        }
    }

    override suspend fun setInt(key: String, value: Int) {
        context.dataStore.edit { preference ->
            preference[intPreferencesKey(key)] = value
        }
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Flow<Boolean> {
        return context.dataStore.data.map { preference ->
            preference[booleanPreferencesKey(key)] ?: defaultValue
        }
    }

    override fun getString(key: String, defaultValue: String): Flow<String> {
        return context.dataStore.data.map { preference ->
            preference[stringPreferencesKey(key)] ?: defaultValue
        }
    }

    override fun getStringOrNull(key: String, defaultValue: String?): Flow<String?> {
        return context.dataStore.data.map { preference ->
            preference[stringPreferencesKey(key)] ?: defaultValue
        }
    }

    override fun getInt(key: String, defaultValue: Int): Flow<Int> {
        return context.dataStore.data.map { preference ->
            preference[intPreferencesKey(key)] ?: defaultValue
        }
    }

    override fun containsKey(key: String): Flow<Boolean> {
        return context.dataStore.data.map { preference ->
            preference.contains(stringPreferencesKey(key))
        }
    }

    override suspend fun remove(key: String) {
        context.dataStore.edit { preferences ->
            preferences.remove(stringPreferencesKey(key))
        }
    }
}