package com.kyansoftco.instore.ordering.core.data.repository

import com.kyansoftco.instore.ordering.core.common.network.IoDispatcher
import com.kyansoftco.instore.ordering.core.data.exception.mapToAppException
import com.kyansoftco.instore.ordering.core.data.mapper.asCartLineItem
import com.kyansoftco.instore.ordering.core.data.mapper.asEntity
import com.kyansoftco.instore.ordering.core.data.mapper.asShoppingCart
import com.kyansoftco.instore.ordering.core.data.util.CartSyncMerger
import com.kyansoftco.instore.ordering.core.database.dao.CartDao
import com.kyansoftco.instore.ordering.core.database.entity.CartItemEntity
import com.kyansoftco.instore.ordering.core.database.util.DatabaseTransactionRunner
import com.kyansoftco.instore.ordering.core.domain.api.OrderCartRepository
import com.kyansoftco.instore.ordering.core.domain.api.UserDataRepository
import com.kyansoftco.instore.ordering.core.model.CustomOrderStepType
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.OrderHistoryModel
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.model.UserSession
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import com.kyansoftco.instore.ordering.core.model.cart.ShoppingCart
import com.kyansoftco.instore.ordering.core.network.CoreNetworkDataSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

internal class DefaultOrderCartRepository @Inject constructor(
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val userDataRepository: UserDataRepository,
    private val transactionRunner: DatabaseTransactionRunner,
    private val cartDao: CartDao,
    private val coreNetworkDataSource: CoreNetworkDataSource,
) : OrderCartRepository {

    override suspend fun getProfileOrderHistory(): Result<List<OrderHistoryModel>> =
        withContext(ioDispatcher) {
            delay(1.seconds)
            Result.success(fakeOrders())
        }

    private fun fakeOrders(): List<OrderHistoryModel> = listOf(
        OrderHistoryModel(
            orderId = "fake-1",
            orderDate = "2026-12-12T13:20:12.5611699+03:30",
            customerInfo = CustomerInfo(
                firstName = "علی",
                lastName = "رضایی",
                nationalId = "6440015915",
                phoneNumber = "",
            ),
            workerId = 1L,
            lastWorkerChangeDateTime = "2026-12-01T13:25:00.0000000+03:30",
            customOrderStepType = CustomOrderStepType.BOOKED,
            extendedAmount = BigDecimal(360000000),
            taxAmount = BigDecimal(35000000),
            chargeAmount = BigDecimal.ZERO,
            totalPrice = BigDecimal(395000000),
        ),
        OrderHistoryModel(
            orderId = "fake-2",
            orderDate = "2026-12-01T18:20:12.5611699+03:30",
            customerInfo = CustomerInfo(
                firstName = "مریم",
                lastName = "احمدی",
                nationalId = "6440015916",
                phoneNumber = "",
            ),
            workerId = 2L,
            lastWorkerChangeDateTime = "2026-12-01T18:22:00.0000000+03:30",
            customOrderStepType = CustomOrderStepType.PAYING,
            extendedAmount = BigDecimal(8000000),
            taxAmount = BigDecimal(500000),
            chargeAmount = BigDecimal.ZERO,
            totalPrice = BigDecimal(8500000),
        ),
        OrderHistoryModel(
            orderId = "fake-3",
            orderDate = "2026-12-01T13:20:12.5611699+03:30",
            customerInfo = CustomerInfo(
                firstName = "مینا",
                lastName = "عبدی",
                nationalId = "6440015917",
                phoneNumber = "",
            ),
            workerId = 1L,
            lastWorkerChangeDateTime = "2026-12-01T14:10:00.0000000+03:30",
            customOrderStepType = CustomOrderStepType.FULFILLED,
            extendedAmount = BigDecimal(86000000000),
            taxAmount = BigDecimal(9000000000),
            chargeAmount = BigDecimal.ZERO,
            totalPrice = BigDecimal(95000000000),
        ),
        OrderHistoryModel(
            orderId = "fake-4",
            orderDate = "2026-12-01T13:20:12.5611699+03:30",
            customerInfo = CustomerInfo(
                firstName = "پژمان",
                lastName = "بازغی",
                nationalId = "6440015918",
                phoneNumber = "",
            ),
            workerId = 3L,
            lastWorkerChangeDateTime = "2026-12-01T13:40:00.0000000+03:30",
            customOrderStepType = CustomOrderStepType.FULFILLED,
            extendedAmount = BigDecimal(710000000),
            taxAmount = BigDecimal(78500000),
            chargeAmount = BigDecimal.ZERO,
            totalPrice = BigDecimal(788500000),
        ),
        OrderHistoryModel(
            orderId = "fake-5",
            orderDate = "2026-12-01T13:20:12.5611699+03:30",
            customerInfo = CustomerInfo(
                firstName = "زیبا",
                lastName = "افشار",
                nationalId = "6440015919",
                phoneNumber = "",
            ),
            workerId = 2L,
            lastWorkerChangeDateTime = "2026-12-01T15:00:00.0000000+03:30",
            customOrderStepType = CustomOrderStepType.FULFILLED,
            extendedAmount = BigDecimal(820000000),
            taxAmount = BigDecimal(80800000),
            chargeAmount = BigDecimal.ZERO,
            totalPrice = BigDecimal(900800000),
        ),
        OrderHistoryModel(
            orderId = "fake-6",
            orderDate = "2026-12-01T13:20:12.5611699+03:30",
            customerInfo = CustomerInfo(
                firstName = "نیما",
                lastName = "افشار",
                nationalId = "6440015923",
                phoneNumber = "",
            ),
            workerId = 1L,
            lastWorkerChangeDateTime = "2026-12-01T13:21:00.0000000+03:30",
            customOrderStepType = CustomOrderStepType.BOOKED,
            extendedAmount = BigDecimal(100000),
            taxAmount = BigDecimal.ZERO,
            chargeAmount = BigDecimal.ZERO,
            totalPrice = BigDecimal(100000),
        ),
    )

    override fun observeShoppingCart(customer: CustomerInfo): Flow<ShoppingCart> =
        cartDao.observeItems(customer.nationalId)
            .map { entities ->
                entities.asShoppingCart()?.copy(customer = customer)
                    ?: ShoppingCart(customer = customer, lineItems = emptyList())
            }
            .flowOn(ioDispatcher)

    override suspend fun getLatestActiveCart(): ShoppingCart? =
        withContext(ioDispatcher) {
            cartDao.getLatestActiveCartItems().asShoppingCart()
        }

    override suspend fun refreshServerOrders(
        customer: CustomerInfo,
        currentOperatorName: String,
    ): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            val userSession = userDataRepository.getUserProfile().filterNotNull().first()
            val effectiveOperatorName = currentOperatorName.ifBlank { userSession.username }

            delay(1.seconds)

            // TODO: جایگزین کردن با فراخوانی واقعی سرور بر اساس customer.nationalId
            val remoteOrders = fakeServerOrderLines(
                customerId = customer.customerId,
                currentOperatorName = effectiveOperatorName,
                userSession = userSession,
            )

            val serverEntities: List<CartItemEntity> = remoteOrders.map { remoteLine ->
                val editable = remoteLine.sellerName == effectiveOperatorName
                val lineItem = CartLineItem(
                    itemId = remoteLine.itemId,
                    barcode = remoteLine.barcode,
                    itemName = remoteLine.itemName,
                    imageUrl = remoteLine.imageUrl,
                    consumerPrice = remoteLine.consumerPrice,
                    permanentPrice = remoteLine.permanentPrice,
                    onSalePrice = remoteLine.onSalePrice,
                    onSalePriceEndDate = remoteLine.onSalePriceEndDate,
                    shouldShowPrice = remoteLine.quantity > BigDecimal.ZERO,
                    quantity = remoteLine.quantity,
                    isEditable = editable,
                    source = CartItemSource.SERVER,
                    orderItemId = remoteLine.orderItemId,
                    sellerName = remoteLine.sellerName,
                    serverUpdatedAt = remoteLine.updatedAtMillis,
                    localUpdatedAt = null,
                )
                lineItem.asEntity(
                    customer = customer,
                    initialServerQuantity = remoteLine.quantity,
                    displayOrderTime = remoteLine.updatedAtMillis ?: 0L,
                )
            }

            transactionRunner {
                val plan = CartSyncMerger.merge(
                    existing = cartDao.getItems(customer.nationalId),
                    incoming = serverEntities,
                )
                plan.deletions.forEach { stale ->
                    cartDao.deleteItem(stale.customerNationalId, stale.itemId, stale.lineKey)
                }
                if (plan.upserts.isNotEmpty()) {
                    cartDao.upsertAll(plan.upserts)
                }
            }
        }.mapToAppException()
    }

    private fun fakeServerOrderLines(
        customerId: Long?,
        currentOperatorName: String,
        userSession: UserSession,
    ): List<FakeServerOrderLine> {
        val otherVendorOne = if (userSession.operatorId == 2) "سارا کاظمی" else "امیرحسین مرادی"
        val otherVendorTwo = "حسین کریمی"
        val baseTime = 1_764_580_000_000L

        return when (customerId) {
            4400193994756 -> listOf(
                FakeServerOrderLine(
                    orderItemId = 1001L,
                    itemId = 101L,
                    barcode = "6260123400101",
                    itemName = "کفش ورزشی پیاده‌روی مدل آرتا",
                    imageUrl = null,
                    consumerPrice = BigDecimal(145000000),
                    permanentPrice = BigDecimal(135000000),
                    onSalePrice = BigDecimal(115000000),
                    onSalePriceEndDate = "2026-12-31",
                    quantity = BigDecimal(2),
                    sellerName = currentOperatorName,
                    updatedAtMillis = baseTime + 1_000L,
                ),
                FakeServerOrderLine(
                    orderItemId = 1002L,
                    itemId = 102L,
                    barcode = "6260123400102",
                    itemName = "کوله پشتی روزمره ضدآب",
                    imageUrl = null,
                    consumerPrice = BigDecimal(85000000),
                    permanentPrice = BigDecimal(82500000),
                    onSalePrice = null,
                    onSalePriceEndDate = null,
                    quantity = BigDecimal(1),
                    sellerName = currentOperatorName,
                    updatedAtMillis = baseTime + 2_000L,
                ),
                FakeServerOrderLine(
                    orderItemId = 1003L,
                    itemId = 103L,
                    barcode = "6260123400103",
                    itemName = "هودی بافت ضخیم تک‌رنگ",
                    imageUrl = null,
                    consumerPrice = BigDecimal(9500000),
                    permanentPrice = BigDecimal(8500000),
                    onSalePrice = BigDecimal(7500000),
                    onSalePriceEndDate = "2026-12-20",
                    quantity = BigDecimal(1),
                    sellerName = otherVendorOne,
                    updatedAtMillis = baseTime + 3_000L,
                ),
                FakeServerOrderLine(
                    orderItemId = 1004L,
                    itemId = 104L,
                    barcode = "6260123400104",
                    itemName = "کاپشن زمستانی کلاه‌دار",
                    imageUrl = null,
                    consumerPrice = BigDecimal(250000000),
                    permanentPrice = BigDecimal(240000000),
                    onSalePrice = null,
                    onSalePriceEndDate = null,
                    quantity = BigDecimal(1),
                    sellerName = otherVendorTwo,
                    updatedAtMillis = baseTime + 4_000L,
                ),
            )

            else -> listOf(
                FakeServerOrderLine(
                    orderItemId = 2001L,
                    itemId = 201L,
                    barcode = "6260123400201",
                    itemName = "ست ورزشی باشگاهی مردانه",
                    imageUrl = null,
                    consumerPrice = BigDecimal(48000000),
                    permanentPrice = BigDecimal(45000000),
                    onSalePrice = BigDecimal(39000000),
                    onSalePriceEndDate = "2026-12-30",
                    quantity = BigDecimal(1),
                    sellerName = currentOperatorName,
                    updatedAtMillis = baseTime + 1_000L,
                ),
                FakeServerOrderLine(
                    orderItemId = 2002L,
                    itemId = 202L,
                    barcode = "6260123400202",
                    itemName = "قمقمه استیل ۶۰۰ میلی‌لیتری",
                    imageUrl = null,
                    consumerPrice = BigDecimal(18000000),
                    permanentPrice = BigDecimal(16500000),
                    onSalePrice = null,
                    onSalePriceEndDate = null,
                    quantity = BigDecimal(2),
                    sellerName = otherVendorOne,
                    updatedAtMillis = baseTime + 2_000L,
                ),
                FakeServerOrderLine(
                    orderItemId = 2003L,
                    itemId = 203L,
                    barcode = "6260123400203",
                    itemName = "جوراب ساق‌بلند ورزشی",
                    imageUrl = null,
                    consumerPrice = BigDecimal(4500000),
                    permanentPrice = BigDecimal(4000000),
                    onSalePrice = null,
                    onSalePriceEndDate = null,
                    quantity = BigDecimal(1),
                    sellerName = otherVendorTwo,
                    updatedAtMillis = baseTime + 3_000L,
                ),
            )
        }
    }

    override suspend fun addScannedProduct(
        customer: CustomerInfo,
        product: ProductModel,
        operatorName: String,
    ): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            val now = System.currentTimeMillis()
            val line = product.asCartLineItem(
                quantity = BigDecimal.ONE,
                isEditable = true,
                source = CartItemSource.LOCAL,
                sellerName = operatorName,
                localUpdatedAt = now,
            )
            transactionRunner {
                cartDao.addOrIncrementEditableItem(
                    newItem = line.asEntity(
                        customer = customer,
                        initialServerQuantity = null,
                        displayOrderTime = now,
                    ),
                    now = now,
                )
            }
        }.mapToAppException()
    }

    override suspend fun setItemQuantity(
        customer: CustomerInfo,
        itemId: Long,
        quantity: BigDecimal,
    ): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            val now = System.currentTimeMillis()
            transactionRunner {
                cartDao.setEditableQuantity(
                    customerNationalId = customer.nationalId,
                    itemId = itemId,
                    quantity = quantity,
                    now = now,
                )
            }
        }.mapToAppException()
    }

    override suspend fun deleteItem(customer: CustomerInfo, itemId: Long): Result<Unit> =
        withContext(ioDispatcher) {
            runCatching {
                val now = System.currentTimeMillis()
                transactionRunner {
                    cartDao.deleteEditableItem(
                        customerNationalId = customer.nationalId,
                        itemId = itemId,
                        now = now,
                    )
                }
            }.mapToAppException()
        }

    override suspend fun resetLocalChanges(nationalId: String): Result<Unit> =
        withContext(ioDispatcher) {
            runCatching {
                transactionRunner {
                    cartDao.resetLocalChanges(customerNationalId = nationalId)
                }
            }.mapToAppException()
        }

    override suspend fun submitCart(cart: ShoppingCart): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            if (!cart.hasLocalChanges) return@runCatching

            if (cart.hasExistingServerOrder) {
                // TODO: فراخوانی API ویرایش / به‌روزرسانی سفارش موجود در سرور
            } else {
                // TODO: فراخوانی API ثبت سفارش جدید در سرور
            }
        }.mapToAppException()
    }

    override suspend fun clearCart(nationalId: String): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            transactionRunner {
                cartDao.clearCustomerCart(customerNationalId = nationalId)
            }
        }.mapToAppException()
    }
}

private data class FakeServerOrderLine(
    val orderItemId: Long?,
    val itemId: Long,
    val barcode: String,
    val itemName: String,
    val imageUrl: String?,
    val consumerPrice: BigDecimal,
    val permanentPrice: BigDecimal,
    val onSalePrice: BigDecimal?,
    val onSalePriceEndDate: String?,
    val quantity: BigDecimal,
    val sellerName: String,
    val updatedAtMillis: Long?,
)
