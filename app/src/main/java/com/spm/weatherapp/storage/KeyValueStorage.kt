package com.spm.weatherapp.storage

import kotlinx.coroutines.flow.Flow

interface KeyValueStorage {
    suspend fun saveBoolean(key: String, value: Boolean)
    suspend fun saveString(key: String, value: String)
    suspend fun setInt(key: String, value: Int)
    fun getBoolean(key: String, defaultValue: Boolean = false): Flow<Boolean>
    fun getString(key: String, defaultValue: String = ""): Flow<String>
    fun getStringOrNull(key: String, defaultValue: String? = null): Flow<String?>
    fun getInt(key: String, defaultValue: Int = 0): Flow<Int>
    fun containsKey(key: String): Flow<Boolean>
    suspend fun remove(key: String)
}