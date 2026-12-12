package com.kyansoftco.instore.ordering.feature.cart.impl

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButton
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButtonDefaults
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCircularProgressIndicator
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanTextButton
import com.kyansoftco.instore.ordering.core.designsystem.component.LocalKioskMessageHostState
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppTypography
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.model.cart.CartCheckoutPlan
import com.kyansoftco.instore.ordering.core.model.cart.toCheckoutPlan
import com.kyansoftco.instore.ordering.core.ui.KyanStepIndicator
import com.kyansoftco.instore.ordering.core.ui.KyanToolbar
import com.kyansoftco.instore.ordering.core.ui.RtlContent
import com.kyansoftco.instore.ordering.core.ui.StepIndicatorDefaults
import com.kyansoftco.instore.ordering.core.ui.base.BaseScreen
import com.kyansoftco.instore.ordering.feature.cart.api.R
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.AddScannedProductToCart
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.CheckoutClicked
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.DecrementItemQuantity
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.DeleteItem
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.DismissScannedProduct
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.IncrementItemQuantity
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.Init
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.ResetLocalChanges
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.RestoreItem
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.RetryServerSync
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.StopHardwareScannerJob
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.SubmitBarcode
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartEffect.NavigateToCheckout
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartEffect.OnBarcodeScannedFromHardware
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartEffect.ShowError
import com.kyansoftco.instore.ordering.feature.cart.impl.component.BarcodeScanHubCard
import com.kyansoftco.instore.ordering.feature.cart.impl.component.CartCheckoutBottomBar
import com.kyansoftco.instore.ordering.feature.cart.impl.component.EmptyCartScanPlaceholder
import com.kyansoftco.instore.ordering.feature.cart.impl.component.ScannedProductCard
import com.kyansoftco.instore.ordering.feature.cart.impl.component.ServerSyncErrorStage
import com.kyansoftco.instore.ordering.feature.cart.impl.component.cartCardSection
import kotlinx.coroutines.launch

private const val ORDER_CART_STEP_INDEX = 1
private const val MIN_EMPTY_STAGE_RATIO = 0.22f

/**
 * @param onNavigateToCheckout ثبت نهایی زده شد؛ [CartCheckoutPlan] می‌گوید سفارش جدید بسازیم
 * (CreateOrder) یا سفارش قبلی را ویرایش کنیم (UpdateOrder). تا وقتی مرحله‌ی بعد وصل نشده، پیش‌فرض
 * هیچ کاری نمی‌کند.
 */
