package com.kyansoftco.instore.ordering.feature.cart.impl

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCircularProgressIndicator
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanTextButton
import com.kyansoftco.instore.ordering.core.designsystem.component.LocalKioskMessageHostState
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.OrderReceiptArgs
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.model.cart.asCheckoutPlan
import com.kyansoftco.instore.ordering.core.ui.KyanConfirmationDialog
import com.kyansoftco.instore.ordering.core.ui.KyanDialogType
import com.kyansoftco.instore.ordering.core.ui.KyanStepIndicator
import com.kyansoftco.instore.ordering.core.ui.KyanToolbar
import com.kyansoftco.instore.ordering.core.ui.RtlContent
import com.kyansoftco.instore.ordering.core.ui.StepIndicatorDefaults
import com.kyansoftco.instore.ordering.core.ui.base.BaseScreen
import com.kyansoftco.instore.ordering.feature.cart.api.R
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
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartEffect.OnOrderSubmitted
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartEffect.OnProductFound
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartEffect.ShowError
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartEffect.ShowOrderConflictDialog
import com.kyansoftco.instore.ordering.feature.cart.impl.component.BarcodeScanHubCard
import com.kyansoftco.instore.ordering.feature.cart.impl.component.CartCheckoutBottomBar
import com.kyansoftco.instore.ordering.feature.cart.impl.component.EmptyCartScanPlaceholder
import com.kyansoftco.instore.ordering.feature.cart.impl.component.ScannedProductCard
import com.kyansoftco.instore.ordering.feature.cart.impl.component.ServerSyncErrorStage
import com.kyansoftco.instore.ordering.feature.cart.impl.component.cartCardSection
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val ORDER_CART_STEP_INDEX = 1
private const val MIN_EMPTY_STAGE_RATIO = 0.22f

private const val BAR_ANIMATION_DURATION_MS = 300
private const val BAR_SHOW_DELAY_MS = 250L

