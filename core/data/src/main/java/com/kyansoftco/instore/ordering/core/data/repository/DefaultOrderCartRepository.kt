package com.kyansoftco.instore.ordering.core.data.repository

import com.kyansoftco.instore.ordering.core.common.network.IoDispatcher
import com.kyansoftco.instore.ordering.core.data.exception.mapToAppException
import com.kyansoftco.instore.ordering.core.data.exception.toMappedAppException
import com.kyansoftco.instore.ordering.core.data.mapper.asCartItemEntities
import com.kyansoftco.instore.ordering.core.data.mapper.asCartLineItem
import com.kyansoftco.instore.ordering.core.data.mapper.asEntity
import com.kyansoftco.instore.ordering.core.data.mapper.asExternalModel
import com.kyansoftco.instore.ordering.core.data.mapper.asNetworkDto
import com.kyansoftco.instore.ordering.core.data.mapper.asShoppingCart
import com.kyansoftco.instore.ordering.core.data.util.CartSyncMerger
import com.kyansoftco.instore.ordering.core.database.dao.CartDao
import com.kyansoftco.instore.ordering.core.database.entity.CartItemEntity
import com.kyansoftco.instore.ordering.core.database.util.DatabaseTransactionRunner
import com.kyansoftco.instore.ordering.core.datastore.PreferencesDataSource
import com.kyansoftco.instore.ordering.core.domain.api.OrderCartRepository
import com.kyansoftco.instore.ordering.core.domain.api.UserDataRepository
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.OrderDetails
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.model.UserSession
import com.kyansoftco.instore.ordering.core.model.WorkerDailyOrder
import com.kyansoftco.instore.ordering.core.model.cart.CartCheckoutPlan
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import com.kyansoftco.instore.ordering.core.model.cart.ShoppingCart
import com.kyansoftco.instore.ordering.core.model.cart.asCheckoutPlan
import com.kyansoftco.instore.ordering.core.model.exception.AppException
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

    override suspend fun getWorkerDailyOrders(): Result<List<WorkerDailyOrder>> =
        withContext(ioDispatcher) {
            coreNetworkDataSource.getWorkerDailyOrders()
                .map { orders -> orders.map { it.asExternalModel() } }.mapToAppException()
        }

    override suspend fun getWorkerOrderDetails(orderId: String): Result<OrderDetails> =
        withContext(ioDispatcher) {
            val userSession = userDataRepository.getUserProfile().filterNotNull().first()
            val currentWorkerId = userSession.workerId
            coreNetworkDataSource.getWorkerOrderDetails(orderId)
                .map { it.asExternalModel(currentWorkerId) }.mapToAppException()
        }

    override suspend fun syncCartWithServerOrder(orderId: String?, customer: CustomerInfo): Result<Unit> =
        withContext(ioDispatcher) {
            runCatching {
                val userSession = userDataRepository.getUserProfile().filterNotNull().first()
                val currentWorkerName = userSession.workerFullName
                val currentWorkerId = userSession.workerId
                val nowMillis = System.currentTimeMillis()

                val orderResult = if (orderId != null) {
                    coreNetworkDataSource.getWorkerOrderForEdit(orderId)
                } else {
                    coreNetworkDataSource.getCustomerLastBookedOrder(customer.customerId)
                }

                val serverEntities: List<CartItemEntity> = orderResult.fold(
                    onSuccess = { response ->
                        response.asCartItemEntities(
                            customer = customer,
                            currentWorkerId = currentWorkerId,
                            currentWorkerName = currentWorkerName,
                            fallbackServerTimeMillis = nowMillis,
                        )
                    },
                    onFailure = { throwable ->
                        val mapped = throwable.toMappedAppException()
                        if (mapped is AppException.NoBookedOrderFoundForCustomer) {
                            emptyList()
                        } else {
                            throw mapped
                        }
                    },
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