@Composable
fun OrderCartScreen(
    customerInfo: CustomerInfo,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToCheckout: (CartCheckoutPlan) -> Unit = {},
    viewModel: OrderCartViewModel = hiltViewModel(),
) {
    val messageHostState = LocalKioskMessageHostState.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current

    var barcodeQuery by rememberSaveable { mutableStateOf("") }
    val currentBarcodeQuery by rememberUpdatedState(barcodeQuery)
    var showCameraPermissionDialog by rememberSaveable { mutableStateOf(false) }

    BaseScreen(
        viewModel = viewModel,
        handleEffect = { effect ->
            when (effect) {
                is ShowError -> {
                    scope.launch { messageHostState.showError(effect.message) }
                }

                is OnBarcodeScannedFromHardware -> {
                    viewModel.emitAction(SubmitBarcode(effect.barcode))
                }

                is NavigateToCheckout -> onNavigateToCheckout(effect.plan)
            }
        },
        onStart = { emit -> emit(Init(customerInfo)) },
        onStop = { emit -> emit(StopHardwareScannerJob) },
    ) { state, emit, _ ->
        val uiState = state as? OrderCartState.ShowOrderCart ?: return@BaseScreen

        val onBarcodeQueryChange = remember { { query: String -> barcodeQuery = query } }
        val onSearchClick = remember(emit, uiState.canScanOrModifyCart) {
            {
                if (uiState.canScanOrModifyCart && currentBarcodeQuery.isNotBlank()) {
                    emit(SubmitBarcode(currentBarcodeQuery))
                }
            }
        }

        val onAddScannedProductToCart = remember(emit, uiState.canScanOrModifyCart) {
            { productModel: ProductModel ->
                if (uiState.canScanOrModifyCart) {
                    emit(AddScannedProductToCart(productModel))
                }
            }
        }

        val onCloseScannedProduct = remember(emit) {
            { emit(DismissScannedProduct) }
        }

        val onIncrementItem = remember(emit) {
            { itemId: Long -> emit(IncrementItemQuantity(itemId)) }
        }

        val onDecrementItem = remember(emit) {
            { itemId: Long -> emit(DecrementItemQuantity(itemId)) }
        }

        val onDeleteItem = remember(emit) {
            { itemId: Long -> emit(DeleteItem(itemId)) }
        }

        val onRestoreItem = remember(emit) {
            { itemId: Long -> emit(RestoreItem(itemId)) }
        }

        val onResetLocalChanges = remember(emit) {
            { emit(ResetLocalChanges) }
        }

        val onCheckoutClick = remember(emit) {
            { emit(CheckoutClicked) }
        }

        val onRetrySyncClick = remember(emit) {
            { emit(RetryServerSync) }
        }

        val onBindCameraPreview: (PreviewView, () -> Unit) -> Unit =
            remember(viewModel, lifecycleOwner, uiState.canScanOrModifyCart) {
                { previewView, onScanned ->
                    if (uiState.canScanOrModifyCart) {
                        viewModel.bindCameraPreview(
                            lifecycleOwner = lifecycleOwner,
                            previewView = previewView,
                            onScanned = onScanned,
                        )
                    }
                }
            }
        val onUnbindCameraPreview: () -> Unit = remember(viewModel) {
            { viewModel.unbindCameraPreview() }
        }
        val onCameraPermissionDenied: () -> Unit = remember {
            { showCameraPermissionDialog = true }
        }

        OrderCartContent(
            state = uiState,
            barcodeQuery = barcodeQuery,
            onBarcodeQueryChange = onBarcodeQueryChange,
            onSearchClick = onSearchClick,
            onBackClick = onBackClick,
            hasCamera = viewModel.hasCamera && uiState.canScanOrModifyCart,
            onBindCameraPreview = onBindCameraPreview,
            onUnbindCameraPreview = onUnbindCameraPreview,
            onCameraPermissionDenied = onCameraPermissionDenied,
            onAddScannedProductToCart = onAddScannedProductToCart,
            onCloseScannedProduct = onCloseScannedProduct,
            onIncrementItem = onIncrementItem,
            onDecrementItem = onDecrementItem,
            onDeleteItem = onDeleteItem,
            onRestoreItem = onRestoreItem,
            onResetLocalChanges = onResetLocalChanges,
            onCheckoutClick = onCheckoutClick,
            onRetrySyncClick = onRetrySyncClick,
            modifier = modifier,
        )
    }

    if (showCameraPermissionDialog) {
        CameraPermissionDialog(
            onDismiss = { showCameraPermissionDialog = false },
            onOpenSettings = {
                showCameraPermissionDialog = false
                context.openAppSettings()
            },
        )
    }
}

