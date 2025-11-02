package com.spm.weatherapp.domain

typealias ResourceSuccess<T> = ResourceResponse.Success<T>
typealias ResourceHttpError<T> = ResourceResponse.Error<T>
typealias ResourceHttpValidationError<T> = ResourceResponse.ErrorValidation<T>
typealias ResourceFail<T> = ResourceResponse.Fail<T>

sealed class ResourceResponse<out T> {

    class Success<T>(val data: T) : ResourceResponse<T>()
    class Error<T>(val statusCode: Int, val errors: List<String>) :
        ResourceResponse<T>()

    class ErrorValidation<T>(val errors: List<ValidationError>) :
        ResourceResponse<T>()

    class Fail<T>(val t: Throwable) : ResourceResponse<T>() {

        override fun toString(): String {
            return "Response Fail $t"
        }
    }
}

fun <T> ResourceResponse<T>.dataOrNull(): T? {
    return (this as? ResourceSuccess)?.data
}
