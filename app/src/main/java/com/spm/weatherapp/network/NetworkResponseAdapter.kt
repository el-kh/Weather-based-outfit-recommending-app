package com.spm.weatherapp.network

import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.CallAdapter
import retrofit2.Converter
import java.lang.reflect.Type

internal class NetworkResponseAdapter<S : Any, E : Any>(
    private val successType: Type, private val errorBodyConverter: Converter<ResponseBody, E>
) : CallAdapter<ApiResponse<S>, Call<NetworkResponse<ApiResponse<S>>>> {
    override fun responseType(): Type = successType

    override fun adapt(call: Call<ApiResponse<S>>) = NetworkResponseCall(call, errorBodyConverter)
}
