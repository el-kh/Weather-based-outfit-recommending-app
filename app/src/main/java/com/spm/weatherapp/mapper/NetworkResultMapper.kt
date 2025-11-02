package com.spm.weatherapp.mapper

import com.spm.weatherapp.network.NetworkResponse
import com.spm.weatherapp.api.response.PagedInfoDto
import com.spm.weatherapp.api.response.ValidationErrorDto
import com.spm.weatherapp.domain.PagedData
import com.spm.weatherapp.domain.PagedInfo
import com.spm.weatherapp.domain.ResourceResponse
import com.spm.weatherapp.domain.ValidationError
import com.spm.weatherapp.network.ApiResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

fun <T, K> NetworkResponse<ApiResponse<T>>.mapDomain(block: (T?) -> K): ResourceResponse<K> {
    return when (this) {
        is NetworkResponse.Fail -> ResourceResponse.Fail(t)
        is NetworkResponse.Error -> ResourceResponse.Error(statusCode, errors)
        is NetworkResponse.ValidationError -> ResourceResponse.ErrorValidation(
            errors.map(::toValidation)
        )

        is NetworkResponse.Success -> ResourceResponse.Success(data = block(data.value))
    }
}

fun <T, K> NetworkResponse<ApiResponse<T>>.mapPagedDataDomain(block: (T?) -> K): ResourceResponse<PagedData<K>> {
    return when (this) {
        is NetworkResponse.Fail -> ResourceResponse.Fail(t)
        is NetworkResponse.Error -> ResourceResponse.Error(statusCode, errors)
        is NetworkResponse.ValidationError -> ResourceResponse.ErrorValidation(
            errors.map(::toValidation)
        )

        is NetworkResponse.Success -> ResourceResponse.Success(
            data = PagedData(
                data = block(data.value),
                pagedInfo = data.pagedInfo!!.toPageInfo()
            )
        )
    }
}

private fun PagedInfoDto.toPageInfo(): PagedInfo {
    return PagedInfo(
        pageNumber = pageNumber,
        pageSize = pageSize,
        totalPages = totalPages,
        totalRecords = totalRecords
    )
}

private fun <T> ResourceResponse<T>.toFlow(): ResourceResponse<Flow<T>> {
    return when (this) {
        is ResourceResponse.Error -> ResourceResponse.Error(statusCode, errors)
        is ResourceResponse.ErrorValidation -> ResourceResponse.ErrorValidation(
            errors
        )

        is ResourceResponse.Fail -> ResourceResponse.Fail(t)
        is ResourceResponse.Success -> ResourceResponse.Success(data = flow { data })
    }
}

private fun toValidation(dto: ValidationErrorDto): ValidationError {
    return ValidationError(
        identifier = dto.identifier,
        errorMessage = dto.errorMessage,
        severity = dto.severity
    )
}
