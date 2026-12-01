package com.kyansoftco.instore.ordering.core.data.repository

import com.kyansoftco.instore.ordering.core.common.network.IoDispatcher
import com.kyansoftco.instore.ordering.core.data.exception.mapToAppException
import com.kyansoftco.instore.ordering.core.data.mapper.asExternalModel
import com.kyansoftco.instore.ordering.core.domain.api.ProductRepository
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.network.CoreNetworkDataSource
import com.kyansoftco.instore.ordering.core.network.model.ItemByBarcodeRequestDto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal class DefaultProductRepository @Inject constructor(
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val coreNetworkDataSource: CoreNetworkDataSource,
) : ProductRepository {

    override suspend fun getProductByBarcode(barcode: String): Result<ProductModel> {
        val normalizedBarcode = barcode.trim()
        if (normalizedBarcode.isEmpty()) {
            return Result.failure<ProductModel>(IllegalArgumentException("Barcode must not be blank"))
                .mapToAppException()
        }

        return withContext(ioDispatcher) {
            coreNetworkDataSource.getItemByBarcode(ItemByBarcodeRequestDto(barcode = normalizedBarcode))
                .map { it.asExternalModel() }
                .mapToAppException()
        }
    }
}
