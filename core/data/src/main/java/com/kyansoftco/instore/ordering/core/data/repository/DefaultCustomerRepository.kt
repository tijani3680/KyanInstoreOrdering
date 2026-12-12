package com.kyansoftco.instore.ordering.core.data.repository

import com.kyansoftco.instore.ordering.core.common.network.IoDispatcher
import com.kyansoftco.instore.ordering.core.data.exception.mapToAppException
import com.kyansoftco.instore.ordering.core.data.mapper.asExternalModel
import com.kyansoftco.instore.ordering.core.data.mapper.asNetworkDto
import com.kyansoftco.instore.ordering.core.domain.api.CustomerRepository
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.SearchCustomerModel
import com.kyansoftco.instore.ordering.core.network.CoreNetworkDataSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal class DefaultCustomerRepository @Inject constructor(
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val coreNetworkDataSource: CoreNetworkDataSource,
) : CustomerRepository {

    override suspend fun createCustomer(customerInfo: CustomerInfo): Result<Long> =
        withContext(ioDispatcher) {
            coreNetworkDataSource.createCustomer(customerInfo.asNetworkDto()).map { it.customerId }
                .mapToAppException()
        }

    override suspend fun searchCustomer(searchCustomerModel: SearchCustomerModel): Result<List<CustomerInfo>> =
        withContext(ioDispatcher) {
            coreNetworkDataSource.searchCustomer(searchCustomerModel.asNetworkDto())
                .map { customers ->
                    customers.map { it.asExternalModel() }
                }.mapToAppException()
        }
}
