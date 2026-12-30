package com.kyansoftco.instore.ordering.feature.cart.impl

import android.annotation.SuppressLint
import androidx.lifecycle.viewModelScope
import com.kyansoftco.instore.ordering.core.domain.api.BarcodeScannerProvider
import com.kyansoftco.instore.ordering.core.domain.api.OrderCartRepository
import com.kyansoftco.instore.ordering.core.domain.api.ProductRepository
import com.kyansoftco.instore.ordering.core.mappers.asNavArgs
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.model.cart.ShoppingCart
import com.kyansoftco.instore.ordering.core.model.exception.AppException
import com.kyansoftco.instore.ordering.core.model.exception.AppException.CustomerCantHaveDuplicateBookedOrders
import com.kyansoftco.instore.ordering.core.model.exception.AppException.RowVersionDoesntMatch
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Unknown
import com.kyansoftco.instore.ordering.core.ui.base.BaseViewModel
import com.kyansoftco.instore.ordering.core.ui.util.toUiText
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.AddScannedProductToCart
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.BackClicked
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.CheckoutClicked
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.DecrementItemQuantity
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.DeleteAllShoppingCart
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.DeleteItem
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.DismissScannedProduct
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.IncrementItemQuantity
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.Init
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.ResetLocalChanges
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.RestoreItem
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.RetryServerSync
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.StopHardwareScannerJob
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.SubmitBarcode
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartEffect.OnBackButtonClicked
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartEffect.OnBarcodeScannedFromHardware
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartEffect.ShowError
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartMutation.ClearScannedProduct
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartMutation.SetCartSyncing
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartMutation.SetCustomerInfo
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartMutation.SetLoading
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartMutation.SetProductScanned
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartMutation.SetServerOrdersSynced
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartMutation.SetShoppingCart
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartMutation.SetSyncError
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartState.ShowOrderCart
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

