package com.kyansoftco.instore.ordering.core.domain.api

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.SearchCustomerModel

interface CustomerRepository {
    suspend fun createCustomer(customerInfo: CustomerInfo): Result<Long>
    suspend fun searchCustomer(searchCustomerModel: SearchCustomerModel): Result<List<CustomerInfo>>
}
