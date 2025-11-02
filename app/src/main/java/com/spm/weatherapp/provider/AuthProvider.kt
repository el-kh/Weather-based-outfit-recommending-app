package com.spm.weatherapp.provider

import kotlinx.coroutines.flow.Flow

interface AuthProvider {
    val isAuthenticated: Flow<Boolean>
}
