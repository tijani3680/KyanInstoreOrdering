package com.kyansoftco.instore.ordering.feature.cart.impl

import android.annotation.SuppressLint
import androidx.lifecycle.viewModelScope
import com.kyansoftco.instore.ordering.core.domain.api.BarcodeScannerProvider
import com.kyansoftco.instore.ordering.core.domain.api.ProductRepository
import com.kyansoftco.instore.ordering.core.model.exception.AppException
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Unknown
import com.kyansoftco.instore.ordering.core.ui.base.BaseViewModel
import com.kyansoftco.instore.ordering.core.ui.util.toUiText
import com.kyansoftco.instore.ordering.feature.cart.api.R
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.AddScannedProductToCart
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.DismissScannedProduct
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.Init
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.StopHardwareScannerJob
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.SubmitBarcode
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartEffect.ShowError
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartMutation.ClearScannedProduct
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartMutation.SetCustomerInfo
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartMutation.SetLoading
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartMutation.SetProductScanned
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartState.ShowOrderCart
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

@HiltViewModel
class OrderCartViewModel @Inject constructor(
    private val barcodeScannerProvider: BarcodeScannerProvider,
    private val productRepository: ProductRepository,
) : BaseViewModel<OrderCartState, OrderCartAction, OrderCartEffect, OrderCartMutation>() {

    /** Checks whether the hardware or device camera is available. */
    val hasCamera: Boolean = barcodeScannerProvider.hasCamera()

    private var scannerJob: Job? = null

    override fun initialState(): OrderCartState = ShowOrderCart()

    override fun handleAction(
        action: OrderCartAction,
        currentState: OrderCartState,
    ): Flow<OrderCartMutation> = flow {
        when (action) {
            is Init -> {
                changeState(SetCustomerInfo(action.customerInfo))
                startHardwareScannerListening()
            }

            is SubmitBarcode -> handleBarcodeSubmitted(action.barcode)

            StopHardwareScannerJob -> stopHardwareScannerListening()

            is AddScannedProductToCart -> {
                // TODO: اضافه‌کردن واقعی به سبد (repository) اگر هنوز پیاده نشده
                changeState(ClearScannedProduct)
            }

            DismissScannedProduct -> changeState(ClearScannedProduct)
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
        delay(6.seconds)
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
        barcodeScannerProvider.unbindCamera()
    }
}
