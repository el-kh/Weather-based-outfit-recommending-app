package com.spm.weatherapp.network

import com.spm.weatherapp.api.response.ValidationErrorDto

typealias NetworkResourceSuccess<T> = NetworkResponse.Success<T>
typealias NetworkResourceHttpError<T> = NetworkResponse.Error<T>
typealias NetworkResourceFail<T> = NetworkResponse.Fail<T>

sealed class NetworkResponse<T> {

    class Success<T>(val data: T) : NetworkResponse<T>()
    class Error<T>(val statusCode: Int, val errors: List<String>) :
        NetworkResponse<T>()

    class ValidationError<T>(val errors: List<ValidationErrorDto>) :
        NetworkResponse<T>()

    class Fail<T>(val t: Throwable) : NetworkResponse<T>()
}