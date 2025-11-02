package com.spm.weatherapp.di

import android.app.Application
import com.spm.weatherapp.AppDatabase
import com.spm.weatherapp.api.AuthInterceptor
import com.spm.weatherapp.api.NetworkService
import com.spm.weatherapp.data.dao.UserDao
import com.spm.weatherapp.network.createApiWithCallFactory
import com.spm.weatherapp.network.createClient
import com.spm.weatherapp.storage.KeyValueStorage
import com.spm.weatherapp.util.API
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor


fun provideApi(client: OkHttpClient): NetworkService {
    return createApiWithCallFactory(
        baseUrl = API,
        client = client,
        clazz = NetworkService::class.java
    )
}

fun provideHttpClient(
    authInterceptor: Interceptor, loggingInterceptor: Interceptor
): OkHttpClient {
    return createClient(listOf(authInterceptor, loggingInterceptor))
}

fun provideLoggerInterceptor(): Interceptor {
    return HttpLoggingInterceptor().setLevel(
        HttpLoggingInterceptor.Level.BODY
    )
}

fun provideAuthInterceptor(
    keyValueStorage: KeyValueStorage,
): Interceptor {
    return AuthInterceptor(keyValueStorage)
}

fun provideUserDao(database: AppDatabase): UserDao {
    return database.userDao()
}

fun provideWeatherAppDatabase(application: Application): AppDatabase {
    return AppDatabase.getInstance(application)
}
