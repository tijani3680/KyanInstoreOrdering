package com.kyansoftco.instore.ordering.core.data.mapper

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.SearchCustomerModel
import com.kyansoftco.instore.ordering.core.network.model.SearchCustomerRequestDto
import com.kyansoftco.instore.ordering.core.network.model.SearchCustomerResponseDto

internal fun SearchCustomerModel.asNetworkDto(): SearchCustomerRequestDto =
    SearchCustomerRequestDto(
        searchText = searchText,
        searchTextType = searchType.value,
    )

internal fun SearchCustomerResponseDto.asExternalModel(): CustomerInfo = CustomerInfo(
    customerId = customerId,
    firstName = firstName,
    lastName = lastName,
    phoneNumber = phoneNumber,
    nationalId = nationalSecurityCode,
)
