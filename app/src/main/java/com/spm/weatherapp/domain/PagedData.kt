package com.spm.weatherapp.domain

data class PagedData<T>(
    val data: T,
    val pagedInfo: PagedInfo
)