@Composable
fun OrderCartScreen(
    orderId: String?,
    customerInfo: CustomerInfo,
    onGoToBack: () -> Unit,
    onNavigateToReceipt: (OrderReceiptArgs) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OrderCartViewModel = hiltViewModel(),
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val messageHostState = LocalKioskMessageHostState.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current

    var barcodeQuery by rememberSaveable { mutableStateOf("") }
    val currentBarcodeQuery by rememberUpdatedState(barcodeQuery)
    var showCameraPermissionDialog by rememberSaveable { mutableStateOf(false) }
    var showCheckoutConfirmationDialog by rememberSaveable { mutableStateOf(false) }
    var onConfirmCheckout by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showOrderConflictDialog by rememberSaveable { mutableStateOf(false) }
    var hasExistingBookedOrderForCustomer by rememberSaveable { mutableStateOf(false) }
    var onRefreshAfterConflict by remember { mutableStateOf<(() -> Unit)?>(null) }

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

                OnProductFound -> {
                    barcodeQuery = ""
                    focusManager.clearFocus(force = true)
                    keyboardController?.hide()
                }

                is OnOrderSubmitted -> {
                    onNavigateToReceipt(effect.receipt)
                }

                OnBackButtonClicked -> onGoToBack()

                is ShowOrderConflictDialog -> {
                    hasExistingBookedOrderForCustomer = effect.hasExistingBookedOrderForCustomer
                    showOrderConflictDialog = true
                }
            }
        },
        onStart = { emit -> emit(Init(orderId, customerInfo)) },
        onStop = { emit -> emit(StopHardwareScannerJob) },
    ) { state, emit, _ ->
        val uiState = state as? OrderCartState.ShowOrderCart ?: return@BaseScreen

        val onBackClick = remember(emit) { { emit(BackClicked) } }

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

        val onDeleteAllShoppingCart = remember(emit) {
            { emit(DeleteAllShoppingCart) }
        }
        onRefreshAfterConflict = {
            showOrderConflictDialog = false
            emit(RetryServerSync)
        }

        onConfirmCheckout = {
            showCheckoutConfirmationDialog = false
            emit(CheckoutClicked)
        }

        val onCheckoutClick = remember {
            { showCheckoutConfirmationDialog = true }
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
            onDeleteAllShoppingCart = onDeleteAllShoppingCart,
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

    if (showCheckoutConfirmationDialog) {
        KyanConfirmationDialog(
            title = stringResource(R.string.feature_cart_api_checkout_confirm_title),
            message = stringResource(R.string.feature_cart_api_checkout_confirm_message),
            confirmButtonText = stringResource(R.string.feature_cart_api_checkout_confirm_button),
            dismissButtonText = stringResource(R.string.feature_cart_api_cancel),
            type = KyanDialogType.INFO,
            icon = AppIcons.Check,
            onConfirm = { onConfirmCheckout?.invoke() },
            onDismiss = { showCheckoutConfirmationDialog = false },
        )
    }

    if (showOrderConflictDialog) {
        val conflictMessage = if (hasExistingBookedOrderForCustomer) {
            stringResource(R.string.feature_cart_api_customer_booked_order_conflict_message)
        } else {
            stringResource(R.string.feature_cart_api_order_version_conflict_message)
        }

        KyanConfirmationDialog(
            title = stringResource(R.string.feature_cart_api_order_version_conflict_title),
            message = conflictMessage,
            confirmButtonText = stringResource(R.string.feature_cart_api_order_version_conflict_refresh),
            dismissButtonText = stringResource(R.string.feature_cart_api_cancel),
            type = KyanDialogType.WARNING,
            icon = AppIcons.Autorenew,
            onConfirm = { onRefreshAfterConflict?.invoke() },
            onDismiss = { showOrderConflictDialog = false },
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
    onDeleteAllShoppingCart: () -> Unit,
    onCheckoutClick: () -> Unit,
    onRetrySyncClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val density = LocalDensity.current

    val canInteractWithProduct = state.canScanOrModifyCart
    val scannedProduct = if (canInteractWithProduct) state.productModel else null
    val shownProduct = rememberLastNonNull(scannedProduct)

    // ردیف‌های حذف‌منطقی‌شده هم نمایش داده می‌شوند (با نشان «حذف شده»)، پس فیلتر نمی‌شوند.
    val editableItems = state.shoppingCart.editableItems
    val otherVendorItems = state.shoppingCart.readOnlyOtherVendorItems
    val isBusy = state.isLoading || state.isCartSyncing
    val hasSyncError =
        !state.isCartSyncing && state.syncError != null && !state.hasSyncedServerOrders
    val hasVisibleItems = editableItems.isNotEmpty() || otherVendorItems.isNotEmpty()
    val shouldShowPlaceholder =
        !isBusy && !hasSyncError && scannedProduct == null && !hasVisibleItems

    // ثبت نهایی فقط وقتی: تغییری برای ارسال هست، سفارش‌های سرور گرفته شده و کاری در جریان نیست.
    val hasCheckoutPlan = remember(state.shoppingCart) {
        state.shoppingCart.asCheckoutPlan() != null
    }
    val canCheckout = hasCheckoutPlan && state.canScanOrModifyCart && !isBusy
    val showCheckoutBar = canCheckout && hasVisibleItems

    // --- رفتار مخفی‌شدن نوار پایین هنگام اسکرول (مثل دکمه‌ی شروع در پروفایل) ---
    val listState = rememberLazyListState()
    val isBarScrollVisible = rememberIsIdleAfterScroll(listState)
    val barProgress = animateFloatAsState(
        targetValue = if (isBarScrollVisible.value) 1f else 0f,
        animationSpec = tween(
            durationMillis = BAR_ANIMATION_DURATION_MS,
            easing = FastOutSlowInEasing,
        ),
        label = "checkoutBarProgress",
    )
    // وقتی کاملاً محو شد از composition خارج می‌شود تا لمس‌ها را نگیرد.
    val isBarComposed by remember { derivedStateOf { barProgress.value > 0f } }
    var barHeightPx by remember { mutableIntStateOf(0) }

    RtlContent {
        Scaffold(
            topBar = {
                KyanToolbar(
                    title = stringResource(R.string.feature_cart_api_toolbar_title),
                    customerName = state.customerInfo?.fullName,
                    onBackClick = onBackClick,
                )
            },
            containerColor = colorScheme.background,
            modifier = modifier.fillMaxSize(),
        ) { paddingValues ->
            // نوار دیگر در bottomBar اسکفولد نیست (تا با مخفی‌شدن، ابعاد محتوا تغییر نکند)،
            // بلکه روی محتوا قرار می‌گیرد و فضای آن پایین لیست رزرو می‌شود.
            // ارتفاع نوار شامل پدینگ navigation bar است؛ پدینگ پایین اسکفولد را کم می‌کنیم تا دوبار حساب نشود.
            val barReservedHeight = if (showCheckoutBar) {
                with(density) { barHeightPx.toDp() }
            } else {
                0.dp
            }
            val bottomReserve =
                (barReservedHeight - paddingValues.calculateBottomPadding()).coerceAtLeast(0.dp)

            Box(modifier = Modifier.fillMaxSize()) {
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
                                        state = listState,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = dimens.paddingMedium)
                                            .weight(1f),
                                        contentPadding = PaddingValues(
                                            bottom = dimens.paddingMedium + bottomReserve,
                                        ),
                                    ) {
                                        cartCardSection(
                                            editableItems = editableItems,
                                            otherVendorItems = otherVendorItems,
                                            itemCount = state.shoppingCart.totalItemCount,
                                            canReset = state.shoppingCart.hasLocalChanges,
                                            canDeleteAll = state.shoppingCart.hasDeletableLines,
                                            onResetClick = onResetLocalChanges,
                                            onDeleteAllClick = onDeleteAllShoppingCart,
                                            onIncrement = onIncrementItem,
                                            onDecrement = onDecrementItem,
                                            onDelete = onDeleteItem,
                                            onRestore = onRestoreItem,
                                        )
                                    }
                                }
                            }
                        }

                        // کارت محصول اسکن‌شده مثل قبل بالای نوار پایین تمام می‌شود.
                        AnimatedVisibility(
                            visible = scannedProduct != null,
                            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = bottomReserve),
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

                if (isBarComposed) {
                    CartCheckoutBottomBar(
                        totalPrice = state.shoppingCart.totalPriceWithoutDiscount,
                        discountAmount = state.shoppingCart.totalDiscountPrice,
                        totalAfterDiscount = state.shoppingCart.totalPriceAfterDiscount,
                        totalTaxPrice = state.shoppingCart.totalTaxPrice,
                        finalPrice = state.shoppingCart.finalPrice,
                        enabled = showCheckoutBar,
                        onCheckoutClick = onCheckoutClick,
                        visibilityProgress = { barProgress.value },
                        interactive = isBarScrollVisible.value,
                        onHeightChanged = { barHeightPx = it },
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }
        }
    }
}

/**
 * false از لحظه‌ی شروع اسکرول تا [BAR_SHOW_DELAY_MS] پس از توقف آن؛ بقیه‌ی وقت‌ها true.
 */
@Composable
private fun rememberIsIdleAfterScroll(listState: LazyListState): State<Boolean> {
    val isVisible = remember { mutableStateOf(true) }

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .drop(1)
            .collectLatest {
                isVisible.value = false
                snapshotFlow { listState.isScrollInProgress }.first { !it }
                delay(BAR_SHOW_DELAY_MS.milliseconds)
                isVisible.value = true
            }
    }

    return isVisible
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
private fun CameraPermissionDialog(onDismiss: () -> Unit, onOpenSettings: () -> Unit) {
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
