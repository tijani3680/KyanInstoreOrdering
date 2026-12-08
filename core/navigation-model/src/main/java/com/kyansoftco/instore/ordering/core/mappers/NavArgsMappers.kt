package com.kyansoftco.instore.ordering.core.mappers

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.CustomerInfoArgs

fun CustomerInfo.asNavArgs(): CustomerInfoArgs = CustomerInfoArgs(
    customerId = customerId,
    gender = gender,
    firstName = firstName,
    lastName = lastName,
    phoneNumber = phoneNumber,
    nationalId = nationalId,
)

fun CustomerInfoArgs.asExternalModel(): CustomerInfo = CustomerInfo(
    customerId = customerId,
    gender = gender,
    firstName = firstName,
    lastName = lastName,
    phoneNumber = phoneNumber,
    nationalId = nationalId,
)
