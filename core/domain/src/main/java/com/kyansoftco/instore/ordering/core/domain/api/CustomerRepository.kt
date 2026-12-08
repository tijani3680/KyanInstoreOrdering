package com.kyansoftco.instore.ordering.core.domain.api

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.LoginCredentials
import com.kyansoftco.instore.ordering.core.model.SearchCustomerModel
import com.kyansoftco.instore.ordering.core.model.UserSession

interface CustomerRepository {
    suspend fun createCustomer(customerInfo: CustomerInfo): Result<Long>
    suspend fun searchCustomer(searchCustomerModel: SearchCustomerModel): Result<List<CustomerInfo>>
}
