package com.kyansoftco.instore.ordering.core.network.model

import android.annotation.SuppressLint
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class SearchCustomerRequestDto(
    @SerialName("searchText") val searchText: String,
    @SerialName("searchTextType") val searchTextType: Int,
    @SerialName("pagination") val paginationDto: PaginationDto = PaginationDto(),
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class PaginationDto(
    @SerialName("pageNumber") val pageNumber: Int = 1,
    @SerialName("pageSize") val pageSize: Int = 10,
)
