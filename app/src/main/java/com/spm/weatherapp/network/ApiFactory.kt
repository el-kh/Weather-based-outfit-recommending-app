package com.spm.weatherapp.network

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Converter
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import kotlin.collections.forEach

fun <T> createApiWithCallFactory(
    baseUrl: String,
    client: OkHttpClient,
    clazz: Class<T>,
    converter: Converter.Factory = createDefaultConverter()
): T {
    return Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addCallAdapterFactory(NetworkResponseAdapterFactory())
        .addConverterFactory(converter)
        .build()
        .create(clazz)
}


fun createClient(
    interceptors: List<Interceptor>,
    authenticator: Authenticator? = null
): OkHttpClient {
    return OkHttpClient.Builder().apply {
        connectTimeout(60, TimeUnit.SECONDS)
        readTimeout(60, TimeUnit.SECONDS)
        writeTimeout(60, TimeUnit.SECONDS)
        interceptors.forEach { addInterceptor(it) }
        authenticator?.let { authenticator(it) }
    }.build()
}

fun createDefaultSerializer(): Json {
    return Json {
        isLenient = true
        ignoreUnknownKeys = true
        coerceInputValues = true
    }
}

fun createDefaultConverter(): Converter.Factory {
    return createDefaultSerializer().asConverterFactory("application/json".toMediaType())
}
