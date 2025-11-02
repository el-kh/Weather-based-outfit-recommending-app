package com.spm.weatherapp.network

import com.spm.weatherapp.network.NetworkResponse.Fail
import okhttp3.Request
import okhttp3.ResponseBody
import okio.Timeout
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Converter
import retrofit2.Invocation
import retrofit2.Response

internal class NetworkResponseCall<S : Any, E : Any>(
    private val delegate: Call<ApiResponse<S>>,
    private val errorConverter: Converter<ResponseBody, E>
) : Call<NetworkResponse<ApiResponse<S>>> {

    override fun enqueue(callback: Callback<NetworkResponse<ApiResponse<S>>>) {
        delegate.enqueue(object : Callback<ApiResponse<S>> {
            override fun onResponse(
                call: Call<ApiResponse<S>>,
                response: Response<ApiResponse<S>>
            ) {
                handleResponseSuccess(callback, call, response)
            }

            override fun onFailure(call: Call<ApiResponse<S>>, t: Throwable) {
                handleResponseFailure(callback, t)
            }
        })
    }

    override fun clone(): Call<NetworkResponse<ApiResponse<S>>> =
        NetworkResponseCall(delegate.clone(), errorConverter)

    override fun execute(): Response<NetworkResponse<ApiResponse<S>>> {
        throw UnsupportedOperationException("NetworkResponseCall doesn't support execute")
    }

    override fun isExecuted() = delegate.isExecuted

    override fun cancel() = delegate.cancel()

    override fun isCanceled() = delegate.isCanceled

    override fun request(): Request = delegate.request()

    override fun timeout(): Timeout = delegate.timeout()

    fun getDelegate() = delegate

    fun handleResponseSuccess(
        callback: Callback<NetworkResponse<ApiResponse<S>>>,
        call: Call<ApiResponse<S>>,
        response: Response<ApiResponse<S>>
    ) {
        val body = response.body()
        if (response.isSuccessful) {
            if (body == null) {
                handleFail(call, callback)
            } else {
                if (!body.isSuccess) {
                    handleHttpError(response, body, callback)
                } else {
                    handleSuccess(body, callback)
                }
            }
        } else {
            val errorBody: ResponseBody = response.errorBody() ?: return handleFail(call, callback)
            return try {
                @Suppress("UNCHECKED_CAST")
                val convertedBody = errorConverter.convert(errorBody) as ApiResponse<S>
                handleHttpError(response, convertedBody, callback)
            } catch (error: Throwable) {
                handleFail(call, callback)
            }
        }
    }

    private fun handleFail(
        call: Call<ApiResponse<S>>,
        callback: Callback<NetworkResponse<ApiResponse<S>>>
    ) {
        val invocation = call.request().tag(Invocation::class.java)
        val method = invocation?.method()
        val e = KotlinNullPointerException(
            "Response from ${method?.declaringClass?.name}.${method?.name} was null but " +
                    "response body type was declared as non-null"
        )
        callback.onResponse(
            this@NetworkResponseCall,
            Response.success(NetworkResourceFail(e))
        )
    }

    private fun handleHttpError(
        response: Response<ApiResponse<S>>,
        body: ApiResponse<S>,
        callback: Callback<NetworkResponse<ApiResponse<S>>>
    ) {
        if (body.validationErrors?.isEmpty() == true) {
            callback.onResponse(
                this@NetworkResponseCall,
                Response.success(NetworkResponse.Error(response.code(), body.errors))
            )
        } else {
            callback.onResponse(
                this@NetworkResponseCall,
                Response.success(
                    NetworkResponse.ValidationError(
                        body.validationErrors!!
                    )
                )
            )
        }
    }

    private fun handleSuccess(
        body: ApiResponse<S>,
        callback: Callback<NetworkResponse<ApiResponse<S>>>
    ) {
        callback.onResponse(
            this@NetworkResponseCall,
            Response.success(NetworkResponse.Success(body))
        )
    }

    fun handleResponseFailure(
        callback: Callback<NetworkResponse<ApiResponse<S>>>,
        t: Throwable
    ) {
        callback.onResponse(
            this@NetworkResponseCall,
            Response.success(Fail(t))
        )
    }
}
