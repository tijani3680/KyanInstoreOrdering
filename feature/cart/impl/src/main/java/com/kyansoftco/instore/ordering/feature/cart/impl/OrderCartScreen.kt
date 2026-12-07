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
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCircularProgressIndicator
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanTextButton
import com.kyansoftco.instore.ordering.core.designsystem.component.LocalKioskMessageHostState
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.ui.KyanStepIndicator
import com.kyansoftco.instore.ordering.core.ui.KyanToolbar
import com.kyansoftco.instore.ordering.core.ui.RtlContent
import com.kyansoftco.instore.ordering.core.ui.StepIndicatorDefaults
import com.kyansoftco.instore.ordering.core.ui.base.BaseScreen
import com.kyansoftco.instore.ordering.feature.cart.api.R
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.SubmitBarcode
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartEffect.OnBarcodeScannedFromHardware
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartEffect.ShowError
import com.kyansoftco.instore.ordering.feature.cart.impl.component.BarcodeScanHubCard
import com.kyansoftco.instore.ordering.feature.cart.impl.component.CartCheckoutBottomBar
import com.kyansoftco.instore.ordering.feature.cart.impl.component.CartHeaderSection
import com.kyansoftco.instore.ordering.feature.cart.impl.component.EditableCartItemCard
import com.kyansoftco.instore.ordering.feature.cart.impl.component.EmptyCartScanPlaceholder
import com.kyansoftco.instore.ordering.feature.cart.impl.component.OtherVendorsSection
import com.kyansoftco.instore.ordering.feature.cart.impl.component.ScannedProductCard
import kotlinx.coroutines.launch

private const val ORDER_CART_STEP_INDEX = 1
private const val STAGE_TOP_ALPHA = 0.24f
private const val STAGE_BORDER_ALPHA = 0.35f
private const val MIN_EMPTY_STAGE_RATIO = 0.22f

@Composable
fun OrderCartScreen(
    customerInfo: CustomerInfo,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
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
            }
        },
        onStart = { emit -> emit(OrderCartAction.Init(customerInfo)) },
        onStop = { emit -> emit(OrderCartAction.StopHardwareScannerJob) },
    ) { state, emit, _ ->
        val uiState = state as? OrderCartState.ShowOrderCart ?: return@BaseScreen

        val onBarcodeQueryChange = remember { { query: String -> barcodeQuery = query } }
        val onSearchClick = remember(emit) {
            {
                if (currentBarcodeQuery.isNotBlank()) {
                    emit(SubmitBarcode(currentBarcodeQuery))
                }
            }
        }

        val onAddScannedProductToCart = remember(emit) {
            { productModel: ProductModel ->
                emit(OrderCartAction.AddScannedProductToCart(productModel))
            }
        }

        val onCloseScannedProduct = remember(emit) {
            { emit(OrderCartAction.DismissScannedProduct) }
        }

        val onIncrementItem = remember(emit) {
            { itemId: Long -> emit(OrderCartAction.IncrementItemQuantity(itemId)) }
        }

        val onDecrementItem = remember(emit) {
            { itemId: Long -> emit(OrderCartAction.DecrementItemQuantity(itemId)) }
        }

        val onResetLocalChanges = remember(emit) {
            { emit(OrderCartAction.ResetLocalChanges) }
        }

        val onBindCameraPreview: (PreviewView, () -> Unit) -> Unit =
            remember(viewModel, lifecycleOwner) {
                { previewView, onScanned ->
                    viewModel.bindCameraPreview(
                        lifecycleOwner = lifecycleOwner,
                        previewView = previewView,
                        onScanned = onScanned,
                    )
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
            hasCamera = viewModel.hasCamera,
            onBindCameraPreview = onBindCameraPreview,
            onUnbindCameraPreview = onUnbindCameraPreview,
            onCameraPermissionDenied = onCameraPermissionDenied,
            onAddScannedProductToCart = onAddScannedProductToCart,
            onCloseScannedProduct = onCloseScannedProduct,
            onIncrementItem = onIncrementItem,
            onDecrementItem = onDecrementItem,
            onResetLocalChanges = onResetLocalChanges,
            onCheckoutClick = { /* TODO: navigate to review/checkout step */ },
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
    onResetLocalChanges: () -> Unit,
    onCheckoutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme

    val scannedProduct = state.productModel
    val shownProduct = rememberLastNonNull(scannedProduct)

    val visibleEditableItems = remember(state.shoppingCart.editableItems) {
        state.shoppingCart.editableItems.filter { it.quantity.signum() > 0 }
    }
    val otherVendorItems = state.shoppingCart.readOnlyOtherVendorItems
    val isBusy = state.isLoading || state.isCartSyncing
    val hasVisibleItems = visibleEditableItems.isNotEmpty() || otherVendorItems.isNotEmpty()
    val shouldShowPlaceholder = !isBusy && scannedProduct == null && !hasVisibleItems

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
                if (hasVisibleItems) {
                    CartCheckoutBottomBar(
                        finalPrice = state.shoppingCart.finalPrice,
                        enabled = !isBusy,
                        onCheckoutClick = onCheckoutClick,
                    )
                }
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

                        if (isBusy && !hasVisibleItems) {
                            CartLoadingStage(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .heightIn(min = minStageHeight),
                            )
                        } else if (shouldShowPlaceholder) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .heightIn(min = minStageHeight),
                                contentAlignment = Alignment.Center,
                            ) {
                                EmptyCartScanPlaceholder()
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentPadding = PaddingValues(bottom = dimens.paddingMedium),
                                verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
                            ) {
                                if (visibleEditableItems.isNotEmpty()) {
                                    item(key = "cart_header") {
                                        CartHeaderSection(
                                            itemCount = state.shoppingCart.totalItemCount,
                                            canReset = state.shoppingCart.hasLocalChanges,
                                            onResetClick = onResetLocalChanges,
                                        )
                                    }

                                    items(
                                        items = visibleEditableItems,
                                        key = { it.itemId },
                                    ) { item ->
                                        EditableCartItemCard(
                                            item = item,
                                            onIncrement = onIncrementItem,
                                            onDecrement = onDecrementItem,
                                        )
                                    }
                                }

                                if (otherVendorItems.isNotEmpty()) {
                                    item(key = "other_vendors_section") {
                                        OtherVendorsSection(
                                            items = otherVendorItems,
                                            modifier = Modifier.padding(top = dimens.paddingExtraSmall),
                                        )
                                    }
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
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val stageShape = remember(dimens.radiusLarge) {
        RoundedCornerShape(dimens.radiusLarge)
    }
    val stageBrush = remember(colorScheme.primaryContainer, colorScheme.surfaceContainerLowest) {
        Brush.verticalGradient(
            listOf(
                colorScheme.primaryContainer.copy(alpha = STAGE_TOP_ALPHA),
                colorScheme.surfaceContainerLowest,
            ),
        )
    }
    val stageBorder = remember(colorScheme.outlineVariant, dimens.borderWidth) {
        BorderStroke(
            width = dimens.borderWidth,
            color = colorScheme.outlineVariant.copy(alpha = STAGE_BORDER_ALPHA),
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(stageShape)
            .background(stageBrush)
            .border(stageBorder, stageShape)
            .padding(dimens.paddingMedium),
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
