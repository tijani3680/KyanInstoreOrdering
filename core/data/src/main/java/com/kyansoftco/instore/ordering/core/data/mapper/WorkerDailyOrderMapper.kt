package com.kyansoftco.instore.ordering.core.data.mapper

import com.kyansoftco.instore.ordering.core.model.CustomOrderStepType
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.Gender
import com.kyansoftco.instore.ordering.core.model.WorkerDailyOrder
import com.kyansoftco.instore.ordering.core.network.model.WorkerDailyOrderResponseDto

internal fun WorkerDailyOrderResponseDto.asExternalModel(): WorkerDailyOrder = WorkerDailyOrder(
    orderId = orderId,
    orderDate = orderDate,
    customerInfo = CustomerInfo(
        customerId = customerId,
        firstName = customerFirstName,
        lastName = customerLastName,
        phoneNumber = "",
        nationalId = "",
        gender = Gender.MALE,
    ),
    workerId = workerId,
    lastWorkerChangeDateTime = lastWorkerChangeDateTime,
    customOrderStepType = CustomOrderStepType.fromValue(stepType),
    extendedAmount = extendedAmount,
    taxAmount = taxAmount,
    chargeAmount = chargeAmount,
    totalPrice = totalAmount,
)
