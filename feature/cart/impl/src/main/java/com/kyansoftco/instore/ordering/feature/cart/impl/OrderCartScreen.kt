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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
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
import com.kyansoftco.instore.ordering.feature.cart.impl.component.EmptyCartScanPlaceholder
import com.kyansoftco.instore.ordering.feature.cart.impl.component.ScannedProductCard
import kotlinx.coroutines.launch

private const val ORDER_CART_STEP_INDEX = 1
private const val STAGE_TOP_ALPHA = 0.24f
private const val STAGE_BORDER_ALPHA = 0.35f
private val MinEmptyStageHeight = 148.dp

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
            emit = emit,
            onAddScannedProductToCart = onAddScannedProductToCart,
            onCloseScannedProduct = onCloseScannedProduct,
            barcodeQuery = barcodeQuery,
            onBarcodeQueryChange = onBarcodeQueryChange,
            onSearchClick = onSearchClick,
            onBackClick = onBackClick,
            hasCamera = viewModel.hasCamera,
            onBindCameraPreview = onBindCameraPreview,
            onUnbindCameraPreview = onUnbindCameraPreview,
            onCameraPermissionDenied = onCameraPermissionDenied,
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
    emit: (OrderCartAction) -> Unit,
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
    modifier: Modifier = Modifier,
    isCartEmpty: Boolean = true,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme

    val scannedProduct = state.productModel
    val shownProduct = rememberLastNonNull(scannedProduct)
    val shouldShowPlaceholder = !state.isLoading && scannedProduct == null && isCartEmpty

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
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.TopCenter,
            ) {
                val isCompactHeight = maxHeight < dimens.maxContentWidth
                val scrollState = rememberScrollState()

                Box(
                    modifier = Modifier
                        .widthIn(max = dimens.maxContentWidth)
                        .fillMaxSize(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (isCompactHeight) {
                                    Modifier.verticalScroll(scrollState)
                                } else {
                                    Modifier
                                },
                            )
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

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isCompactHeight) {
                                        Modifier.heightIn(min = MinEmptyStageHeight)
                                    } else {
                                        Modifier.weight(1f)
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (state.isLoading) {
                                CartLoadingStage()
                            } else if (shouldShowPlaceholder) {
                                EmptyCartScanPlaceholder()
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
