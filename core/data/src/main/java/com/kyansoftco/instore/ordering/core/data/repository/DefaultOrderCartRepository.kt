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
import com.kyansoftco.instore.ordering.core.model.WorkerDailyOrder
import com.kyansoftco.instore.ordering.core.model.cart.CartCheckoutPlan
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import com.kyansoftco.instore.ordering.core.model.cart.ShoppingCart
import com.kyansoftco.instore.ordering.core.model.cart.asCheckoutPlan
import com.kyansoftco.instore.ordering.core.model.exception.AppException
import com.kyansoftco.instore.ordering.core.network.CoreNetworkDataSource
import java.math.BigDecimal
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

/**
 * مثل runCatching ولی CancellationException را دوباره پرتاب می‌کند،
 * تا لغو شدن coroutine (مثلاً بستن صفحه) به‌عنوان خطا بلعیده نشود.
 */
private inline fun <T> runCatchingCancellable(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Throwable) {
    Result.failure(e)
}

internal class DefaultOrderCartRepository @Inject constructor(
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val userDataRepository: UserDataRepository,
    private val transactionRunner: DatabaseTransactionRunner,
    private val cartDao: CartDao,
    private val coreNetworkDataSource: CoreNetworkDataSource,
    private val preferencesDataSource: PreferencesDataSource,
) : OrderCartRepository {

    override suspend fun getWorkerDailyOrders(): Result<List<WorkerDailyOrder>> = withContext(ioDispatcher) {
        coreNetworkDataSource.getWorkerDailyOrders()
            .map { orders -> orders.map { it.asExternalModel() } }
            .mapToAppException()
    }

    override suspend fun getWorkerOrderDetails(orderId: String): Result<OrderDetails> = withContext(ioDispatcher) {
        val userSession = userDataRepository.getUserProfile().filterNotNull().first()
        val currentWorkerId = userSession.workerId
        coreNetworkDataSource.getWorkerOrderDetails(orderId)
            .map { it.asExternalModel(currentWorkerId) }
            .mapToAppException()
    }

    override suspend fun syncCartWithServerOrder(orderId: String?, customer: CustomerInfo): Result<String?> = withContext(ioDispatcher) {
        runCatchingCancellable {
            val userSession = userDataRepository.getUserProfile().filterNotNull().first()
            val currentWorkerName = userSession.workerFullName
            val currentWorkerId = userSession.workerId
            val nowMillis = System.currentTimeMillis()
            var serverOrderId: String? = null

            val orderResult = if (orderId != null) {
                coreNetworkDataSource.getWorkerOrderForEdit(orderId)
            } else {
                coreNetworkDataSource.getCustomerLastBookedOrder(customer.customerId)
            }

            val serverEntities: List<CartItemEntity> = orderResult.fold(
                onSuccess = { response ->
                    serverOrderId = response.orderId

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

            // خواندن سبد فعلی و نوشتن plan در یک تراکنش، تا تغییر همزمان کاربر گم نشود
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
            serverOrderId
        }.mapToAppException()
    }

    override fun observeShoppingCart(customer: CustomerInfo): Flow<ShoppingCart> = combine(
        cartDao.observeItems(customer.customerId),
        preferencesDataSource.userData,
    ) { entities, userData ->
        entities.asShoppingCart(userData.taxCalculationMethod)?.copy(customer = customer)
            ?: ShoppingCart(customer = customer, lineItems = emptyList())
    }.flowOn(ioDispatcher)

    override suspend fun getLatestActiveCart(): ShoppingCart? = withContext(ioDispatcher) {
        val taxCalculationMethod = preferencesDataSource.userData.first().taxCalculationMethod
        cartDao.getLatestActiveCartItems().asShoppingCart(taxCalculationMethod)
    }

    override suspend fun hasActiveCart(): Boolean = withContext(ioDispatcher) {
        cartDao.hasActiveCart()
    }

    override suspend fun addScannedProduct(customer: CustomerInfo, product: ProductModel): Result<Unit> = withContext(ioDispatcher) {
        runCatchingCancellable {
            val userSession = userDataRepository.getUserProfile().filterNotNull().first()
            val now = System.currentTimeMillis()
            val line = product.asCartLineItem(
                quantity = BigDecimal.ONE,
                isEditable = true,
                source = CartItemSource.LOCAL,
                workerId = userSession.workerId,
                workerName = userSession.workerFullName,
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

    override suspend fun deleteItem(customer: CustomerInfo, itemId: Long): Result<Unit> = withContext(ioDispatcher) {
        runCatchingCancellable {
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

    override suspend fun deleteAllItem(customer: CustomerInfo): Result<Unit> = withContext(ioDispatcher) {
        runCatchingCancellable {
            val now = System.currentTimeMillis()
            transactionRunner {
                cartDao.deleteAllEditableItems(
                    customerId = customer.customerId,
                    now = now,
                )
            }
        }.mapToAppException()
    }

    override suspend fun restoreItem(customer: CustomerInfo, itemId: Long): Result<Unit> = withContext(ioDispatcher) {
        runCatchingCancellable {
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

    override suspend fun resetLocalChanges(customerId: Long): Result<Unit> = withContext(ioDispatcher) {
        runCatchingCancellable {
            transactionRunner {
                cartDao.resetLocalChanges(customerId = customerId)
            }
        }.mapToAppException()
    }

    override suspend fun adjustItemQuantity(customer: CustomerInfo, itemId: Long, delta: BigDecimal): Result<Unit> =
        withContext(ioDispatcher) {
            runCatchingCancellable {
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

    override suspend fun clearCustomerCart(customerId: Long): Result<Unit> = withContext(ioDispatcher) {
        runCatchingCancellable {
            transactionRunner {
                cartDao.clearCustomerCart(customerId = customerId)
            }
        }.mapToAppException()
    }

    override suspend fun clearCart() = withContext(ioDispatcher) {
        cartDao.clearCart()
    }

    override suspend fun submitOrder(shoppingCart: ShoppingCart, orderId: String?): Result<String> = withContext(ioDispatcher) {
        runCatchingCancellable {
            val customer = shoppingCart.customer
                ?: error("Missing customer for order submission")

            val cart = loadFreshCart(customer.customerId).copy(customer = customer)

            val hasActiveServerOrder =
                !orderId.isNullOrBlank() || cart.hasPreviousOrder || cart.lineItems.any { it.source == CartItemSource.SERVER }

            val checkoutPlan = cart.asCheckoutPlan(hasActiveServerOrder = hasActiveServerOrder)
                ?: error("No local cart changes to submit")

            val orderNumber = when (checkoutPlan) {
                is CartCheckoutPlan.CreateOrder -> createOrder(cart)

                is CartCheckoutPlan.UpdateOrder ->
                    if (checkoutPlan.isOrderEmptiedOut) {
                        cancelOrder(cart, checkoutPlan, orderId)
                    } else {
                        editOrder(cart, checkoutPlan, orderId)
                    }
            }

            // فقط پس از موفقیت کامل ثبت در سرور، سبد مشتری پاک می‌شود
            transactionRunner {
                cartDao.clearCustomerCart(customer.customerId)
            }

            orderNumber
        }.mapToAppException()
    }

    /** وضعیت تازه از دیتابیس؛ نسخه‌ی پاس‌داده‌شده از UI ممکن است کهنه باشد. */
    private suspend fun loadFreshCart(customerId: Long): ShoppingCart {
        val taxCalculationMethod = preferencesDataSource.userData.first().taxCalculationMethod
        return cartDao.getItems(customerId)
            .asShoppingCart(taxCalculationMethod)
            ?: error("Cart is empty")
    }

    private suspend fun createOrder(cart: ShoppingCart): String =
        coreNetworkDataSource.submitOrder(cart.asNetworkDto()).getOrThrow().orderId

    private suspend fun cancelOrder(cart: ShoppingCart, plan: CartCheckoutPlan.UpdateOrder, orderId: String?): String {
        val serverOrderId = orderId ?: error("Missing or invalid server order id for cancel")
        val stepSequence = cart.lineItems.firstNotNullOfOrNull { it.stepSequence }
            ?: error("Missing stepSequence for cancel")

        val request = plan.asNetworkDto(orderId = serverOrderId, stepSequence = stepSequence)
        coreNetworkDataSource.cancelOrder(request).getOrThrow()
        return serverOrderId
    }

    private suspend fun editOrder(cart: ShoppingCart, plan: CartCheckoutPlan.UpdateOrder, orderId: String?): String {
        val serverOrderId = orderId ?: error("Missing or invalid server order id for edit")
        // rowVersion روی همه‌ی ردیف‌های سروری یکسانه؛ ردیف‌های جدید لوکال مقدار ندارن،
        // پس اولین ردیفی که مقدار داره گرفته می‌شه (نه صرفاً اولین ردیف).
        val rowVersion = cart.lineItems.firstNotNullOfOrNull { it.rowVersion }
            ?: error("Missing row version for edit")

        val request = plan.asNetworkDto(orderId = serverOrderId, rowVersion = rowVersion)
        coreNetworkDataSource.editOrder(request).getOrThrow()
        return serverOrderId
    }
}