@HiltViewModel
class OrderCartViewModel @Inject constructor(
    private val barcodeScannerProvider: BarcodeScannerProvider,
    private val productRepository: ProductRepository,
    private val orderCartRepository: OrderCartRepository,
) : BaseViewModel<OrderCartState, OrderCartAction, OrderCartEffect, OrderCartMutation>() {

    /** Checks whether the hardware or device camera is available. */
    val hasCamera: Boolean = barcodeScannerProvider.hasCamera()

    private var scannerJob: Job? = null
    private var cartObserveJob: Job? = null
    private var activeCustomer: CustomerInfo? = null
    private var activeOrderId: String? = null

    override fun initialState(): OrderCartState = ShowOrderCart()

    override fun handleAction(action: OrderCartAction, currentState: OrderCartState): Flow<OrderCartMutation> = flow {
        when (action) {
            is Init -> handleInit(action.orderId, action.customerInfo)

            RetryServerSync -> handleRetryServerSync()

            is SubmitBarcode -> handleBarcodeSubmitted(
                barcode = action.barcode,
                currentState = currentState,
            )

            is AddScannedProductToCart -> handleAddScannedProduct(
                productModel = action.productModel,
                currentState = currentState,
            )

            is IncrementItemQuantity -> handleAdjustQuantity(
                itemId = action.itemId,
                delta = BigDecimal.ONE,
            )

            is DecrementItemQuantity -> handleAdjustQuantity(
                itemId = action.itemId,
                delta = BigDecimal.ONE.negate(),
            )

            is DeleteItem -> handleDeleteItem(action.itemId)

            is RestoreItem -> handleRestoreItem(action.itemId)

            ResetLocalChanges -> handleResetLocalChanges()

            CheckoutClicked -> handleCheckoutClicked(currentState)

            DismissScannedProduct -> changeState(ClearScannedProduct)

            StopHardwareScannerJob -> stopHardwareScannerListening()

            BackClicked -> {
                handleResetLocalChanges()
                emitEffect(OnBackButtonClicked)
            }

            DeleteAllShoppingCart -> handleDeleteAllItem()
        }
    }

    private suspend fun handleInit(orderId: String?, customerInfo: CustomerInfo) {
        activeCustomer = customerInfo
        activeOrderId = orderId
        changeState(SetCustomerInfo(customerInfo))
        syncServerOrders(orderId = orderId, customerInfo = customerInfo)
    }

    private suspend fun handleRetryServerSync() {
        val customer = activeCustomer ?: return
        syncServerOrders(orderId = activeOrderId, customerInfo = customer)
    }

    /**
     * همگام‌سازی سفارش‌ها از سرور.
     * تنها پس از موفقیت، شنونده دیتای لوکال و اسکنر فعال و `hasSyncedServerOrders = true` می‌شوند.
     */
    private suspend fun syncServerOrders(orderId: String?, customerInfo: CustomerInfo) {
        cartObserveJob?.cancel()
        stopHardwareScannerListening()
        changeState(SetSyncError(null))
        changeState(SetServerOrdersSynced(false))

        if (customerInfo.customerId <= 0L) {
            // مشتری بدون شناسه معتبر سفارش قبلی ندارد؛ همگام‌سازی نیاز به فراخوانی سرور ندارد.
            onServerSyncSucceeded(customerInfo)
            return
        }

        changeState(SetCartSyncing(true))
        try {
            orderCartRepository.syncCartWithServerOrder(orderId = orderId, customer = customerInfo)
                .fold(
                    onSuccess = {
                        activeOrderId = it
                        onServerSyncSucceeded(customerInfo)
                    },
                    onFailure = { error ->
                        changeState(SetServerOrdersSynced(false))
                        changeState(SetSyncError(error.toUiMessage()))
                    },
                )
        } finally {
            changeState(SetCartSyncing(false))
        }
    }

    private fun onServerSyncSucceeded(customerInfo: CustomerInfo) {
        changeState(SetServerOrdersSynced(true))
        observeCartForCustomer(customerInfo)
        startHardwareScannerListening()
    }

    private fun isServerSyncReady(state: OrderCartState): Boolean {
        val showState = state as? ShowOrderCart ?: return false
        return showState.canScanOrModifyCart
    }

    private fun observeCartForCustomer(customerInfo: CustomerInfo) {
        cartObserveJob?.cancel()
        cartObserveJob = viewModelScope.launch {
            orderCartRepository.observeShoppingCart(customerInfo)
                .collectLatest { cart: ShoppingCart ->
                    changeState(SetShoppingCart(cart))
                }
        }
    }

    private suspend fun handleAddScannedProduct(productModel: ProductModel, currentState: OrderCartState) {
        if (!isServerSyncReady(currentState)) return
        val customer = activeCustomer ?: return

        orderCartRepository.addScannedProduct(customer = customer, product = productModel).fold(
            onSuccess = { changeState(ClearScannedProduct) },
            onFailure = { error -> emitError(error) },
        )
    }

    /**
     * + و −: تغییر دلتایی و اتمیک داخل دیتابیس. به state قدیمی UI تکیه نمی‌کند، پس دو ضربه‌ی
     * سریع یکی را گم نمی‌کنند. اگر تعداد به صفر برسد، ردیف حذف می‌شود (لوکال: پاک، سروری: حذف منطقی).
     */
    private suspend fun handleAdjustQuantity(itemId: Long, delta: BigDecimal) {
        val customer = activeCustomer ?: return
        orderCartRepository.adjustItemQuantity(
            customer = customer,
            itemId = itemId,
            delta = delta,
        ).onFailure { error ->
            emitError(error)
        }
    }

    private suspend fun handleDeleteItem(itemId: Long) {
        val customer = activeCustomer ?: return
        orderCartRepository.deleteItem(customer = customer, itemId = itemId)
            .onFailure { error -> emitError(error) }
    }

    private suspend fun handleDeleteAllItem() {
        val customer = activeCustomer ?: return
        orderCartRepository.deleteAllItem(customer = customer)
            .onFailure { error -> emitError(error) }
    }

    private suspend fun handleRestoreItem(itemId: Long) {
        val customer = activeCustomer ?: return
        orderCartRepository.restoreItem(customer = customer, itemId = itemId)
            .onFailure { error -> emitError(error) }
    }

    private suspend fun handleResetLocalChanges() {
        val customer = activeCustomer ?: return
        orderCartRepository.resetLocalChanges(customer.customerId).onFailure { error ->
            emitError(error)
        }
    }

    /**
     * ثبت نهایی: از روی سبدِ فعلی طرح ارسال را می‌سازد؛ نوع طرح مشخص می‌کند API ساخت سفارش
     * صدا زده شود یا ویرایش سفارش. تا همگام‌سازی سرور موفق نشده یا تغییری وجود ندارد، کاری نمی‌کند.
     */
    private suspend fun handleCheckoutClicked(currentState: OrderCartState) {
        val showState = currentState as? ShowOrderCart ?: return
        if (!isServerSyncReady(showState)) return
        val shoppingCart = showState.shoppingCart

        changeState(SetLoading(true))
        try {
            orderCartRepository.submitOrder(shoppingCart, activeOrderId).fold(
                onSuccess = { orderNumber ->
                    val receiptArgs = shoppingCart.asNavArgs(
                        orderNumber = orderNumber,
                        customerInfo = activeCustomer ?: shoppingCart.customer,
                    )
                    emitEffect(OrderCartEffect.OnOrderSubmitted(receiptArgs))
                },
                onFailure = { error ->
                    when (error) {
                        is RowVersionDoesntMatch -> emitEffect(
                            OrderCartEffect.ShowOrderConflictDialog(hasExistingBookedOrderForCustomer = false),
                        )

                        is CustomerCantHaveDuplicateBookedOrders -> emitEffect(
                            OrderCartEffect.ShowOrderConflictDialog(hasExistingBookedOrderForCustomer = true),
                        )

                        else -> emitError(error)
                    }
                },
            )
        } finally {
            changeState(SetLoading(false))
        }
    }

    private fun startHardwareScannerListening() {
        if (scannerJob?.isActive == true) return

        scannerJob = viewModelScope.launch {
            barcodeScannerProvider.scannedBarcodes().collectLatest { barcode ->
                if (!isServerSyncReady(state.value)) return@collectLatest
                val trimmed = barcode.trim()
                if (trimmed.isNotBlank()) {
                    emitEffect(OnBarcodeScannedFromHardware(trimmed))
                }
            }
        }
    }

    private fun stopHardwareScannerListening() {
        scannerJob?.cancel()
        scannerJob = null
    }

    private suspend fun handleBarcodeSubmitted(barcode: String, currentState: OrderCartState) {
        if (!isServerSyncReady(currentState)) return

        val trimmedBarcode = barcode.trim()
        if (trimmedBarcode.isBlank()) {
            emitEffect(ShowError("لطفاً یک بارکد معتبر وارد کنید"))
            return
        }

        changeState(SetLoading(true))
        try {
            productRepository.getProductByBarcode(trimmedBarcode).fold(
                onSuccess = { product ->
                    changeState(SetProductScanned(product))
                    emitEffect(OrderCartEffect.OnProductFound)
                },
                onFailure = { error -> emitError(error) },
            )
        } finally {
            changeState(SetLoading(false))
        }
    }

    private fun emitError(error: Throwable) {
        emitEffect(ShowError(error.toUiMessage()))
    }

    private fun Throwable.toUiMessage(): String = (this as? AppException ?: Unknown(this)).toUiText()

    /**
     * Binds the camera preview to the underlying Domain Provider without exposing
     * Android-specific framework dependencies to the feature level.
     */
    fun bindCameraPreview(lifecycleOwner: Any, previewView: Any, onScanned: () -> Unit) {
        if (!isServerSyncReady(state.value)) return
        barcodeScannerProvider.bindCamera(
            lifecycleOwner = lifecycleOwner,
            previewView = previewView,
            onScanned = onScanned,
        )
    }

    /** Releases the camera session. Safe to call multiple times. */
    fun unbindCameraPreview() {
        barcodeScannerProvider.unbindCamera()
    }

    @SuppressLint("EmptySuperCall")
    override fun onCleared() {
        super.onCleared()
        stopHardwareScannerListening()
        cartObserveJob?.cancel()
        barcodeScannerProvider.unbindCamera()
    }
}
