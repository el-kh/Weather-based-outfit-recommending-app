package com.spm.weatherapp.network

import com.spm.weatherapp.api.response.PagedInfoDto
import com.spm.weatherapp.api.response.ValidationErrorDto
import kotlinx.serialization.Serializable

@Serializable
class ApiResponse<T>(
    val value: T? = null,
    val isSuccess: Boolean = true,
//    val status: Int,
    val errors: List<String> = emptyList(),
    val validationErrors: List<ValidationErrorDto>? = null,
    val pagedInfo: PagedInfoDto? = null
)