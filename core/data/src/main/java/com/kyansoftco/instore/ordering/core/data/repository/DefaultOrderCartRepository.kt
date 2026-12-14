package com.kyansoftco.instore.ordering.core.data.repository

import com.kyansoftco.instore.ordering.core.common.network.IoDispatcher
import com.kyansoftco.instore.ordering.core.data.exception.mapToAppException
import com.kyansoftco.instore.ordering.core.data.mapper.asCartItemEntities
import com.kyansoftco.instore.ordering.core.data.mapper.asCartLineItem
import com.kyansoftco.instore.ordering.core.data.mapper.asEntity
import com.kyansoftco.instore.ordering.core.data.mapper.asNetworkDto
import com.kyansoftco.instore.ordering.core.data.mapper.asShoppingCart
import com.kyansoftco.instore.ordering.core.data.util.CartSyncMerger
import com.kyansoftco.instore.ordering.core.database.dao.CartDao
import com.kyansoftco.instore.ordering.core.database.entity.CartItemEntity
import com.kyansoftco.instore.ordering.core.database.util.DatabaseTransactionRunner
import com.kyansoftco.instore.ordering.core.datastore.PreferencesDataSource
import com.kyansoftco.instore.ordering.core.domain.api.OrderCartRepository
import com.kyansoftco.instore.ordering.core.domain.api.UserDataRepository
import com.kyansoftco.instore.ordering.core.model.CustomOrderStepType
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.OrderHistoryModel
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.model.UserSession
import com.kyansoftco.instore.ordering.core.model.cart.CartCheckoutPlan
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import com.kyansoftco.instore.ordering.core.model.cart.ShoppingCart
import com.kyansoftco.instore.ordering.core.model.cart.asCheckoutPlan
import com.kyansoftco.instore.ordering.core.network.CoreNetworkDataSource
import com.kyansoftco.instore.ordering.core.network.model.BookDetailDto
import com.kyansoftco.instore.ordering.core.network.model.BookedOrderItemDto
import com.kyansoftco.instore.ordering.core.network.model.BookedOrderResponseDto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.time.Instant
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

