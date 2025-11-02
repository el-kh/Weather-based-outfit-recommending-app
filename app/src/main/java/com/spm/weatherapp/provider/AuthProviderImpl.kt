package com.spm.weatherapp.provider

import com.spm.weatherapp.storage.KeyValueStorage
import com.spm.weatherapp.util.ACCESS_TOKEN
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthProviderImpl(keyValueStorage: KeyValueStorage) : AuthProvider {
    override val isAuthenticated: Flow<Boolean> =
        keyValueStorage.getString(ACCESS_TOKEN).map { it.isNotEmpty() }
}