@Composable
fun OrderCartContent(
    state: OrderCartState.ShowOrderCart,
    barcodeQuery: String,
    onBarcodeQueryChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    onBackClick: () -> Unit,
    hasCamera: Boolean,
    onBindCameraPreview: (PreviewView, () -> Unit) -> Unit,
    onUnbindCameraPreview: () -> Unit,
    onCameraPermissionDenied: () -> Unit,
    onAddScannedProductToCart: (ProductModel) -> Unit,
    onCloseScannedProduct: () -> Unit,
    onIncrementItem: (Long) -> Unit,
    onDecrementItem: (Long) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onRestoreItem: (Long) -> Unit,
    onResetLocalChanges: () -> Unit,
    onCheckoutClick: () -> Unit,
    onRetrySyncClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme

    val canInteractWithProduct = state.canScanOrModifyCart
    val scannedProduct = if (canInteractWithProduct) state.productModel else null
    val shownProduct = rememberLastNonNull(scannedProduct)

    // ردیف‌های حذف‌منطقی‌شده هم نمایش داده می‌شوند (با نشان «حذف شده»)، پس فیلتر نمی‌شوند.
    val editableItems = state.shoppingCart.editableItems
    val otherVendorItems = state.shoppingCart.readOnlyOtherVendorItems
    val isBusy = state.isLoading || state.isCartSyncing
    val hasSyncError = !state.isCartSyncing && state.syncError != null && !state.hasSyncedServerOrders
    val hasVisibleItems = editableItems.isNotEmpty() || otherVendorItems.isNotEmpty()
    val shouldShowPlaceholder = !isBusy && !hasSyncError && scannedProduct == null && !hasVisibleItems

    // ثبت نهایی فقط وقتی: تغییری برای ارسال هست، سفارش‌های سرور گرفته شده و کاری در جریان نیست.
    val hasCheckoutPlan = remember(state.shoppingCart) {
        state.shoppingCart.toCheckoutPlan() != null
    }
    val canCheckout = hasCheckoutPlan && state.canScanOrModifyCart && !isBusy

    RtlContent {
        Scaffold(
            topBar = {
                KyanToolbar(
                    title = stringResource(R.string.feature_cart_api_toolbar_title),
                    customerName = state.customerInfo?.fullName,
                    onBackClick = onBackClick,
                )
            },
            bottomBar = {
                CartCheckoutBottomBar(
                    totalPrice = state.shoppingCart.totalPriceWithoutDiscount,
                    discountAmount = state.shoppingCart.totalDiscountPrice,
                    finalPrice = state.shoppingCart.finalPrice,
                    enabled = canCheckout && hasVisibleItems,
                    onCheckoutClick = onCheckoutClick,
                )
            },
            containerColor = colorScheme.background,
            modifier = modifier.fillMaxSize(),
        ) { paddingValues ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.TopCenter,
            ) {
                val minStageHeight = maxHeight * MIN_EMPTY_STAGE_RATIO

                Box(
                    modifier = Modifier
                        .widthIn(max = dimens.maxContentWidth)
                        .fillMaxSize(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                horizontal = dimens.paddingMedium,
                                vertical = dimens.paddingSmall,
                            ),
                        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
                    ) {
                        KyanStepIndicator(
                            steps = StepIndicatorDefaults.steps,
                            currentStepIndex = ORDER_CART_STEP_INDEX,
                        )

                        if (canInteractWithProduct) {
                            BarcodeScanHubCard(
                                barcodeQuery = barcodeQuery,
                                onBarcodeQueryChange = onBarcodeQueryChange,
                                onSearchClick = onSearchClick,
                                isLoading = state.isLoading,
                                hasCamera = hasCamera,
                                onBindCameraPreview = onBindCameraPreview,
                                onUnbindCameraPreview = onUnbindCameraPreview,
                                onCameraPermissionDenied = onCameraPermissionDenied,
                            )
                        }

                        when {
                            isBusy && !hasVisibleItems -> {
                                CartLoadingStage(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .heightIn(min = minStageHeight),
                                )
                            }

                            hasSyncError -> {
                                ServerSyncErrorStage(
                                    message = state.syncError,
                                    onRetryClick = onRetrySyncClick,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .heightIn(min = minStageHeight),
                                )
                            }

                            shouldShowPlaceholder -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .heightIn(min = minStageHeight),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    EmptyCartScanPlaceholder()
                                }
                            }

                            else -> {
                                // No verticalArrangement: the header, the editable rows, the
                                // "other vendors" sub-header and its rows are segments of ONE card
                                // and must touch (see cartCardSection).
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = dimens.paddingMedium)
                                        .weight(1f),
                                    contentPadding = PaddingValues(bottom = dimens.paddingMedium),
                                ) {
                                    cartCardSection(
                                        editableItems = editableItems,
                                        otherVendorItems = otherVendorItems,
                                        itemCount = state.shoppingCart.totalItemCount,
                                        canReset = state.shoppingCart.hasLocalChanges,
                                        onResetClick = onResetLocalChanges,
                                        onIncrement = onIncrementItem,
                                        onDecrement = onDecrementItem,
                                        onDelete = onDeleteItem,
                                        onRestore = onRestoreItem,
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = scannedProduct != null,
                        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        shownProduct?.let { product ->
                            ScannedProductCard(
                                product = product,
                                onAddToCart = onAddScannedProductToCart,
                                onClose = onCloseScannedProduct,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CartLoadingStage(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        KyanCircularProgressIndicator()
    }
}

private class LastValueHolder<T : Any> {
    var value: T? = null
}

@Composable
private fun <T : Any> rememberLastNonNull(value: T?): T? {
    val holder = remember { LastValueHolder<T>() }
    if (value != null) holder.value = value
    return value ?: holder.value
}

@Composable
private fun CameraPermissionDialog(
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    RtlContent {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.feature_cart_api_camera_permission_title)) },
            text = { Text(stringResource(R.string.feature_cart_api_camera_permission_message)) },
            confirmButton = {
                KyanTextButton(onClick = onOpenSettings) {
                    Text(stringResource(R.string.feature_cart_api_open_settings))
                }
            },
            dismissButton = {
                KyanTextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.feature_cart_api_cancel))
                }
            },
        )
    }
}

private fun Context.openAppSettings() {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    startActivity(intent)
}
