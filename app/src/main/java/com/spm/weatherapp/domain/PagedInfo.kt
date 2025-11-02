package com.spm.weatherapp.domain

data class PagedInfo(
    val pageNumber: Int,
    val pageSize: Int,
    val totalPages: Int,
    val totalRecords: Int
)
