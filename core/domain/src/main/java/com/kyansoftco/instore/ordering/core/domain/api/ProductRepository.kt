package com.kyansoftco.instore.ordering.core.domain.api

import com.kyansoftco.instore.ordering.core.model.ProductModel

interface ProductRepository {
    suspend fun getProductByBarcode(barcode: String): Result<ProductModel>
}