internal class DefaultOrderCartRepository @Inject constructor(
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val userDataRepository: UserDataRepository,
    private val transactionRunner: DatabaseTransactionRunner,
    private val cartDao: CartDao,
    private val coreNetworkDataSource: CoreNetworkDataSource,
    private val preferencesDataSource: PreferencesDataSource,

) : OrderCartRepository {

    override suspend fun getProfileOrderHistory(): Result<List<OrderHistoryModel>> =
        withContext(ioDispatcher) {
//            coreNetworkDataSource.getOrderHistory()
//                .map { orders -> orders.map { it.asExternalModel() } }.mapToAppException()
            delay(1.seconds)
            Result.success(fakeOrders())
        }

    private fun fakeOrders(): List<OrderHistoryModel> = listOf(
        OrderHistoryModel(
            orderId = "fake-1",
            orderDate = "2026-12-12T13:20:12.5611699+03:30",
            customerInfo = CustomerInfo(
                customerId = 10L,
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
                customerId = 20L,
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
                customerId = 30L,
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
                customerId = 40L,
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
                customerId = 50L,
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
                customerId = 60L,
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

    override fun observeShoppingCart(customer: CustomerInfo): Flow<ShoppingCart> = combine(
        cartDao.observeItems(customer.customerId),
        preferencesDataSource.userData,
    ) { entities, userData ->
        entities.asShoppingCart(userData.taxCalculationMethod)?.copy(customer = customer)
            ?: ShoppingCart(customer = customer, lineItems = emptyList())
    }.flowOn(ioDispatcher)

    override suspend fun getLatestActiveCart(): ShoppingCart? =
        withContext(ioDispatcher) {
            val taxCalculationMethod = preferencesDataSource.userData.first().taxCalculationMethod
            cartDao.getLatestActiveCartItems().asShoppingCart(taxCalculationMethod)
        }

    override suspend fun hasActiveCart(): Boolean = withContext(ioDispatcher) {
        cartDao.hasActiveCart()
    }

    override suspend fun refreshServerOrders(customer: CustomerInfo): Result<Unit> =
        withContext(ioDispatcher) {
            runCatching {
                val userSession = userDataRepository.getUserProfile().filterNotNull().first()
                val currentWorkerName = userSession.workerFullName
                val currentWorkerId = userSession.workerId
                val nowMillis = System.currentTimeMillis()

                delay(1.seconds)

                // TODO: جایگزین کردن با فراخوانی واقعی سرور:
//                val serverEntities2: List<CartItemEntity> = coreNetworkDataSource
//                    .getCustomerLastBookedOrder(customer.customerId)
//                    .fold(
//                        onSuccess = { response ->
//                            response.asCartItemEntities(
//                                customer = customer,
//                                currentWorkerId = currentWorkerId,
//                                currentWorkerName = currentWorkerName,
//                                fallbackServerTimeMillis = nowMillis,
//                            )
//                        },
//                        onFailure = { throwable ->
//                            val mapped = throwable.toMappedAppException()
//                            if (mapped is AppException.NoBookedOrderFoundForCustomer) {
//                                emptyList()
//                            } else {
//                                throw mapped
//                            }
//                        },
//                    )

                val response: BookedOrderResponseDto = fakeBookedOrderResponse(
                    customer = customer,
                    currentWorkerId = currentWorkerId,
                    currentWorkerName = currentWorkerName,
                    userSession = userSession,
                    nowMillis = nowMillis,
                )

                val serverEntities: List<CartItemEntity> = response.asCartItemEntities(
                    customer = customer,
                    currentWorkerId = currentWorkerId,
                    currentWorkerName = currentWorkerName,
                    fallbackServerTimeMillis = nowMillis,
                )

                transactionRunner {
                    val plan = CartSyncMerger.merge(
                        existing = cartDao.getItems(customer.customerId),
                        incoming = serverEntities,
                    )
                    plan.deletions.forEach { stale ->
                        cartDao.deleteItem(stale.customerId, stale.itemId, stale.lineKey)
                    }
                    if (plan.upserts.isNotEmpty()) {
                        cartDao.upsertAll(plan.upserts)
                    }
                }
            }.mapToAppException()
        }

    private fun fakeBookedOrderResponse(
        customer: CustomerInfo,
        currentWorkerId: Long,
        currentWorkerName: String,
        userSession: UserSession,
        nowMillis: Long,
    ): BookedOrderResponseDto {
        val otherWorkerOneId = if (userSession.operatorId == 2) 1L else 2L
        val otherVendorOne = if (userSession.operatorId == 2) "سارا کاظمی" else "امیرحسین مرادی"
        val otherWorkerTwoId = 3L
        val otherVendorTwo = "حسین کریمی"
        val isoTimestamp = Instant.ofEpochMilli(nowMillis).toString()

//        val items = when (customer.customerId) {
//            4400193994756L -> listOf(
//                BookedOrderItemDto(
//                    itemId = 101L,
//                    itemName = "کفش ورزشی پیاده‌روی مدل آرتا",
//                    itemBarcode = "6260123400101",
//                    grossAmount = BigDecimal(135000000),
//                    extendedAmount = BigDecimal(270000000),
//                    quantity = BigDecimal(2),
//                    unitAmount = BigDecimal(115000000),
//                    workerId = currentWorkerId,
//                ),
//                BookedOrderItemDto(
//                    itemId = 102L,
//                    itemName = "کوله پشتی روزمره ضدآب",
//                    itemBarcode = "6260123400102",
//                    grossAmount = BigDecimal(82500000),
//                    extendedAmount = BigDecimal(82500000),
//                    quantity = BigDecimal(1),
//                    unitAmount = BigDecimal(82500000),
//                    workerId = currentWorkerId,
//                ),
//                BookedOrderItemDto(
//                    itemId = 103L,
//                    itemName = "هودی بافت ضخیم تک‌رنگ",
//                    itemBarcode = "6260123400103",
//                    grossAmount = BigDecimal(8500000),
//                    extendedAmount = BigDecimal(8500000),
//                    quantity = BigDecimal(1),
//                    unitAmount = BigDecimal(7500000),
//                    workerId = otherWorkerOneId,
//                ),
//                BookedOrderItemDto(
//                    itemId = 104L,
//                    itemName = "کاپشن زمستانی کلاه‌دار",
//                    itemBarcode = "6260123400104",
//                    grossAmount = BigDecimal(240000000),
//                    extendedAmount = BigDecimal(240000000),
//                    quantity = BigDecimal(1),
//                    unitAmount = BigDecimal(240000000),
//                    workerId = otherWorkerTwoId,
//                ),
//            )
//
//            else -> listOf(
//                BookedOrderItemDto(
//                    itemId = 201L,
//                    itemName = "ست ورزشی باشگاهی مردانه",
//                    itemBarcode = "6260123400201",
//                    grossAmount = BigDecimal(45000000),
//                    extendedAmount = BigDecimal(45000000),
//                    quantity = BigDecimal(1),
//                    unitAmount = BigDecimal(39000000),
//                    workerId = currentWorkerId,
//                ),
//                BookedOrderItemDto(
//                    itemId = 202L,
//                    itemName = "قمقمه استیل ۶۰۰ میلی‌لیتری",
//                    itemBarcode = "6260123400202",
//                    grossAmount = BigDecimal(16500000),
//                    extendedAmount = BigDecimal(33000000),
//                    quantity = BigDecimal(2),
//                    unitAmount = BigDecimal(16500000),
//                    workerId = otherWorkerOneId,
//                ),
//                BookedOrderItemDto(
//                    itemId = 203L,
//                    itemName = "جوراب ساق‌بلند ورزشی",
//                    itemBarcode = "6260123400203",
//                    grossAmount = BigDecimal(4000000),
//                    extendedAmount = BigDecimal(4000000),
//                    quantity = BigDecimal(1),
//                    unitAmount = BigDecimal(4000000),
//                    workerId = otherWorkerTwoId,
//                ),
//            )
//        }

        val items = emptyList<BookedOrderItemDto>()

        val sellerLabel = when {
            items.any { it.workerId == currentWorkerId } -> currentWorkerName
            items.any { it.workerId == otherWorkerOneId } -> otherVendorOne
            else -> otherVendorTwo
        }

        return BookedOrderResponseDto(
            orderId = "booked-${customer.customerId}",
            customerId = customer.customerId,
            customerName = "${customer.firstName} ${customer.lastName}".trim(),
            bookDetail = BookDetailDto(
                bookOperatorId = currentWorkerId,
                bookOperatorDisplayName = sellerLabel,
                bookDateTime = isoTimestamp,
            ),
            orderDate = isoTimestamp,
            items = items,
        )
    }

    override suspend fun addScannedProduct(
        customer: CustomerInfo,
        product: ProductModel,
    ): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            val userSession = userDataRepository.getUserProfile().filterNotNull().first()
            val currentWorkerName = userSession.workerFullName
            val currentWorkerId = userSession.workerId
            val now = System.currentTimeMillis()
            val line = product.asCartLineItem(
                quantity = BigDecimal.ONE,
                isEditable = true,
                source = CartItemSource.LOCAL,
                workerId = currentWorkerId,
                workerName = currentWorkerName,
                localUpdatedAt = now,
            )
            transactionRunner {
                cartDao.addOrIncrementEditableItem(
                    newItem = line.asEntity(
                        customer = customer,
                        initialServerQuantity = null,
                    ),
                    now = now,
                )
            }
        }.mapToAppException()
    }

    override suspend fun deleteItem(
        customer: CustomerInfo,
        itemId: Long,
    ): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            val now = System.currentTimeMillis()
            transactionRunner {
                cartDao.deleteEditableItem(
                    customerId = customer.customerId,
                    itemId = itemId,
                    now = now,
                )
            }
        }.mapToAppException()
    }

    override suspend fun restoreItem(
        customer: CustomerInfo,
        itemId: Long,
    ): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            val now = System.currentTimeMillis()
            transactionRunner {
                cartDao.restoreDeletedItem(
                    customerId = customer.customerId,
                    itemId = itemId,
                    now = now,
                )
            }
        }.mapToAppException()
    }

    override suspend fun resetLocalChanges(customerId: Long): Result<Unit> =
        withContext(ioDispatcher) {
            runCatching {
                transactionRunner {
                    cartDao.resetLocalChanges(customerId = customerId)
                }
            }.mapToAppException()
        }

    override suspend fun adjustItemQuantity(
        customer: CustomerInfo,
        itemId: Long,
        delta: BigDecimal,
    ): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            val now = System.currentTimeMillis()
            transactionRunner {
                cartDao.adjustEditableQuantity(
                    customerId = customer.customerId,
                    itemId = itemId,
                    delta = delta,
                    now = now,
                )
            }
        }.mapToAppException()
    }

    override suspend fun clearCart(customerId: Long): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            transactionRunner {
                cartDao.clearCustomerCart(customerId = customerId)
            }
        }.mapToAppException()
    }

    override suspend fun submitOrder(shoppingCart: ShoppingCart): Result<String> =
        withContext(ioDispatcher) {
            runCatching {
                val checkoutPlan = shoppingCart.asCheckoutPlan()
                    ?: error("No local cart changes to submit")

                val customerId = shoppingCart.customer?.customerId
                    ?: error("Missing customerId for order submission")

                val orderNumber = when (checkoutPlan) {
                    is CartCheckoutPlan.CreateOrder -> {
                        val request = shoppingCart.asNetworkDto(plan = checkoutPlan)
                        // TODO: فراخوانی واقعی API ساخت سفارش و دریافت شماره/شناسه سفارش:
//                        val request = shoppingCart.asNetworkDto(plan = checkoutPlan)
//                        val result = coreNetworkDataSource.submitOrder(request).getOrThrow()
//                        result.orderId
                        request.externalCode
                    }

                    is CartCheckoutPlan.UpdateOrder -> {
                        // TODO: فراخوانی واقعی API ویرایش/لغو سفارش و دریافت شماره سفارش
                        TODO("UpdateOrder API call")
                    }
                }

                // فقط پس از موفقیت کامل ثبت در سرور، سبد مشتری در دیتابیس محلی پاک می‌شود
                cartDao.clearCustomerCart(customerId)

                orderNumber
            }.mapToAppException()
        }
}
