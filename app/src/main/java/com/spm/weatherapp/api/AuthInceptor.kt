package com.spm.weatherapp.api

import com.spm.weatherapp.storage.KeyValueStorage
import com.spm.weatherapp.util.ACCESS_TOKEN
import com.spm.weatherapp.util.REFRESH_TOKEN
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import java.net.HttpURLConnection

class AuthInterceptor(
    private val dataStore: KeyValueStorage
) :
    Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        return runBlocking {
            val original: Request = chain.request()
            val accessToken = dataStore.getString(ACCESS_TOKEN).first()
            println(accessToken)
            val response =
                chain.proceed(
                    newRequestWithAccessToken(
                        accessToken,
                        original
                    )
                )

            if (response.code == HttpURLConnection.HTTP_UNAUTHORIZED) {
                dataStore.saveString(ACCESS_TOKEN, "")
                dataStore.saveString(REFRESH_TOKEN, "")
                response
            } else {
                response
            }
        }
    }

    private fun newRequestWithAccessToken(
        accessToken: String,
        request: Request
    ): Request =
        request.newBuilder()
            .header("Authorization", accessToken)
            .build()
}