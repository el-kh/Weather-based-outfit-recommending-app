package com.spm.weatherapp.api.response

import kotlinx.serialization.Serializable

@Serializable
data class PagedInfoDto(
    val pageNumber: Int,
    val pageSize: Int,
    val totalPages: Int,
    val totalRecords: Int
)
