package com.kyansoftco.instore.ordering.feature.cart.impl

import android.annotation.SuppressLint
import androidx.lifecycle.viewModelScope
import com.kyansoftco.instore.ordering.core.domain.api.BarcodeScannerProvider
import com.kyansoftco.instore.ordering.core.domain.api.OrderCartRepository
import com.kyansoftco.instore.ordering.core.domain.api.ProductRepository
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import com.kyansoftco.instore.ordering.core.model.cart.ShoppingCart
import com.kyansoftco.instore.ordering.core.model.exception.AppException
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Unknown
import com.kyansoftco.instore.ordering.core.ui.base.BaseViewModel
import com.kyansoftco.instore.ordering.core.ui.util.toUiText
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.AddScannedProductToCart
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.DecrementItemQuantity
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.DeleteItem
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.DismissScannedProduct
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.IncrementItemQuantity
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.Init
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.ResetLocalChanges
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.SetItemQuantity
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.StopHardwareScannerJob
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.SubmitBarcode
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.SubmitOrder
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartEffect.ShowError
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartMutation.ClearScannedProduct
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartMutation.SetCartSyncing
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartMutation.SetCustomerInfo
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartMutation.SetLoading
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartMutation.SetProductScanned
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartMutation.SetShoppingCart
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartMutation.SetSubmitting
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartState.ShowOrderCart
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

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

    // TODO: در صورت وجود شناسه/نام اپراتور لاگین‌شده در PreferencesDataSource، از آنجا بخوانید
    private val currentOperatorName: String = "باجه ۱"

    override fun initialState(): OrderCartState = ShowOrderCart()

    override fun handleAction(
        action: OrderCartAction,
        currentState: OrderCartState,
    ): Flow<OrderCartMutation> = flow {
        when (action) {
            is Init -> handleInit(action.customerInfo)

            is SubmitBarcode -> handleBarcodeSubmitted(action.barcode)

            is AddScannedProductToCart -> handleAddScannedProduct(action.productModel)

            is IncrementItemQuantity -> handleStepQuantity(
                currentState = currentState,
                itemId = action.itemId,
                delta = BigDecimal.ONE,
            )

            is DecrementItemQuantity -> handleStepQuantity(
                currentState = currentState,
                itemId = action.itemId,
                delta = BigDecimal.ONE.negate(),
            )

            is SetItemQuantity -> handleSetItemQuantity(
                itemId = action.itemId,
                quantity = action.quantity,
            )

            is DeleteItem -> handleDeleteItem(action.itemId)

            ResetLocalChanges -> handleResetLocalChanges()

            SubmitOrder -> handleSubmitOrder(currentState)

            DismissScannedProduct -> changeState(ClearScannedProduct)

            StopHardwareScannerJob -> stopHardwareScannerListening()
        }
    }

    private suspend fun handleInit(customerInfo: CustomerInfo) {
        activeCustomer = customerInfo
        changeState(SetCustomerInfo(customerInfo))
        startHardwareScannerListening()
        observeCartForCustomer(customerInfo)

        if (customerInfo.nationalId.isBlank()) return

        changeState(SetCartSyncing(true))
        try {
            orderCartRepository.refreshServerOrders(
                customer = customerInfo,
                currentOperatorName = currentOperatorName,
            ).onFailure { error ->
                emitError(error)
            }
        } finally {
            changeState(SetCartSyncing(false))
        }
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

    private suspend fun handleAddScannedProduct(productModel: ProductModel) {
        val customer = activeCustomer ?: return
        orderCartRepository.addScannedProduct(
            customer = customer,
            product = productModel,
            operatorName = currentOperatorName,
        ).fold(
            onSuccess = {
                changeState(ClearScannedProduct)
            },
            onFailure = { error ->
                emitError(error)
            },
        )
    }

    private suspend fun handleStepQuantity(
        currentState: OrderCartState,
        itemId: Long,
        delta: BigDecimal,
    ) {
        val showState = currentState as? ShowOrderCart ?: return
        val currentLine: CartLineItem = showState.shoppingCart.editableItems
            .firstOrNull { it.itemId == itemId } ?: return

        val nextQuantity = currentLine.quantity.add(delta).max(BigDecimal.ZERO)
        handleSetItemQuantity(itemId = itemId, quantity = nextQuantity)
    }

    private suspend fun handleSetItemQuantity(itemId: Long, quantity: BigDecimal) {
        val customer = activeCustomer ?: return
        orderCartRepository.setItemQuantity(
            customer = customer,
            itemId = itemId,
            quantity = quantity,
        ).onFailure { error ->
            emitError(error)
        }
    }

    private suspend fun handleDeleteItem(itemId: Long) {
        val customer = activeCustomer ?: return
        orderCartRepository.setItemQuantity(
            customer = customer,
            itemId = itemId,
            quantity = BigDecimal.ZERO,
        ).onFailure { error ->
            emitError(error)
        }
    }

    private suspend fun handleResetLocalChanges() {
        val customer = activeCustomer ?: return
        orderCartRepository.resetLocalChanges(customer.nationalId).onFailure { error ->
            emitError(error)
        }
    }

    private suspend fun handleSubmitOrder(currentState: OrderCartState) {
        val showState = currentState as? ShowOrderCart ?: return
        if (!showState.canSubmitOrder) return

        val customer = activeCustomer ?: showState.customerInfo ?: return
        val cart = showState.shoppingCart

        changeState(SetSubmitting(true))
        try {
            val result = if (showState.hasExistingServerOrder) {
                // TODO: فراخوانی API به‌روزرسانی / ویرایش سفارش موجود برای customer و آیتم‌های تغییر‌یافته/حذف‌شده
                orderCartRepository.clearCart(customer.nationalId)
            } else {
                // TODO: فراخوانی API ثبت سفارش جدید برای customer و آیتم‌های سبد خرید
                orderCartRepository.clearCart(customer.nationalId)
            }

            result.onFailure { error ->
                emitError(error)
            }
        } finally {
            changeState(SetSubmitting(false))
        }
    }

    private fun startHardwareScannerListening() {
        if (scannerJob?.isActive == true) return

        scannerJob = viewModelScope.launch {
            barcodeScannerProvider.scannedBarcodes().collectLatest { barcode ->
                val trimmed = barcode.trim()
                if (trimmed.isNotBlank()) {
                    emitEffect(OrderCartEffect.OnBarcodeScannedFromHardware(trimmed))
                }
            }
        }
    }

    private fun stopHardwareScannerListening() {
        scannerJob?.cancel()
        scannerJob = null
    }

    private suspend fun handleBarcodeSubmitted(barcode: String) {
        val trimmedBarcode = barcode.trim()
        if (trimmedBarcode.isBlank()) {
            emitEffect(OrderCartEffect.ShowError("لطفاً یک بارکد معتبر وارد کنید"))
            return
        }

        changeState(SetLoading(true))
        try {
            productRepository.getProductByBarcode(trimmedBarcode).fold(
                onSuccess = { product ->
                    changeState(SetProductScanned(product))
                },
                onFailure = { error ->
                    emitError(error)
                },
            )
        } finally {
            changeState(SetLoading(false))
        }
    }

    private fun emitError(error: Throwable) {
        emitEffect(ShowError(error.toUiMessage()))
    }

    private fun Throwable.toUiMessage(): String =
        (this as? AppException ?: Unknown(this)).toUiText()

    /**
     * Binds the camera preview to the underlying Domain Provider without exposing
     * Android-specific framework dependencies to the feature level.
     */
    fun bindCameraPreview(
        lifecycleOwner: Any,
        previewView: Any,
        onScanned: () -> Unit,
    ) {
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
